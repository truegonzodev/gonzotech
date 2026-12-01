package com.gonzotech.core.entity;

import com.gonzotech.GonzoTechMod;
import com.mojang.serialization.Codec;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import java.util.function.Supplier;

/** Hidden, server-owned lifetime score. No item components, client payload or HUD. */
public final class Excremania {
    private static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, GonzoTechMod.MOD_ID);
    public static final Supplier<AttachmentType<Long>> SCORE = TYPES.register("excremania", () ->
            AttachmentType.builder(() -> 0L).serialize(Codec.LONG.xmap(n -> Math.max(0L, n), n -> n))
                    .copyOnDeath().build());
    private static final Supplier<AttachmentType<Long>> RELIEF_READY = TYPES.register("excremania_relief_ready", () ->
            AttachmentType.builder(() -> 0L).serialize(Codec.LONG).copyOnDeath().build());
    private static final Supplier<AttachmentType<Integer>> PASSIVE_REMAINDER = TYPES.register("excremania_passive_remainder", () ->
            AttachmentType.builder(() -> 0).serialize(Codec.INT.xmap(n -> Math.clamp(n, 0, 99), n -> n)).copyOnDeath().build());
    public static final long RELIEF_COOLDOWN = 4 * 60 * 20L;

    public static final long INDIFFERENT = 1_000L;
    public static final long FRIENDLY = 10_000L;
    public static final long MERCHANT = 100_000L;
    public static final long FEARED = 1_000_000L;

    private Excremania() {}
    public static void register(IEventBus bus) { TYPES.register(bus); }
    public static long get(ServerPlayer player) { return player.getData(SCORE); }
    public static void set(ServerPlayer player, long value) { player.setData(SCORE, Math.max(0L, value)); }
    public static void add(ServerPlayer player, long points) { set(player, addSaturated(get(player), points)); }
    public static long addSaturated(long current, long points) {
        current = Math.max(0L, current);
        return points <= 0L ? current : current > Long.MAX_VALUE - points ? Long.MAX_VALUE : current + points;
    }
    public static int tier(long score) {
        return score >= FEARED ? 4 : score >= MERCHANT ? 3 : score >= FRIENDLY ? 2 : score >= INDIFFERENT ? 1 : 0;
    }
    /** The author's telephone/stress condition is strictly greater than 100K. */
    public static boolean diagnosed(ServerPlayer player) { return get(player) > MERCHANT; }

    /** Apply +29% only to passive positive gains, after existing chemical/addiction bonuses. */
    public static int passiveGain(ServerPlayer player, int base) {
        if (!diagnosed(player) || base <= 0) return base;
        long hundredths = base * 29L + player.getData(PASSIVE_REMAINDER);
        player.setData(PASSIVE_REMAINDER, (int)(hundredths % 100));
        return (int)Math.min(Integer.MAX_VALUE, base + hundredths / 100);
    }

    /** Observation, not ownership. Shared clock across dimensions; survives death and reconnect. */
    public static boolean observeExplosion(ServerPlayer player) {
        if (!diagnosed(player) || !player.isAlive() || player.isSpectator()) return false;
        long now = player.getServer().overworld().getGameTime();
        if (now < player.getData(RELIEF_READY)) return false;
        var psyche = player.getData(com.gonzotech.core.psyche.ModPsycheAttachments.PSYCHE);
        psyche.setStress(psyche.getStress() - (int)Math.round(psyche.getStress() * 0.02));
        player.setData(com.gonzotech.core.psyche.ModPsycheAttachments.PSYCHE, psyche);
        player.setData(RELIEF_READY, now + RELIEF_COOLDOWN);
        com.gonzotech.core.psyche.PsycheNetwork.sendToPlayer(player);
        return true;
    }
}
