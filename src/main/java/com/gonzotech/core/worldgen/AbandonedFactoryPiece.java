package com.gonzotech.core.worldgen;

import com.gonzotech.core.registry.ModBlocks;
import com.gonzotech.core.registry.ModEntities;
import com.gonzotech.core.registry.ModStructures;
import com.gonzotech.machines.registry.ModMachines;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** Chunk-clipped placement with persisted column heights and one-shot residents. */
public final class AbandonedFactoryPiece extends StructurePiece {
    private static final int UNKNOWN = Integer.MIN_VALUE;
    final FactoryPlan plan;
    final int originX, baseY, originZ;
    private final int[] ground;
    private final Set<Long> completedChunks = new HashSet<>();
    private int residentsHandled;

    AbandonedFactoryPiece(FactoryPlan plan, int x, int y, int z) {
        super(ModStructures.FACTORY_PIECE.get(), 0, bounds(plan, x, y, z));
        this.plan = plan; originX = x; baseY = y; originZ = z;
        setOrientation(null);
        ground = new int[boundingBox.getXSpan() * boundingBox.getZSpan()];
        Arrays.fill(ground, UNKNOWN);
    }
    public AbandonedFactoryPiece(CompoundTag tag) {
        super(ModStructures.FACTORY_PIECE.get(), tag);
        int version = tag.getInt("FactoryVersion");
        if (version < 1 || version > 2) throw new IllegalArgumentException("Unsupported factory plan version");
        plan = new FactoryPlan(tag.getLong("FactorySeed"), version);
        originX = tag.getInt("OriginX"); baseY = tag.getInt("BaseY"); originZ = tag.getInt("OriginZ");
        setOrientation(null);
        ground = tag.getIntArray("Ground");
        if (ground.length != boundingBox.getXSpan() * boundingBox.getZSpan())
            throw new IllegalArgumentException("Invalid factory height map");
        residentsHandled = tag.getInt("ResidentsHandled");
        for (long chunk : tag.getLongArray("CompletedChunks")) completedChunks.add(chunk);
    }
    private static BoundingBox bounds(FactoryPlan p, int x, int y, int z) {
        int cx = x + p.width / 2, cz = z + p.depth / 2;
        return new BoundingBox(cx - p.margin, y - 8, cz - p.margin, cx + p.margin, y + p.height + 8, cz + p.margin);
    }
    @Override protected synchronized void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("FactoryVersion", plan.version); tag.putLong("FactorySeed", plan.seed);
        tag.putInt("OriginX", originX); tag.putInt("BaseY", baseY); tag.putInt("OriginZ", originZ);
        tag.putIntArray("Ground", ground); tag.putInt("ResidentsHandled", residentsHandled);
        tag.putLongArray("CompletedChunks", completedChunks.stream().mapToLong(Long::longValue).sorted().toArray());
    }
    private int columnIndex(int x, int z) { return (z - boundingBox.minZ()) * boundingBox.getXSpan() + x - boundingBox.minX(); }

    @Override public synchronized void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                                      RandomSource ignored, BoundingBox clip, ChunkPos chunk, BlockPos pivot) {
        if (completedChunks.contains(chunk.toLong())) return;
        int x0 = Math.max(boundingBox.minX(), Math.max(clip.minX(), chunk.getMinBlockX()));
        int x1 = Math.min(boundingBox.maxX(), Math.min(clip.maxX(), chunk.getMaxBlockX()));
        int z0 = Math.max(boundingBox.minZ(), Math.max(clip.minZ(), chunk.getMinBlockZ()));
        int z1 = Math.min(boundingBox.maxZ(), Math.min(clip.maxZ(), chunk.getMaxBlockZ()));
        // All reads and writes stay in this chunk; no neighbouring-chunk lookups.
        for (int wz = z0; wz <= z1; wz++) for (int wx = x0; wx <= x1; wx++) {
            int x = wx - originX, z = wz - originZ;
            double coverage = plan.coverage(x, z);
            if (coverage == 0 && !plan.wall(x, z)) continue;
            int ci = columnIndex(wx, wz);
            if (ground[ci] == UNKNOWN) ground[ci] = DesolationWorldgenSupport.findGroundY(level, wx, wz,
                level instanceof net.minecraft.server.level.ServerLevel
                    ? net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE
                    : net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG);
            int gy = ground[ci];
            if (gy == UNKNOWN || Math.abs(gy + 1 - (baseY + plan.burial)) > 5) continue;
            BlockPos surface = new BlockPos(wx, gy, wz);
            if (plan.unit(10, x, z) < coverage) {
                for (int d = 0; d < plan.floorDepth(x, z); d++)
                    put(level, clip, surface.below(d), floorState(plan, x, z, d));
                clearVegetation(level, clip, surface.above());
            }
            if (plan.wall(x, z)) {
                // Continue the buried foundation to terrain where a gentle slope exposes it.
                for (int y = gy; y < baseY; y++) put(level, clip, new BlockPos(wx, y, wz), wallState(plan, x, 0, z));
                clearVegetation(level, clip, surface.above());
                for (int y = 0; y < plan.height; y++) if (plan.solid(x, y, z))
                    put(level, clip, new BlockPos(wx, baseY + y, wz), wallState(plan, x, y, z));
                int top = plan.top(x, z);
                if (top >= 0 && baseY + top >= gy) {
                    BlockPos cap = new BlockPos(wx, baseY + top + 1, wz);
                    BlockState state = toppingState(plan, x, z);
                    if (!state.isAir() && level.getBlockState(cap).canBeReplaced()
                        && level.getBlockState(cap.below()).isFaceSturdy(level, cap.below(), Direction.UP))
                        put(level, clip, cap, state);
                }
            } else if (plan.radius(x, z) <= plan.coreRadius + 3
                && !(plan.inside(x, z) && plan.residents.contains(plan.index(x, z)))) {
                // Sparse furniture in the inner two rings; never refill existing containers.
                double roll = plan.unit(30, x, z);
                if (roll < .028 && level.getBlockState(surface.above()).canBeReplaced()
                    && level.getBlockState(surface).isFaceSturdy(level, surface, Direction.UP)) {
                    Block block = furniture((int)(plan.unit(31, x, z) * 100));
                    if (plan.version >= 2) block = furnitureV2(block, plan, x, z);
                    clearVegetation(level, clip, surface.above());
                    put(level, clip, surface.above(), block.defaultBlockState());
                    if (plan.version >= 2 && (block == Blocks.CHEST || block == ModMachines.THIRD_LEAD_CHEST.get()))
                        FactoryLoot.assign(level, surface.above(), block == Blocks.CHEST ? FactoryLoot.CHEST : FactoryLoot.LEAD,
                            Double.doubleToLongBits(plan.unit(32, x, z)) ^ plan.seed);
                }
            }
        }
        for (int i = 0; i < plan.residents.size(); i++) {
            if ((residentsHandled & (1 << i)) != 0) continue;
            int column = plan.residents.get(i), x = column % plan.width, z = column / plan.width;
            int wx = originX + x, wz = originZ + z;
            if (wx < x0 || wx > x1 || wz < z0 || wz > z1) continue;
            residentsHandled |= 1 << i;
            int gy = ground[columnIndex(wx, wz)];
            if (gy == UNKNOWN || Math.abs(gy + 1 - (baseY + plan.burial)) > 5) continue;
            BlockPos feet = new BlockPos(wx, gy + 1, wz);
            clearVegetation(level, clip, feet);
            if (!level.getBlockState(feet).isAir() || !level.getBlockState(feet.above()).isAir()
                || !level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), Direction.UP)) continue;
            var alt = ModEntities.ALT.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (alt != null) {
                alt.setPersistenceRequired();
                alt.setFactoryHome(new BlockPos(originX + plan.width / 2, gy + 1, originZ + plan.depth / 2),
                    (int)Math.ceil(Math.hypot(plan.width, plan.depth) / 2) + 8);
                alt.moveTo(wx + .5, gy + 1, wz + .5, (float)(plan.unit(40, x, z) * 360), 0);
                alt.finalizeSpawn(level, level.getCurrentDifficultyAt(feet), EntitySpawnReason.STRUCTURE, null);
                level.addFreshEntityWithPassengers(alt);
            }
        }
        completedChunks.add(chunk.toLong());
    }

    private void put(WorldGenLevel level, BoundingBox clip, BlockPos pos, BlockState state) {
        if (!clip.isInside(pos) || !boundingBox.isInside(pos) || level.getBlockState(pos).hasBlockEntity()
            || level.getBlockState(pos).is(Blocks.BEDROCK)) return;
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        if (state.is(BlockTags.WALLS) || state.is(BlockTags.STAIRS) || state.is(Blocks.IRON_BARS)) {
            if (level instanceof net.minecraft.server.level.ServerLevel server) {
                // Full chunks cannot accept worldgen postprocessing markers.
                refreshShape(server, pos);
                for (Direction direction : Direction.Plane.HORIZONTAL) refreshShape(server, pos.relative(direction));
            } else level.getChunk(pos).markPosForPostprocessing(pos);
        }
    }
    private static void refreshShape(net.minecraft.server.level.ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) return;
        for (Direction direction : Direction.values()) if (!level.hasChunkAt(pos.relative(direction))) return;
        BlockState old = level.getBlockState(pos);
        if (!(old.is(BlockTags.WALLS) || old.is(BlockTags.STAIRS) || old.is(Blocks.IRON_BARS))) return;
        BlockState next = Block.updateFromNeighbourShapes(old, level, pos);
        if (old != next) level.setBlock(pos, next, Block.UPDATE_CLIENTS);
    }
    private void clearVegetation(WorldGenLevel level, BoundingBox clip, BlockPos start) {
        for (int y = 0; y < 3; y++) {
            BlockPos pos = start.above(y);
            if (!clip.isInside(pos) || !boundingBox.isInside(pos)) break;
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) continue;
            if (!state.canBeReplaced() || !state.getFluidState().isEmpty()) break;
            put(level, clip, pos, Blocks.AIR.defaultBlockState());
        }
    }
    static BlockState floorState(FactoryPlan p, int x, int z, int layer) {
        int roll = (int)(p.floorRoll(x, z, layer) * 100);
        if (p.version >= 2) {
            // Low-noise islands: podzol -> timber -> masonry -> concrete; plastic occupies the remainder.
            Block block = roll < 11 ? Blocks.PODZOL : roll < 26 ? Blocks.SPRUCE_PLANKS : roll < 49 ?
                (p.brick ? (p.unit(14,x,z)<.7 ? Blocks.BRICKS : Blocks.TERRACOTTA) : Blocks.COBBLESTONE)
                : roll < 65 ? ModBlocks.INDUSTRIAL_CONCRETE.get() : ModBlocks.PLASTIC_WASTE.get();
            return block.defaultBlockState();
        }
        Block block = roll < 35 ? ModBlocks.PLASTIC_WASTE.get() : roll < 50 ? Blocks.SPRUCE_PLANKS
            : roll < 61 ? Blocks.PODZOL : roll < 84 ? (p.brick
                ? (p.unit(14, x, z) < .7 ? Blocks.BRICKS : Blocks.TERRACOTTA) : Blocks.COBBLESTONE)
            : ModBlocks.INDUSTRIAL_CONCRETE.get();
        return block.defaultBlockState();
    }
    static BlockState wallState(FactoryPlan p, int x, int y, int z) {
        double damage = p.damage(x, y, z), noise = p.unit(100 + y, x, z);
        Block block;
        if (p.brick) block = noise < damage * .92 ? Blocks.TERRACOTTA : Blocks.BRICKS;
        else if (damage > .7) block = noise < .5 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE;
        else if (damage > .4) block = noise < .75 ? Blocks.MOSSY_STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS;
        else if (damage > .1) block = noise < .8 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS;
        else block = noise < .25 ? Blocks.ANDESITE : Blocks.STONE_BRICKS;
        return block.defaultBlockState();
    }
    static BlockState toppingState(FactoryPlan p, int x, int z) {
        int roll = (int)(p.unit(20, x, z) * 100);
        Block block;
        if (p.brick) block = roll < 9 ? Blocks.IRON_BARS : roll < 31 ? Blocks.BRICK_WALL
            : roll < 36 ? Blocks.FLOWER_POT : Blocks.AIR;
        else if (roll >= 37) block = Blocks.AIR;
        else block = switch ((int)(p.unit(21, x, z) * 6)) {
            case 0 -> Blocks.COBBLESTONE_WALL; case 1 -> Blocks.MOSSY_COBBLESTONE_WALL;
            case 2 -> Blocks.COBBLESTONE_STAIRS; case 3 -> Blocks.MOSSY_COBBLESTONE_STAIRS;
            case 4 -> Blocks.COBBLESTONE_SLAB; default -> Blocks.MOSSY_COBBLESTONE_SLAB;
        };
        BlockState state = block.defaultBlockState();
        if (state.hasProperty(StairBlock.FACING)) state = state.setValue(StairBlock.FACING,
            Direction.from2DDataValue((int)(p.unit(22, x, z) * 4)));
        return state;
    }
    private static Block furniture(int roll) {
        if (roll < 24) return ModBlocks.WEATHERED_MECHANISMS.get();
        if (roll < 42) return ModBlocks.WEATHERED_DEBRIS.get();
        if (roll < 49) return ModBlocks.WEATHERED_PLATING.get();
        if (roll < 57) return ModBlocks.SILICON_CACHE.get();
        if (roll < 65) return Blocks.CHEST;
        if (roll < 71) return ModMachines.THIRD_LEAD_CHEST.get();
        if (roll < 78) return ModBlocks.WASTE_BARREL.get();
        if (roll < 84) return Blocks.CRAFTING_TABLE;
        if (roll < 87) return ModMachines.WIRE_NODE.get();
        if (roll < 90) return ModMachines.FIRST_ELECTRIC_FURNACE.get();
        return roll < 95 ? Blocks.LANTERN : Blocks.TORCH;
    }
    private static Block furnitureV2(Block original, FactoryPlan p, int x, int z) {
        double roll = p.unit(33, x, z);
        if (roll < .06) return ModBlocks.CHALKBOARD.get();
        if (roll >= .14) return original;
        Block[] pipes = {ModMachines.WIRE.get(), ModMachines.HEAT_PIPE.get(), ModMachines.WATER_PIPE.get(),
            ModMachines.STEAM_PIPE.get(), ModMachines.ITEM_PIPE.get(), ModMachines.WIRE_NODE.get(),
            ModMachines.HEAT_NODE.get(), ModMachines.WATER_NODE.get(), ModMachines.STEAM_NODE.get(),
            ModMachines.ITEM_NODE.get(), ModMachines.UNIVERSAL_FLUID_PIPE.get(), ModMachines.UNIVERSAL_FLUID_NODE.get(),
            ModMachines.UNIVERSAL_NODE.get()};
        return pipes[(int)(p.unit(34, x, z) * pipes.length)];
    }
}
