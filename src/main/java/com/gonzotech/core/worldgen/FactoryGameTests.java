package com.gonzotech.core.worldgen;

import com.gonzotech.core.entity.AltVillagerEntity;
import com.gonzotech.core.registry.ModBlocks;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("gonzotech") @PrefixGameTestTemplate(false)
public final class FactoryGameTests {
    @GameTest(template="radiation_empty", timeoutTicks=200)
    public static void factoryGeometry(GameTestHelper h) {
        int elongated = 0, inhabited = 0, irregular = 0;
        for (long seed = 0; seed < 400; seed++) {
            FactoryPlan p = new FactoryPlan(seed), duplicate = new FactoryPlan(seed);
            h.assertTrue(p.a >= 5 && p.a <= 20 && p.b >= 4 && p.b <= 22 && p.height >= 6 && p.height <= 10, "author bounds");
            h.assertTrue(p.burial == (Math.max(p.a,p.b)<10?2:3), "burial threshold");
            if (Math.max(p.a,p.b)>=Math.min(p.a,p.b)*1.4) elongated++;
            if (!p.residents.isEmpty()) inhabited++;
            if (p.shape != 0) irregular++;
            h.assertTrue(p.residents.equals(duplicate.residents) && p.residents.size() <= 5, "stable one-shot population");
            boolean[] visited = new boolean[p.width*p.depth*p.height];
            ArrayDeque<BlockPos> queue = new ArrayDeque<>();
            int total = 0;
            for(int z=0;z<p.depth;z++)for(int x=0;x<p.width;x++)for(int y=0;y<p.height;y++) {
                h.assertTrue(p.solid(x,y,z)==duplicate.solid(x,y,z), "deterministic erosion");
                if(p.solid(x,y,z)) { total++; if(y==0) {queue.add(new BlockPos(x,y,z));visited[(y*p.depth+z)*p.width+x]=true;} }
            }
            int reached=0;
            while(!queue.isEmpty()) {
                BlockPos pos=queue.removeFirst();reached++;
                for(var direction:net.minecraft.core.Direction.values()) {
                    BlockPos next=pos.relative(direction);
                    if(!p.solid(next.getX(),next.getY(),next.getZ()))continue;
                    int i=(next.getY()*p.depth+next.getZ())*p.width+next.getX();
                    if(!visited[i]){visited[i]=true;queue.add(next);}
                }
            }
            h.assertTrue(total==reached && total>0,"all surviving walls attached to foundation");
            h.assertTrue(p.coverage(p.width/2,p.depth/2)==1 && p.coverage(100,100)==0,"bounded floor gradient");
            for(int i:p.residents)h.assertTrue(p.inside(i%p.width,i/p.width)&&!p.wall(i%p.width,i/p.width),"residents inside clear cells");
        }
        h.assertTrue(elongated>280 && inhabited>95 && inhabited<170 && irregular>20,"shape/population distributions");
        h.succeed();
    }

    @GameTest(template="radiation_empty")
    public static void factoryPalettes(GameTestHelper h) {
        FactoryPlan brick=null,stone=null;
        for(long seed=0;brick==null||stone==null;seed++) {var p=new FactoryPlan(seed);if(p.brick)brick=p;else stone=p;}
        int[] counts=new int[5];int bars=0,walls=0,pots=0,stoneCaps=0;
        int samples=40000;
        for(int i=0;i<samples;i++) {
            int x=i%200,z=i/200;
            var floor=AbandonedFactoryPiece.floorState(brick,x,z,0);
            int k=floor.is(ModBlocks.PLASTIC_WASTE.get())?0:floor.is(Blocks.SPRUCE_PLANKS)?1:floor.is(Blocks.PODZOL)?2:
                floor.is(ModBlocks.INDUSTRIAL_CONCRETE.get())?4:3;
            counts[k]++;
            var cap=AbandonedFactoryPiece.toppingState(brick,x,z);
            if(cap.is(Blocks.IRON_BARS))bars++;if(cap.is(Blocks.BRICK_WALL))walls++;if(cap.is(Blocks.FLOWER_POT))pots++;
            if(!AbandonedFactoryPiece.toppingState(stone,x,z).isAir())stoneCaps++;
        }
        double[] target={.35,.15,.11,.23,.16};
        for(int i=0;i<5;i++)h.assertTrue(Math.abs(counts[i]/(double)samples-target[i])<.012,"floor weight "+i);
        h.assertTrue(Math.abs(bars/(double)samples-.09)<.01&&Math.abs(walls/(double)samples-.22)<.01
            &&Math.abs(pots/(double)samples-.05)<.01&&Math.abs(stoneCaps/(double)samples-.37)<.012,"sprinkle percentages");
        h.succeed();
    }

    @GameTest(template="radiation_empty", timeoutTicks=200)
    public static void factoryChunkOrderAndPersistence(GameTestHelper h) {
        FactoryPlan plan=new FactoryPlan(0);
        for(long seed=1;plan.residents.size()<3;seed++)plan=new FactoryPlan(seed);
        int x=4096,z=4096,y=96-plan.burial;
        var first=new AbandonedFactoryPiece(plan,x,y,z);
        var second=new AbandonedFactoryPiece(plan,x+1024,y,z);
        prepare(h,first);prepare(h,second);
        var chunks=chunks(first.getBoundingBox());
        var b=first.getBoundingBox();
        BlockPos sentinel=new BlockPos(b.minX()-1,95,b.minZ());
        h.getLevel().setBlock(sentinel,Blocks.GOLD_BLOCK.defaultBlockState(),2);
        // The first pass may only touch its chunk. Save/load in the middle of generation.
        process(h,first,chunks.getFirst());
        var tag=first.createTag(null);
        first=new AbandonedFactoryPiece(tag);
        for(var chunk:chunks)process(h,first,chunk);
        var reverse=chunks(second.getBoundingBox());Collections.reverse(reverse);
        for(var chunk:reverse)process(h,second,chunk);
        for(int wz=b.minZ();wz<=b.maxZ();wz++)for(int wx=b.minX();wx<=b.maxX();wx++)for(int wy=94;wy<=y+plan.height+1;wy++) {
            var left=h.getLevel().getBlockState(new BlockPos(wx,wy,wz));
            var right=h.getLevel().getBlockState(new BlockPos(wx+1024,wy,wz));
            h.assertTrue(left.equals(right),"chunk-order invariant at "+wx+","+wy+","+wz);
        }
        int population=h.getLevel().getEntitiesOfClass(AltVillagerEntity.class,new AABB(b.minX(),y,b.minZ(),b.maxX()+1,y+20,b.maxZ()+1)).size();
        h.assertTrue(population==plan.residents.size(),"planned group spawned once: "+population+"/"+plan.residents.size());
        var saved=first.createTag(null);var restored=new AbandonedFactoryPiece(saved);
        for(var chunk:chunks)process(h,restored,chunk);
        int after=h.getLevel().getEntitiesOfClass(AltVillagerEntity.class,new AABB(b.minX(),y,b.minZ(),b.maxX()+1,y+20,b.maxZ()+1)).size();
        h.assertTrue(after==population&&saved.equals(restored.createTag(null)),"reload/re-entry does not respawn or rewrite");
        h.assertTrue(h.getLevel().getBlockState(sentinel).is(Blocks.GOLD_BLOCK),"outside bounding box untouched");
        h.succeed();
    }
    private static List<ChunkPos> chunks(BoundingBox b) {
        return new ArrayList<>(ChunkPos.rangeClosed(new ChunkPos(b.minX()>>4,b.minZ()>>4),new ChunkPos(b.maxX()>>4,b.maxZ()>>4)).toList());
    }
    private static void prepare(GameTestHelper h,AbandonedFactoryPiece piece) {
        var b=piece.getBoundingBox();
        for(var chunk:chunks(b))h.getLevel().getChunk(chunk.x,chunk.z);
        for(int z=b.minZ();z<=b.maxZ();z++)for(int x=b.minX();x<=b.maxX();x++) {
            h.getLevel().setBlock(new BlockPos(x,94,z),Blocks.DIRT.defaultBlockState(),2);
            h.getLevel().setBlock(new BlockPos(x,95,z),Blocks.GRASS_BLOCK.defaultBlockState(),2);
            for(int y=96;y<=b.maxY();y++)h.getLevel().setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }
    }
    private static void process(GameTestHelper h,AbandonedFactoryPiece piece,ChunkPos chunk) {
        var level=h.getLevel();
        piece.postProcess(level,level.structureManager(),level.getChunkSource().getGenerator(),RandomSource.create(42),
            new BoundingBox(chunk.getMinBlockX(),level.getMinY(),chunk.getMinBlockZ(),chunk.getMaxBlockX(),level.getMaxY()-1,chunk.getMaxBlockZ()),chunk,BlockPos.ZERO);
    }

    @GameTest(template="radiation_empty", timeoutTicks=200)
    public static void factoryPlaceCommand(GameTestHelper h) throws Exception {
        var level=h.getLevel();
        var structure=level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
            .getValue(ResourceLocation.fromNamespaceAndPath("gonzotech","abandoned_factory"));
        h.assertTrue(structure instanceof AbandonedFactoryStructure,"datapack codec loaded");
        for(int x=125;x<=131;x++)for(int z=125;z<=131;z++)level.getChunk(x,z);
        var source=level.getServer().createCommandSourceStack().withLevel(level).withPermission(2);
        int result=level.getServer().getCommands().getDispatcher().execute("place structure gonzotech:abandoned_factory 2048 90 2048",source);
        h.assertTrue(result==1,"native /place structure succeeds");
        h.succeed();
    }
}
