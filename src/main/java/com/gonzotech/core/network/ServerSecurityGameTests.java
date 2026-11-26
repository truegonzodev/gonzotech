package com.gonzotech.core.network;

import com.gonzotech.core.psyche.ModPsycheAttachments;
import com.gonzotech.core.psyche.PsycheCrisis;
import com.gonzotech.machines.network.PipeFlowNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import java.util.Random;

/** Native methods/Mixin with mock players; not real client connections or a load test. */
@GameTestHolder("gonzotech")
@PrefixGameTestTemplate(false)
public final class ServerSecurityGameTests {
    private static ServerPlayer player(GameTestHelper h) {
        // No login event/channel negotiation: real survival ServerPlayer and real vanilla
        // listener, deliberately not a connected client or GameTest's creative login helper.
        var profile = new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "gt-security-test");
        var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false);
        var player = new ServerPlayer(h.getLevel().getServer(), h.getLevel(), profile, cookie.clientInformation());
        new net.minecraft.server.network.ServerGamePacketListenerImpl(h.getLevel().getServer(),
                new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND), player, cookie);
        return player;
    }
    @GameTest(template = "radiation_empty")
    public static void serverSwingCrisisIsBoundedAndPlayerLocal(GameTestHelper h) throws Exception {
        var field = PsycheCrisis.class.getDeclaredField("RNG");
        field.setAccessible(true);
        Random rng = (Random) field.get(null);
        ServerPlayer a = player(h);
        ServerPlayer b = player(h);
        a.getData(ModPsycheAttachments.PSYCHE).setCrisis(com.gonzotech.core.psyche.PlayerPsyche.POINT_MAX);
        b.getData(ModPsycheAttachments.PSYCHE).setCrisis(com.gonzotech.core.psyche.PlayerPsyche.POINT_MAX);
        a.tickCount = b.tickCount = 500;
        Random expected = new Random(1234);
        rng.setSeed(1234);
        a.connection.handleAnimate(new ServerboundSwingPacket(InteractionHand.OFF_HAND));
        h.assertTrue(rng.nextDouble() == expected.nextDouble(), "offhand does not roll crisis");
        rng.setSeed(1234); expected.setSeed(1234);
        for (int i = 0; i < 200; i++) a.connection.handleAnimate(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
        expected.nextDouble();
        h.assertTrue(rng.nextDouble() == expected.nextDouble(), "200 packets: one roll via live Mixin");
        rng.setSeed(1234); expected.setSeed(1234);
        b.connection.handleAnimate(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
        expected.nextDouble();
        h.assertTrue(rng.nextDouble() == expected.nextDouble(), "second player has independent admission");
        // Find a deterministic successful swap without altering the production probability.
        long seed = 0;
        for (;; seed++) { expected.setSeed(seed); if (expected.nextDouble() < PsycheCrisis.SWAP_CHANCE && expected.nextInt(36) != 0) break; }
        var diamonds = new ItemStack(Items.DIAMOND, 32);
        a.getInventory().selected = 0;
        a.getInventory().setItem(0, diamonds);
        a.tickCount++;
        rng.setSeed(seed);
        a.connection.handleAnimate(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
        h.assertTrue(a.getInventory().getItem(0).isEmpty(), "successful server swing swaps selected slot");
        h.assertTrue(a.getInventory().countItem(Items.DIAMOND) == 32, "swap conserves item count");
        PsycheCrisis.onItemUsed(a); // right-click and its swing cannot produce two trials in this tick.
        h.assertTrue(a.getInventory().countItem(Items.DIAMOND) == 32, "duplicate action preserves items");
        h.succeed();
    }

    @GameTest(template = "radiation_empty")
    public static void hudRejectsUnloadedTargetsWithoutLoading(GameTestHelper h) throws Exception {
        var player = player(h);
        BlockPos target = new BlockPos(24_000_015, 64, 24_000_015);
        var source = h.getLevel().getChunkSource();
        h.assertTrue(source.getChunkNow(target.getX() >> 4, target.getZ() >> 4) == null, "target starts unloaded");
        player.setPos(target.getX() + .5, target.getY() + .5, target.getZ() + .5);
        for (String name : new String[]{"respond", "respondAll", "respondItemFlow", "respondFilterStorage", "respondTungstenAbsorber"}) {
            Class<?>[] types = name.equals("respond") ? new Class<?>[]{ServerPlayer.class, BlockPos.class, int.class}
                    : name.equals("respondAll") ? new Class<?>[]{ServerPlayer.class, BlockPos.class, boolean.class}
                    : new Class<?>[]{ServerPlayer.class, BlockPos.class};
            var method = PipeFlowNetwork.class.getDeclaredMethod(name, types);
            method.setAccessible(true);
            if (name.equals("respond")) method.invoke(null, player, target, 0);
            else if (name.equals("respondAll")) method.invoke(null, player, target, true);
            else method.invoke(null, player, target);
            h.assertTrue(source.getChunkNow(target.getX() >> 4, target.getZ() >> 4) == null, name + " must not load target");
        }
        h.succeed();
    }

    @GameTest(template = "radiation_empty")
    public static void tungstenStaysActiveWithStoredHeat(GameTestHelper h) throws Exception {
        var level = h.getLevel();
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        var state = com.gonzotech.core.registry.ModBlocks.TUNGSTEN_ABSORBER.get().defaultBlockState();
        level.setBlock(pos, state, 3);
        var absorber = (com.gonzotech.core.block.entity.TungstenAbsorberBlockEntity) level.getBlockEntity(pos);
        for (var dir : net.minecraft.core.Direction.values()) level.setBlock(pos.relative(dir), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        h.assertTrue(!absorber.isActive(), "cold disconnected block is inactive");
        var carrier = com.gonzotech.machines.registry.ModMachines.HEAT_NODE.get().defaultBlockState();
        level.setBlock(pos.above(), carrier, 3);
        h.assertTrue(absorber.isActive() && absorber.storedGth() == 0, "cold connected block is active");
        h.assertTrue(absorber.receiveGth(200_000, false) > 0, "connected block accepts heat");
        int heat = absorber.storedGth();
        level.setBlock(pos.above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        h.assertTrue(absorber.isActive() && absorber.storedGth() == heat, "disconnect neither hides HUD nor clears heat");
        var tag = absorber.saveWithFullMetadata(level.registryAccess());
        var restored = new com.gonzotech.core.block.entity.TungstenAbsorberBlockEntity(pos, state);
        restored.loadWithComponents(tag, level.registryAccess());
        restored.setLevel(level);
        h.assertTrue(restored.isActive() && restored.storedGth() == heat, "saved hot disconnected block remains active");
        com.gonzotech.core.block.entity.TungstenAbsorberBlockEntity.serverTick(level, pos, state, absorber);
        h.assertTrue(absorber.isActive() && absorber.storedGth() > 0 && absorber.storedGth() < heat, "disconnect retains normal cooling");
        var field = absorber.getClass().getDeclaredField("gth");field.setAccessible(true);
        var buffer = (com.gonzotech.machines.energy.GtBuffer) field.get(absorber);
        buffer.extract(Long.MAX_VALUE, false);buffer.receive(1, false);
        h.assertTrue(absorber.storedGth() == 0 && absorber.isActive(), "fractional remainder is still active");
        buffer.extract(1, false);
        h.assertTrue(!absorber.isActive(), "inactive only after zero heat and no connection");
        h.succeed();
    }
}
