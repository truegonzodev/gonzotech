package com.gonzotech.core.worldgen;

import com.gonzotech.core.registry.ModStructures;
import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** A procedural shell, not a jigsaw pool or a prebuilt template. */
public final class AbandonedFactoryStructure extends Structure {
    public static final MapCodec<AbandonedFactoryStructure> CODEC = simpleCodec(AbandonedFactoryStructure::new);
    public AbandonedFactoryStructure(StructureSettings settings) { super(settings); }

    @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        long seed = context.random().nextLong() ^ 0x464143544F525931L;
        FactoryPlan plan = new FactoryPlan(seed);
        int x = context.chunkPos().getMiddleBlockX() - plan.width / 2;
        int z = context.chunkPos().getMiddleBlockZ() - plan.depth / 2;
        int[] heights = new int[5];
        int[][] samples = {{0,0},{plan.width-1,0},{0,plan.depth-1},{plan.width-1,plan.depth-1},{plan.width/2,plan.depth/2}};
        for (int i = 0; i < samples.length; i++) {
            int sx = x + samples[i][0], sz = z + samples[i][1];
            int surface = context.chunkGenerator().getBaseHeight(sx, sz, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int oceanFloor = context.chunkGenerator().getBaseHeight(sx, sz, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            if (surface - oceanFloor > 1) return Optional.empty();
            heights[i] = surface;
        }
        Arrays.sort(heights);
        if (heights[4] - heights[0] > 4) return Optional.empty();
        int baseY = heights[2] - plan.burial;
        // Bounding-box padding may extend below the world; the actual foundation may not.
        // In particular, vanilla superflat leaves only a few blocks above minY.
        if (baseY < context.heightAccessor().getMinY()
            || baseY + plan.height + 1 >= context.heightAccessor().getMaxY()) return Optional.empty();
        return Optional.of(new GenerationStub(new BlockPos(x, heights[2], z), builder ->
            builder.addPiece(new AbandonedFactoryPiece(plan, x, baseY, z))));
    }
    @Override public StructureType<?> type() { return ModStructures.ABANDONED_FACTORY.get(); }
}
