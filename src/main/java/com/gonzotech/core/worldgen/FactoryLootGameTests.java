package com.gonzotech.core.worldgen;

import com.gonzotech.core.registry.ModItems;
import com.gonzotech.machines.registry.ModMachines;
import com.gonzotech.machines.block.entity.ThirdLeadChestBlockEntity;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("gonzotech") @PrefixGameTestTemplate(false)
public final class FactoryLootGameTests {
    @GameTest(template="radiation_empty", timeoutTicks=200)
    public static void factoryLootBounds(GameTestHelper h) {
        var level=h.getLevel();
        var params=new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN,Vec3.ZERO).create(LootContextParamSets.CHEST);
        var chest=level.getServer().reloadableRegistries().getLootTable(FactoryLoot.CHEST);
        var lead=level.getServer().reloadableRegistries().getLootTable(FactoryLoot.LEAD);
        int rare242=0,radiumSeen=0,painting=0;
        for(int seed=1;seed<=4000;seed++) {
            var stacks=chest.getRandomItems(params,RandomSource.create(seed));
            int ingots=0;Set<String> kinds=new HashSet<>();
            for(var stack:stacks) {
                String id=BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                if(id.endsWith("_ingot")){ingots+=stack.getCount();kinds.add(id);}
                if(stack.is(ModItems.GONZO_PAINTING.get()))painting++;
            }
            h.assertTrue(ingots>=1&&ingots<=8&&kinds.size()<=3,"maximum eight ingots / three kinds");
            int base=0;
            for(var stack:lead.getRandomItems(params,RandomSource.create(seed))) {
                String id=BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                if(id.equals("gonzotech:uranium_nugget")||id.equals("gonzotech:plutonium_nugget"))base+=stack.getCount();
                else if(id.equals("gonzotech:radium_nugget")){h.assertTrue(stack.getCount()>=1&&stack.getCount()<=5,"radium cap");radiumSeen++;}
                else {h.assertTrue(stack.is(ModItems.PLUTONIUM_242.get())&&stack.getCount()==1,"only Pu242 as ultra-rare");rare242++;}
            }
            h.assertTrue(base>=1&&base<=20,"lead nugget budget");
        }
        h.assertTrue(radiumSeen>40&&rare242>3&&painting>3,"rare pools reachable with real datapack loot");
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void factoryLeadLootPersistence(GameTestHelper h) {
        var level=h.getLevel();BlockPos pos=h.absolutePos(new BlockPos(2,2,2));
        level.setBlock(pos,ModMachines.THIRD_LEAD_CHEST.get().defaultBlockState(),3);
        var box=(ThirdLeadChestBlockEntity)level.getBlockEntity(pos);
        box.setLootTable(FactoryLoot.LEAD,77121);
        var unopened=box.saveWithFullMetadata(level.registryAccess());
        h.assertTrue(unopened.contains("LootTable")&&!unopened.contains("Items"),"save keeps unopened loot deferred");
        box.loadWithComponents(unopened,level.registryAccess());
        h.assertTrue(!box.isEmpty()&&box.getLootTable()==null,"first inventory query unpacks once");
        var opened=box.saveWithFullMetadata(level.registryAccess());
        h.assertTrue(!opened.contains("LootTable")&&opened.contains("Items"),"opened save stores actual stacks");
        int total=0;for(int i=0;i<9;i++)total+=box.getItem(i).getCount();
        box.loadWithComponents(opened,level.registryAccess());
        int after=0;for(int i=0;i<9;i++)after+=box.getItem(i).getCount();
        h.assertTrue(total==after,"loot survives reload without reroll");
        box.clearContent();h.assertTrue(box.isEmpty()&&box.getLootTable()==null,"empty box never refills");
        h.succeed();
    }
    @GameTest(template="radiation_empty")
    public static void factoryFloorClustering(GameTestHelper h) {
        long total=0,coherent=0,grain=0;
        int[] categories=new int[5];
        for(int seed=0;seed<160;seed++) {
            var p=new FactoryPlan(seed);var legacy=new FactoryPlan(seed,1);
            for(int z=-10;z<p.depth+10;z++)for(int x=-10;x<p.width+10;x++) {
                int c=category(p.floorRoll(x,z,0)),next=category(p.floorRoll(x+1,z,0));
                categories[c]++;total++;if(c==next)coherent++;
                if(category(p.unit(11,x,z))==category(p.unit(11,x+1,z)))grain++;
                h.assertTrue(legacy.floorRoll(x,z,0)==legacy.unit(11,x,z),"old saved plan keeps original floor");
            }
        }
        h.assertTrue(coherent>grain+total*.025,"nearby materials more correlated than independent scatter");
        double[] weights={.11,.15,.23,.16,.35};
        for(int i=0;i<5;i++)h.assertTrue(Math.abs(categories[i]/(double)total-weights[i])<.025,"palette marginal "+i);
        h.succeed();
    }
    private static int category(double v){return v<.11?0:v<.26?1:v<.49?2:v<.65?3:4;}

    @GameTest(template="radiation_empty", timeoutTicks=100)
    public static void dirtyChunkOwnerThread(GameTestHelper h) throws Exception {
        var map=h.getLevel().getChunkSource().chunkMap;
        var method=net.minecraft.server.level.ChunkMap.class.getDeclaredMethod("setChunkUnsaved",net.minecraft.world.level.ChunkPos.class);
        method.setAccessible(true);
        var field=net.minecraft.server.level.ChunkMap.class.getDeclaredField("chunksToEagerlySave");field.setAccessible(true);
        var set=(it.unimi.dsi.fastutil.longs.LongSet)field.get(map);
        var marker=new net.minecraft.world.level.ChunkPos(900001,900001);
        set.remove(marker.toLong());
        var failure=new java.util.concurrent.atomic.AtomicReference<Throwable>();
        Thread worker=new Thread(()->{try{for(int i=0;i<1000;i++)method.invoke(map,marker);}catch(Throwable t){failure.set(t);}},"GT-test-dirty-worker");
        worker.start();worker.join(5000);
        h.assertTrue(!worker.isAlive()&&failure.get()==null,"off-thread producer completes without touching set");
        h.assertTrue(!set.contains(marker.toLong()),"vanilla set untouched until owner runs mailbox");
        // Main-thread notifications stay immediate.
        method.invoke(map,marker);h.assertTrue(set.contains(marker.toLong()),"owner-thread path retained");
        h.runAfterDelay(2,()->{h.succeed();});
    }
}
