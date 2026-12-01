package com.gonzotech.core.entity;

import com.gonzotech.GonzoTechMod;
import com.gonzotech.core.block.*;
import com.gonzotech.core.registry.ModEntities;
import com.mojang.brigadier.arguments.LongArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import java.util.*;

/** Server events only. No chunk scans, chunk loading or client claims about explosions. */
@EventBusSubscriber(modid = GonzoTechMod.MOD_ID)
public final class ExcremaniaEvents {
    private static final String AWARDED = "gonzotech:excremania_awarded";
    public static final String IGNITER = "gonzotech:excremania_igniter";
    // Only loaded rare NPCs. Explicit leave/unload/stop cleanup avoids cross-world leaks.
    private static final Map<ServerLevel, Set<OgCreeperEntity>> LOADED = new IdentityHashMap<>();
    private ExcremaniaEvents() {}

    public static boolean ordinaryCreeper(Entity entity) { return entity.getType() == EntityType.CREEPER; }

    public static boolean protectedFrom(Creeper creeper, LivingEntity target) {
        if (!ordinaryCreeper(creeper) || !(target instanceof ServerPlayer player)
                || player.level() != creeper.level()) return false;
        long score = Excremania.get(player);
        if (score >= Excremania.MERCHANT) return true;
        if (score < Excremania.FRIENDLY) return false;
        var npcs = LOADED.get((ServerLevel) player.level());
        if (npcs == null) return false;
        for (var npc : npcs) {
            if (npc.isAlive() && !npc.isRemoved() && npc.distanceToSqr(creeper) <= 64.0 * 64.0) return true;
        }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void joined(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Entity entity = event.getEntity();
        if (entity instanceof Creeper creeper && ordinaryCreeper(creeper)
                && !event.loadedFromDisk() && creeper.getSpawnType() == EntitySpawnReason.NATURAL
                && creeper.getRandom().nextInt(306) == 0) {
            var npc = ModEntities.OG_CREEPER.get().create(level, EntitySpawnReason.NATURAL);
            if (npc == null) return;
            npc.moveTo(creeper.getX(), creeper.getY(), creeper.getZ(), creeper.getYRot(), creeper.getXRot());
            // Keep the original if another mod refuses the replacement.
            if (level.addFreshEntity(npc)) event.setCanceled(true);
        }
        // PrimedTnt.owner is not persisted by vanilla. Preserve attribution separately.
        if (entity instanceof PrimedTnt tnt && tnt.getOwner() instanceof ServerPlayer owner) {
            entity.getPersistentData().putUUID(IGNITER, owner.getUUID());
        }
    }

    public static void loaded(OgCreeperEntity npc) {
        if (npc.level() instanceof ServerLevel level) LOADED.computeIfAbsent(level, ignored -> new HashSet<>()).add(npc);
    }
    public static void removed(OgCreeperEntity npc) {
        var set = LOADED.get(npc.level());
        if (set != null) {
            set.remove(npc);
            if (set.isEmpty()) LOADED.remove(npc.level());
        }
    }

    @SubscribeEvent public static void left(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof OgCreeperEntity npc) {
            var set = LOADED.get(event.getLevel());
            if (set != null) {
                set.remove(npc);
                if (set.isEmpty()) LOADED.remove(event.getLevel());
            }
        }
    }
    @SubscribeEvent public static void unloaded(LevelEvent.Unload event) { LOADED.remove(event.getLevel()); }
    @SubscribeEvent public static void stopped(ServerStoppedEvent event) { LOADED.clear(); }

    /** Display block survives vanilla TNT serialization (the Java subclass does not). */
    public static int explosionPoints(Entity source) {
        if (source instanceof TunnelPrimedTnt || source instanceof IndustrialPrimedTnt) return 50;
        if (source instanceof GunpowderPrimedTnt) return 20;
        if (source instanceof PrimedTnt tnt) {
            var block = tnt.getBlockState().getBlock();
            if (block instanceof IndustrialTntBlock || block instanceof TunnelTntBlock) return 50;
            if (block instanceof GunpowderBlock) return 20;
            return 10;
        }
        return source instanceof Creeper && ordinaryCreeper(source) ? 5 : 0;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void witnessed(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var chunk = new ChunkPos(net.minecraft.core.BlockPos.containing(event.getExplosion().center()));
        for (var player : level.getChunkSource().chunkMap.getPlayers(chunk, false)) Excremania.observeExplosion(player);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void exploded(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Entity source = event.getExplosion().getDirectSourceEntity();
        int points = explosionPoints(source);
        if (points == 0 || source.getPersistentData().getBoolean(AWARDED)) return;
        // One physical explosive, not one segment of the tunnel's compound blast.
        source.getPersistentData().putBoolean(AWARDED, true);
        if (source.getPersistentData().hasUUID(IGNITER)) {
            ServerPlayer owner = level.getServer().getPlayerList().getPlayer(source.getPersistentData().getUUID(IGNITER));
            if (owner != null) Excremania.add(owner, points);
            return; // A known, offline initiator must not credit unrelated bystanders.
        }
        if (event.getExplosion().getIndirectSourceEntity() instanceof ServerPlayer owner) {
            Excremania.add(owner, points);
            return;
        }
        Vec3 center = event.getExplosion().center();
        ChunkPos chunk = new ChunkPos(net.minecraft.core.BlockPos.containing(center));
        // ChunkMap returns actual client-tracked chunks, not an approximate view-radius square.
        for (ServerPlayer observer : level.getChunkSource().chunkMap.getPlayers(chunk, false)) {
            if (observer.isAlive() && !observer.isSpectator()) Excremania.add(observer, points);
        }
    }

    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        var root = Commands.literal("excremania").requires(s -> s.hasPermission(2));
        root.then(Commands.literal("get").then(Commands.argument("players", EntityArgument.players())
                .executes(ctx -> {
                    var players = EntityArgument.getPlayers(ctx, "players");
                    for (var p : players) ctx.getSource().sendSuccess(() -> Component.literal(
                            p.getScoreboardName() + ": " + Excremania.get(p)), false);
                    return players.size();
                })));
        for (boolean add : new boolean[]{false, true}) {
            root.then(Commands.literal(add ? "add" : "set")
                    .then(Commands.argument("players", EntityArgument.players())
                    .then(Commands.argument("points", LongArgumentType.longArg(0))
                    .executes(ctx -> {
                        var players = EntityArgument.getPlayers(ctx, "players");
                        long value = LongArgumentType.getLong(ctx, "points");
                        for (var p : players) { if (add) Excremania.add(p, value); else Excremania.set(p, value); }
                        ctx.getSource().sendSuccess(() -> Component.literal("Excremania: " + players.size()), true);
                        return players.size();
                    }))));
        }
        event.getDispatcher().register(Commands.literal("gonzotech").then(Commands.literal("debug").then(root)));
    }
}
