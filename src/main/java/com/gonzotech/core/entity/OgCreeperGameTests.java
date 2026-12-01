package com.gonzotech.core.entity;

import com.gonzotech.core.registry.ModEntities;
import com.gonzotech.core.registry.ModBlocks;
import com.gonzotech.core.registry.ModItems;
import com.gonzotech.core.network.ServerSecurityGameTests;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import java.util.ArrayList;

/** Native server/merchant/AI hooks. No claim of connected-client or visual acceptance. */
@GameTestHolder("gonzotech")
@PrefixGameTestTemplate(false)
public final class OgCreeperGameTests {
    /** Real server state, outgoing packets discarded: these fixtures have no connected client. */
    private static ServerPlayer player(GameTestHelper h) {
        var p = ServerSecurityGameTests.player(h);
        var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(p.getGameProfile(), false);
        new net.minecraft.server.network.ServerGamePacketListenerImpl(h.getLevel().getServer(),
                new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND), p, cookie) {
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet) { }
        };
        return p;
    }
    @GameTest(template = "radiation_empty")
    public static void excremaniaStressUsesRelativeReliefAndPersistentCooldown(GameTestHelper h) {
        var p = player(h);
        Excremania.set(p, 100000);
        h.assertTrue(!Excremania.diagnosed(p) && Excremania.passiveGain(p, 100) == 100, "stress modifier strictly above 100K");
        Excremania.set(p, 100001);
        h.assertTrue(Excremania.diagnosed(p) && Excremania.passiveGain(p, 100) == 129, "29 percent positive passive gain");
        int total = 0;
        for (int i = 0; i < 100; i++) total += Excremania.passiveGain(p, 1);
        h.assertTrue(total == 129 && Excremania.passiveGain(p, -15) == -15, "fractional increments preserved, losses unchanged");
        var psyche = p.getData(com.gonzotech.core.psyche.ModPsycheAttachments.PSYCHE);
        psyche.setStress(430000);
        h.assertTrue(Excremania.observeExplosion(p) && psyche.getStress() == 421400, "43 percent becomes 42.14, not 41");
        h.assertTrue(!Excremania.observeExplosion(p) && psyche.getStress() == 421400, "multiple explosions in cooldown neutral");
        var saved = p.saveWithoutId(new CompoundTag());
        var loaded = player(h); loaded.load(saved);
        h.assertTrue(!Excremania.observeExplosion(loaded), "relogin preserves cooldown");
        var respawn = player(h); respawn.copyAttachmentsFrom(p, true);
        h.assertTrue(!Excremania.observeExplosion(respawn), "death preserves cooldown");
        int before = psyche.getStress();
        com.gonzotech.core.psyche.PsycheStress.gain(p, 200);
        h.assertTrue(psyche.getStress() == before + 200, "event-based damage gain does not get passive multiplier");
        h.succeed();
    }
    private static OgCreeperEntity npc(GameTestHelper h) {
        var npc = ModEntities.OG_CREEPER.get().create(h.getLevel(), EntitySpawnReason.COMMAND);
        npc.moveTo(h.absolutePos(new BlockPos(2, 200, 2)), 0, 0);
        npc.setNoAi(true);
        return npc;
    }
    private static Creeper creeper(GameTestHelper h, OgCreeperEntity npc, double dx) {
        var c = EntityType.CREEPER.create(h.getLevel(), EntitySpawnReason.COMMAND);
        c.setPos(npc.getX() + dx, npc.getY(), npc.getZ());
        c.setNoAi(true);
        return c;
    }

    @GameTest(template = "radiation_empty")
    public static void excremaniaBoundariesAndPlayerPersistence(GameTestHelper h) {
        long[] scores = {0, 999, 1000, 9999, 10000, 99999, 100000, 999999, 1000000, Long.MAX_VALUE};
        int[] tiers = {0,0,1,1,2,2,3,3,4,4};
        for (int i = 0; i < scores.length; i++) h.assertTrue(Excremania.tier(scores[i]) == tiers[i], "threshold " + scores[i]);
        var a = player(h);
        var b = player(h);
        Excremania.set(a, 3456789);
        var tag = a.saveWithoutId(new CompoundTag());
        b.load(tag);
        h.assertTrue(Excremania.get(b) == 3456789, "score survives real player NBT");
        Excremania.add(a, Long.MAX_VALUE);
        h.assertTrue(Excremania.get(a) == Long.MAX_VALUE && Excremania.get(b) == 3456789, "overflow saturates, players independent");
        var respawn = player(h);
        respawn.copyAttachmentsFrom(b, true);
        h.assertTrue(Excremania.get(respawn) == 3456789, "NeoForge death attachment copy");
        h.succeed();
    }

    @GameTest(template = "radiation_empty")
    public static void excremaniaIgnitionAndPlayerLocalPeace(GameTestHelper h) {
        var npc = npc(h);
        var c = creeper(h, npc, 1);
        var a = player(h);
        var b = player(h);
        a.setPos(c.position()); b.setPos(c.position());
        Excremania.set(a, 10000);
        h.assertTrue(!ExcremaniaEvents.protectedFrom(c, a), "tier 2 without NPC is not protected");
        h.getLevel().addFreshEntity(npc);
        try {
            h.assertTrue(ExcremaniaEvents.protectedFrom(c, a) && !ExcremaniaEvents.protectedFrom(c, b), "local aura per player");
            c.setTarget(b);
            var swell = new SwellGoal(c); swell.start();
            Excremania.set(b, 10000);
            swell.tick();
            h.assertTrue(c.getSwellDir() < 0, "cached SwellGoal target respects new threshold");
            c.setSwellDir(1);
            c.tick();
            h.assertTrue(c.getTarget() == null && c.getSwellDir() < 0 && c.isAlive(), "active fuse stops before ticking");
            c.setTarget(a);
            h.assertTrue(c.getTarget() == null && !c.canAttack(a), "target assignment and candidate filter both reject protected player");
            Excremania.set(b, 0); c.setTarget(b);
            h.assertTrue(c.getTarget() == b, "another player remains targetable");
            a.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.FIRE_CHARGE));
            c.interact(a, net.minecraft.world.InteractionHand.MAIN_HAND);
            h.assertTrue(c.isIgnited() && c.getPersistentData().getUUID(ExcremaniaEvents.IGNITER).equals(a.getUUID()), "last fire charge retains initiator before consumption");
            c.setTarget(a); c.tick();
            h.assertTrue(c.isIgnited() && c.getSwellDir() > 0, "manual ignition is not disarmed by personal peace");
            c.setPos(npc.getX() + 64, npc.getY(), npc.getZ());
            h.assertTrue(ExcremaniaEvents.protectedFrom(c, a), "aura includes distance 64");
            c.setPos(npc.getX() + 64.01, npc.getY(), npc.getZ());
            h.assertTrue(!ExcremaniaEvents.protectedFrom(c, a), "aura excludes farther than 64");
            Excremania.set(a, 100000);
            h.assertTrue(ExcremaniaEvents.protectedFrom(c, a), "global protection outside aura");
        } finally { npc.discard(); }
        Excremania.set(a, 10000);
        c.setPos(npc.position());
        h.assertTrue(!ExcremaniaEvents.protectedFrom(c, a), "removed NPC leaves no ghost aura");
        h.succeed();
    }

    @GameTest(template = "radiation_empty")
    public static void excremaniaOneRewardPerExplosive(GameTestHelper h) {
        var level = h.getLevel();
        var p = player(h);
        var pos = h.absolutePos(new BlockPos(2, 200, 2));
        var tnt = new PrimedTnt(level, pos.getX(), pos.getY(), pos.getZ(), p);
        for (int i = 0; i < 3; i++) level.explode(tnt, pos.getX(), pos.getY(), pos.getZ(), 0F, Level.ExplosionInteraction.NONE);
        h.assertTrue(Excremania.get(p) == 10, "compound explosion events award one physical source");
        var powder = new com.gonzotech.core.block.GunpowderPrimedTnt(level, 0, 200, 0, p);
        powder.setBlockState(ModBlocks.GUNPOWDER_BLOCK.get().defaultBlockState());
        var reload = EntityType.TNT.create(level, EntitySpawnReason.LOAD);
        reload.load(powder.saveWithoutId(new CompoundTag()));
        h.assertTrue(ExcremaniaEvents.explosionPoints(reload) == 20, "powder award survives Java subclass loss on load");
        reload.setBlockState(ModBlocks.INDUSTRIAL_TNT.get().defaultBlockState());
        h.assertTrue(ExcremaniaEvents.explosionPoints(reload) == 50, "industrial reload classification");
        var tunnel = new com.gonzotech.core.block.TunnelPrimedTnt(level, pos.getX(), pos.getY(), pos.getZ(), p, net.minecraft.core.Direction.NORTH);
        for (int i = 0; i < 4; i++) level.explode(tunnel, pos.getX(), pos.getY(), pos.getZ(), 0F, Level.ExplosionInteraction.NONE);
        h.assertTrue(Excremania.get(p) == 60, "tunnel gives 50 once, not per segment");
        h.assertTrue(ExcremaniaEvents.explosionPoints(EntityType.CREEPER.create(level, EntitySpawnReason.COMMAND)) == 5, "ordinary creeper 5");
        h.assertTrue(ExcremaniaEvents.explosionPoints(npc(h)) == 0, "NPC never an explosive reward source");
        h.succeed();
    }

    @GameTest(template = "radiation_empty")
    public static void ogTradeConservationPersistenceAndRestock(GameTestHelper h) {
        var npc = npc(h);
        h.assertTrue(npc.getMaxHealth() == 50 && npc.isPersistenceRequired() && !npc.removeWhenFarAway(1000000), "50 HP and explicit persistence");
        var p = player(h);
        p.setPos(npc.position());
        Excremania.set(p, 100000);
        npc.setTradingPlayer(p);
        var menu = new MerchantMenu(1, p.getInventory(), npc);
        var offers = npc.getOffers();
        h.assertTrue(offers.size() == 6, "six offers");
        var offer = offers.getFirst();
        var costA = offer.getCostA().copy(); var costB = offer.getCostB().copy();
        menu.getSlot(0).set(costA); menu.getSlot(1).set(costB);
        menu.clicked(2, 0, ClickType.PICKUP, p);
        h.assertTrue(ItemStack.matches(menu.getCarried(), offer.getResult()), "vanilla result paid exactly once");
        h.assertTrue(menu.getSlot(0).getItem().isEmpty() && menu.getSlot(1).getItem().isEmpty() && offer.getUses() == 1, "both barter inputs consumed, usage recorded");
        for (int i = 1; i < 9; i++) offer.increaseUses();
        h.assertTrue(offer.isOutOfStock(), "nine trades exhaust offer");
        var saved = npc.saveWithoutId(new CompoundTag());
        var restored = npc(h); restored.load(saved);
        var restoredOffer = restored.getOffers().getFirst();
        h.assertTrue(restoredOffer.isOutOfStock() && ItemStack.matches(restoredOffer.getResult(), offer.getResult()), "save/load cannot reroll or restock");
        long day = Math.max(0, h.getLevel().getDayTime() / 24000L);
        restored.restockForDay(day); h.assertTrue(restoredOffer.isOutOfStock(), "same day no refresh");
        restored.restockForDay(day + 1); h.assertTrue(restoredOffer.getUses() == 0, "next day refill");
        restoredOffer.increaseUses(); restored.restockForDay(day + 1);
        h.assertTrue(restoredOffer.getUses() == 1, "at most once per day");
        Excremania.set(p, 99999);
        h.assertTrue(!menu.stillValid(p), "server rechecks access for an already open merchant menu");
        h.succeed();
    }

    @GameTest(template = "radiation_empty")
    public static void ogPulsePicksOneToThreeAndExcludesFarCreepers(GameTestHelper h) {
        var npc = npc(h);
        var spawned = new ArrayList<Creeper>();
        try {
            for (int i = 0; i < 6; i++) { var c = creeper(h, npc, i + 1); h.getLevel().addFreshEntity(c); spawned.add(c); }
            var far = creeper(h, npc, 65); h.getLevel().addFreshEntity(far); spawned.add(far);
            int lit = npc.igniteNearby();
            long actual = spawned.stream().filter(Creeper::isIgnited).count();
            h.assertTrue(lit >= 1 && lit <= 3 && actual == lit && !far.isIgnited(), "1–3 distinct nearby normal creepers");
        } finally { spawned.forEach(Creeper::discard); }
        h.succeed();
    }

    @GameTest(template = "radiation_empty")
    public static void ogRoseFitsVanillaPot(GameTestHelper h) {
        var pos = new BlockPos(2, 2, 2);
        h.setBlock(pos.below(), Blocks.DIRT);
        h.setBlock(pos, Blocks.FLOWER_POT);
        var p = player(h);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(ModItems.CREEPER_ROSE.get()));
        var absolute = h.absolutePos(pos);
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(absolute), net.minecraft.core.Direction.UP, absolute, false);
        h.getLevel().getBlockState(absolute).useItemOn(p.getMainHandItem(), h.getLevel(), p, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
        h.assertTrue(h.getLevel().getBlockState(absolute).is(ModBlocks.POTTED_CREEPER_ROSE), "native flower pot interaction inserts rose");
        h.assertTrue(p.getMainHandItem().isEmpty(), "pot consumes one rose");
        h.succeed();
    }

    @GameTest(template = "radiation_empty")
    public static void ogReplacementIsNaturalOnlyAndNotOnReload(GameTestHelper h) {
        var marker = npc(h);
        var c = creeper(h, marker, 0);
        c.finalizeSpawn(h.getLevel(), h.getLevel().getCurrentDifficultyAt(c.blockPosition()), EntitySpawnReason.NATURAL, null);
        long seed = 0;
        while (RandomSource.create(seed).nextInt(306) != 0) seed++;
        c.getRandom().setSeed(seed);
        var reload = new net.neoforged.neoforge.event.entity.EntityJoinLevelEvent(c, h.getLevel(), true);
        ExcremaniaEvents.joined(reload);
        h.assertTrue(!reload.isCanceled(), "loaded natural creeper never rerolls");
        c.getRandom().setSeed(seed);
        var natural = new net.neoforged.neoforge.event.entity.EntityJoinLevelEvent(c, h.getLevel(), false);
        ExcremaniaEvents.joined(natural);
        var replacements = h.getLevel().getEntitiesOfClass(OgCreeperEntity.class, c.getBoundingBox());
        try {
            h.assertTrue(natural.isCanceled() && replacements.size() == 1, "winning natural roll replaces, rather than duplicates");
            var egg = creeper(h, marker, 0);
            egg.finalizeSpawn(h.getLevel(), h.getLevel().getCurrentDifficultyAt(egg.blockPosition()), EntitySpawnReason.SPAWN_ITEM_USE, null);
            egg.getRandom().setSeed(seed);
            var explicit = new net.neoforged.neoforge.event.entity.EntityJoinLevelEvent(egg, h.getLevel(), false);
            ExcremaniaEvents.joined(explicit);
            h.assertTrue(!explicit.isCanceled(), "same winning roll must not replace spawn egg");
        } finally { replacements.forEach(OgCreeperEntity::discard); }
        h.succeed();
    }
}
