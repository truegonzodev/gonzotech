package com.gonzotech.core.network;

import com.gonzotech.core.ore.CesiumOreBlock;
import com.gonzotech.radiation.ChunkRadiationData;
import com.gonzotech.radiation.engine.ExternalRadiation;
import com.gonzotech.sunevent.SunEventNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;

/** Native world/menu code and applied Mixins, not connected clients or hostile Netty. */
@GameTestHolder("gonzotech")
@PrefixGameTestTemplate(false)
public final class ServerWorldIsolationGameTests {
    @GameTest(template = "radiation_empty")
    public static void sunDataAlwaysBelongsToOverworld(GameTestHelper h) {
        var server = h.getLevel().getServer();
        var nether = server.getLevel(Level.NETHER);
        h.assertTrue(nether != null, "native second dimension exists");
        h.assertTrue(SunEventNetwork.getData(nether) == SunEventNetwork.getData(server.overworld()),
                "login/panel/commands share the same persisted object across dimensions");
        h.succeed();
    }

    @GameTest(template = "radiation_empty")
    public static void cesiumCooldownIsLocalAndExpires(GameTestHelper h) throws Exception {
        var a = h.getLevel(); var b = a.getServer().getLevel(Level.NETHER);
        var method = CesiumOreBlock.class.getDeclaredMethod("admitBlast", ServerLevel.class, BlockPos.class, long.class);
        method.setAccessible(true);
        var pos = new BlockPos(23_000_000, 64, 23_000_000);
        try {
            h.assertTrue((boolean) method.invoke(null,a,pos,100L), "first block admitted");
            h.assertTrue(!(boolean) method.invoke(null,a,pos,100L), "same block shared by players");
            h.assertTrue((boolean) method.invoke(null,b,pos,100L), "same coordinates in other dimension independent");
            h.assertTrue(!(boolean) method.invoke(null,a,pos,107L), "7 ticks still blocked");
            h.assertTrue((boolean) method.invoke(null,a,pos,108L), "8 tick cooldown unchanged");
            h.assertTrue((boolean) method.invoke(null,a,pos,5L), "clock rollback cannot lock block");
            CesiumOreBlock.onLevelUnload(new net.neoforged.neoforge.event.level.LevelEvent.Unload(a));
            h.assertTrue((boolean) method.invoke(null,a,pos,5L), "unload clears its cooldown");
            h.assertTrue(!(boolean) method.invoke(null,b,pos,101L), "unload preserves other dimension");
            h.assertTrue(a.getChunkSource().getChunkNow(pos.getX()>>4,pos.getZ()>>4)==null,"test position unloaded");
            CesiumOreBlock.tryBlast(a,pos);
            h.assertTrue(a.getChunkSource().getChunkNow(pos.getX()>>4,pos.getZ()>>4)==null,"unloaded blast request does not load chunk");
        } finally {
            CesiumOreBlock.onLevelUnload(new net.neoforged.neoforge.event.level.LevelEvent.Unload(a));
            CesiumOreBlock.onLevelUnload(new net.neoforged.neoforge.event.level.LevelEvent.Unload(b));
        }
        h.succeed();
    }

    private static Long2DoubleOpenHashMap map(ChunkRadiationData data, String name) throws Exception {
        var f=ChunkRadiationData.class.getDeclaredField(name);f.setAccessible(true);
        return (Long2DoubleOpenHashMap)f.get(data);
    }
    @GameTest(template = "radiation_empty")
    public static void unloadedRadiationKeepsIndexAndFrozenScreen(GameTestHelper h) throws Exception {
        var level=h.getLevel();var data=new ChunkRadiationData();
        var pos=new BlockPos(22_000_000,64,22_000_000);long packed=pos.asLong();
        long chunk=new net.minecraft.world.level.ChunkPos(pos).toLong();
        h.assertTrue(level.getChunkSource().getChunkNow(pos.getX()>>4,pos.getZ()>>4)==null,"source starts unloaded");
        data.onBlockPlaced(level,pos,1000D);
        map(data,"placedEmission").put(packed,1000D);
        map(data,"screenFactorCache").put(packed,0.2D);
        var screen=ChunkRadiationData.class.getDeclaredMethod("screenFactor",ServerLevel.class,long.class);screen.setAccessible(true);
        h.assertTrue(Math.abs((double)screen.invoke(data,level,chunk)-0.2D)<1e-12,"unloaded shielding stays frozen");
        data.maintain(level);
        h.assertTrue(level.getChunkSource().getChunkNow(pos.getX()>>4,pos.getZ()>>4)==null,"maintenance does not load source");
        h.assertTrue(map(data,"placed").get(chunk)==1000D,"known emission retained");
        h.assertTrue(map(data,"screenFactorCache").get(packed)==0.2D,"known shield retained");
        var saved=data.save(new CompoundTag(),level.registryAccess());
        h.assertTrue(saved.getCompound("q").getLongArray(Long.toString(chunk)).length==1,"source index persisted");
        var load=ChunkRadiationData.class.getDeclaredMethod("load",CompoundTag.class);load.setAccessible(true);
        var restored=(ChunkRadiationData)load.invoke(null,saved);
        double contamination=restored.contaminationOf(chunk);
        h.assertTrue(contamination==data.contaminationOf(chunk),"contamination round trip unchanged");
        // Existing format has no persisted per-source cache: unknown remains indexed until loaded.
        restored.maintain(level);
        h.assertTrue(restored.save(new CompoundTag(),level.registryAccess()).getCompound("q")
                .getLongArray(Long.toString(chunk)).length==1,"cold unknown is not deleted as air");
        h.assertTrue(level.getChunkSource().getChunkNow(pos.getX()>>4,pos.getZ()>>4)==null,"cold maintenance does not load source");
        h.succeed();
    }

    private static void totals(GameTestHelper h, SimpleContainer box,
            net.minecraft.server.level.ServerPlayer a, net.minecraft.server.level.ServerPlayer b,
            ChestMenu ma, ChestMenu mb) {
        int count=0;double mass=0;
        for (int i=0;i<box.getContainerSize();i++) {var s=box.getItem(i);count+=s.getCount();mass+=s.getCount()*ExternalRadiation.read(s).rate();}
        for(var p:new net.minecraft.server.level.ServerPlayer[]{a,b}) for(int i=0;i<p.getInventory().getContainerSize();i++) {
            var s=p.getInventory().getItem(i);count+=s.getCount();mass+=s.getCount()*ExternalRadiation.read(s).rate();
        }
        for(var m:new ChestMenu[]{ma,mb}) {var s=m.getCarried();count+=s.getCount();mass+=s.getCount()*ExternalRadiation.read(s).rate();}
        h.assertTrue(count==64,"shared physical container counted once: 64 items");
        h.assertTrue(Math.abs(mass-6400D)<1e-6,"two player operations conserve external radiation");
    }
    @GameTest(template = "radiation_empty")
    public static void twoMenusShareItemsWithoutDuplication(GameTestHelper h) {
        var a=ServerSecurityGameTests.player(h);var b=ServerSecurityGameTests.player(h);
        var box=new SimpleContainer(27);var stack=new ItemStack(Items.DIAMOND,64);ExternalRadiation.write(stack,100D,123L);box.setItem(0,stack);
        var ma=ChestMenu.threeRows(11,a.getInventory(),box);var mb=ChestMenu.threeRows(12,b.getInventory(),box);
        a.containerMenu=ma;b.containerMenu=mb;
        ma.clicked(0,0,ClickType.PICKUP,a);mb.clicked(0,0,ClickType.PICKUP,b);
        h.assertTrue(mb.getCarried().isEmpty(),"second player cannot pick up removed stack");totals(h,box,a,b,ma,mb);
        ma.clicked(1,1,ClickType.PICKUP,a);mb.clicked(1,0,ClickType.QUICK_MOVE,b);totals(h,box,a,b,ma,mb);
        ma.clicked(-999,net.minecraft.world.inventory.AbstractContainerMenu.getQuickcraftMask(0,1),ClickType.QUICK_CRAFT,a);
        ma.clicked(2,net.minecraft.world.inventory.AbstractContainerMenu.getQuickcraftMask(1,1),ClickType.QUICK_CRAFT,a);
        // A different player changes the selected slot between drag phases.
        mb.clicked(54,0,ClickType.QUICK_MOVE,b);
        ma.clicked(-999,net.minecraft.world.inventory.AbstractContainerMenu.getQuickcraftMask(2,1),ClickType.QUICK_CRAFT,a);
        totals(h,box,a,b,ma,mb);
        var rng=new java.util.Random(343);
        for(int i=0;i<500;i++) {
            boolean first=(i&1)==0;var m=first?ma:mb;var p=first?a:b;
            m.clicked(rng.nextInt(m.slots.size()),rng.nextInt(2),i%3==0?ClickType.QUICK_MOVE:ClickType.PICKUP,p);
            totals(h,box,a,b,ma,mb);
        }
        ma.removed(a);mb.removed(b);totals(h,box,a,b,ma,mb);
        h.succeed();
    }
    @GameTest(template = "radiation_empty")
    public static void lithographyFallbackCannotCrossDimensions(GameTestHelper h) throws Exception {
        var a=h.getLevel();var b=a.getServer().getLevel(Level.NETHER);
        var type=com.gonzotech.machines.litho.SiliconFactoryStructure.class;
        var state=type.getDeclaredMethod("state",Level.class);state.setAccessible(true);
        Object sa=state.invoke(null,a),sb=state.invoke(null,b);
        var kinds=sa.getClass().getDeclaredField("originalKinds");kinds.setAccessible(true);
        var preserved=sa.getClass().getDeclaredField("preserved");preserved.setAccessible(true);
        long key=new BlockPos(21_000_000,64,21_000_000).asLong();var pos=BlockPos.of(key);
        @SuppressWarnings("unchecked") var ka=(java.util.Map<Long,com.gonzotech.cleanroom.RoomTopology.Kind>)kinds.get(sa);
        @SuppressWarnings("unchecked") var kb=(java.util.Map<Long,com.gonzotech.cleanroom.RoomTopology.Kind>)kinds.get(sb);
        @SuppressWarnings("unchecked") var pa=(java.util.Set<Long>)preserved.get(sa);
        try {
            ka.put(key,com.gonzotech.cleanroom.RoomTopology.Kind.SEAL);
            kb.put(key,com.gonzotech.cleanroom.RoomTopology.Kind.INTERIOR);
            h.assertTrue(com.gonzotech.machines.litho.SiliconFactoryStructure.shellKindWithoutProxy(a,pos)
                    ==com.gonzotech.cleanroom.RoomTopology.Kind.SEAL,"first world keeps own original");
            h.assertTrue(com.gonzotech.machines.litho.SiliconFactoryStructure.shellKindWithoutProxy(b,pos)
                    ==com.gonzotech.cleanroom.RoomTopology.Kind.INTERIOR,"second world keeps different original");
            pa.add(key);
            h.assertTrue(com.gonzotech.machines.litho.SiliconFactoryStructure.deinitKindOverrideAt(a,pos)
                    ==com.gonzotech.cleanroom.RoomTopology.Kind.SEAL,"deinit preserves local seal");
            h.assertTrue(com.gonzotech.machines.litho.SiliconFactoryStructure.deinitKindOverrideAt(b,pos)==null,
                    "deinit in another dimension cannot hide a hole");
        } finally {ka.remove(key);kb.remove(key);pa.remove(key);}
        h.succeed();
    }

    @GameTest(template = "radiation_empty")
    public static void boardCodecsRejectOversizedInputBeforeHandler(GameTestHelper h) {
        for(int kind=0;kind<3;kind++) {
            var buf=new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),h.getLevel().registryAccess());
            try {
                buf.writeInt(1);
                if(kind==2) buf.writeUtf("");
                int limit=kind==2?com.gonzotech.chalkboard.network.ChalkboardNetwork.MAX_DRAWING_JSON_BYTES
                        :com.gonzotech.chalkboard.network.ChalkboardNetwork.MAX_EXPR_JSON_BYTES;
                // Only the hostile length prefix, deliberately no giant allocation/body.
                buf.writeVarInt(limit*3+1);
                boolean rejected=false;
                try {
                    if(kind==0) com.gonzotech.chalkboard.network.ChalkboardNetwork.SubmitPayload.STREAM_CODEC.decode(buf);
                    else com.gonzotech.chalkboard.network.ChalkboardNetwork.SaveExprPayload.STREAM_CODEC.decode(buf);
                } catch(io.netty.handler.codec.DecoderException expected) {rejected=true;}
                h.assertTrue(rejected,"oversized formula/drawing prefix rejected by native codec: "+kind);
            } finally {buf.release();}
        }
        h.succeed();
    }

}
