package com.gonzotech.core.ore;

import com.gonzotech.core.network.CesiumBlastRequestPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Map;
import java.util.HashMap;
import java.util.WeakHashMap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * Цезиевая руда: «закрытая» руда безопасна, но если хотя бы к одной грани
 * прилегает воздух/вода, то каждое взаимодействие (удар или ПКМ) вызывает
 * маленький взрыв: урон/отбрасывание/частицы/звук — как у классического
 * взрыва (чем ближе — тем больнее, за препятствием — меньше), но без
 * разрушения блоков.
 * <p>
 * Реализация: ванильный {@code ServerLevel.explode(...)} с
 * {@code Level.ExplosionInteraction.NONE} — сам считает урон по дистанции
 * с лучами через {@code Explosion.getSeenPercent} (стены экранируют),
 * отбрасывает сущности и проигрывает частицы/звук, а {@code BlockInteraction}
 * остаётся KEEP — блоки не ломаются.
 * <p>
 * Триггеры:
 * <ul>
 *   <li>ПКМ (в т.ч. удержание) — {@code useItemOn}/{@code useWithoutItem}, движок
 *       вызывает каждый тик при зажатой ПКМ;</li>
 *   <li>ЛКМ — {@code attack} (один раз) плюс {@code getDestroyProgress}: этот
 *       хук вызывается КАЖДЫЙ ТИК, пока игрок держит ЛКМ (и при переводе
 *       прицела на руду), поэтому удержание ЛКМ тоже даёт повторные взрывы;
 *       с клиента уходит {@link CesiumBlastRequestPayload}, сервер выполняет
 *       взрыв под собственным КД.</li>
 * </ul>
 * КД — 8 тиков, ОТДЕЛЬНО для каждого блока: хранится последний тик взрыва
 * по измерению и позиции блока.
 */
@EventBusSubscriber(modid = "gonzotech")
public class CesiumOreBlock extends Block {

    private static final float EXPLOSION_RADIUS = 2.0F;
    private static final int COOLDOWN_TICKS = 8;

    /** Server thread only: cooldown belongs to a physical block in one level instance. */
    private static final Map<ServerLevel, Map<BlockPos, Long>> LAST_BLAST_TICK = new WeakHashMap<>();

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 20L != 0L) return;
        Map<BlockPos, Long> entries = LAST_BLAST_TICK.get(level);
        if (entries == null) return;
        long now = level.getGameTime();
        entries.values().removeIf(last -> now < last || now - last >= COOLDOWN_TICKS);
        if (entries.isEmpty()) LAST_BLAST_TICK.remove(level);
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) LAST_BLAST_TICK.remove(level);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        LAST_BLAST_TICK.clear();
    }

    public CesiumOreBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    /** Удар по блоку (начало ломания ЛКМ). */
    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
        tryBlast(level, pos);
        super.attack(state, level, pos, player);
    }

    /** ПКМ с предметом — не блокируем размещение и прочие действия. */
    @Override
    protected InteractionResult useItemOn(
        ItemStack stack,
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hitResult
    ) {
        tryBlast(level, pos);
        return InteractionResult.PASS;
    }

    /** ПКМ с пустой рукой. */
    @Override
    protected InteractionResult useWithoutItem(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult
    ) {
        tryBlast(level, pos);
        return InteractionResult.PASS;
    }

    /**
     * Хук, вызываемый каждый тик, пока игрок держит ЛКМ и ломает блок
     * (в т.ч. если прицел перевели на этот блок, не отпуская кнопку).
     */
    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level instanceof Level lvl && lvl.isClientSide) {
            PacketDistributor.sendToServer(new CesiumBlastRequestPayload(pos.immutable()));
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    /** Вызывается с сервера (клиент шлёт запрос). Проверки повторяются сервером. */
    public static void tryBlast(Level level, BlockPos pos) {
        if (level.isClientSide || !(level instanceof ServerLevel server)) {
            return;
        }
        if (server.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null
                || !isExposed(level, pos)) {
            return;
        }
        if (!admitBlast(server, pos, level.getGameTime())) return;

        Vec3 center = Vec3.atCenterOf(pos);
        // NONE: урон/отбрасывание/частицы/звук как у взрыва, разрушение блоков выключено.
        server.explode(null, center.x, center.y, center.z, EXPLOSION_RADIUS, false, Level.ExplosionInteraction.NONE);
    }

    /** Shared by all players on this block; independent of other level instances. */
    private static boolean admitBlast(ServerLevel level, BlockPos pos, long now) {
        BlockPos key = pos.immutable();
        Map<BlockPos, Long> entries = LAST_BLAST_TICK.computeIfAbsent(level, ignored -> new HashMap<>());
        Long last = entries.get(key);
        if (last != null && now >= last && now - last < COOLDOWN_TICKS) {
            return false;
        }
        entries.put(key, now);

        return true;
    }

    /** true, если хотя бы к одной грани прилегает воздух или вода. */
    private static boolean isExposed(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos adjacent = pos.relative(direction);
            if (level instanceof ServerLevel server
                    && server.getChunkSource().getChunkNow(adjacent.getX() >> 4, adjacent.getZ() >> 4) == null) continue;
            BlockState neighbor = level.getBlockState(adjacent);
            if (neighbor.isAir() || neighbor.getFluidState().is(FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }
}
