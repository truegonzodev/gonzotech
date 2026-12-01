package com.gonzotech.core.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import java.util.EnumSet;
import java.util.Collections;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.nbt.CompoundTag;

/** A merchant NPC using creeper geometry, deliberately not a Creeper/Monster subclass. */
public class OgCreeperEntity extends AbstractVillager {
    private int nextPushTick;
    private long lastRestockDay = -1;
    public OgCreeperEntity(EntityType<? extends OgCreeperEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 50.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(2, new FearGoal());
        goalSelector.addGoal(3, new ApproachGoal());
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    @Override public void onAddedToLevel() {
        super.onAddedToLevel();
        ExcremaniaEvents.loaded(this);
    }
    @Override public void onRemovedFromLevel() {
        ExcremaniaEvents.removed(this);
        super.onRemovedFromLevel();
    }

    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean showProgressBar() { return false; }
    @Override @Nullable public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob parent) { return null; }
    @Override protected void rewardTradeXp(MerchantOffer offer) { }
    @Override public void notifyTradeUpdated(ItemStack stack) { } // No borrowed villager dialogue.
    @Override protected void updateTrades() {
        OgCreeperTrades.fill(offers, random);
        lastRestockDay = Math.max(0, level().getDayTime() / 24000L);
    }
    @Override public boolean canRestock() { return true; }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("OgRestockDay", lastRestockDay);
        tag.putInt("GtTradesVersion", 2);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        lastRestockDay = tag.contains("OgRestockDay") ? tag.getLong("OgRestockDay") : Math.max(0, level().getDayTime() / 24000L);
        if (tag.getInt("GtTradesVersion") < 2 && offers != null) OgCreeperTrades.upgradeCompost(offers, random);
        setPersistenceRequired(); // Also uphold this contract for command-created/saved entities.
    }
    public void restockForDay(long day) {
        if (level().isClientSide || day <= lastRestockDay) return;
        var trades = getOffers();
        // getOffers can create the very first set; never reroll on a restock.
        if (day <= lastRestockDay) return;
        for (var offer : trades) offer.resetUses();
        lastRestockDay = day;
        if (getTradingPlayer() instanceof ServerPlayer sp)
            sp.sendMerchantOffers(sp.containerMenu.containerId, trades, 1, 0, false, true);
    }

    @Override public boolean stillValid(Player player) {
        return super.stillValid(player) && player instanceof ServerPlayer sp && !sp.isSpectator()
                && Excremania.get(sp) >= Excremania.MERCHANT;
    }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isAlive() || player.isSpectator()) return InteractionResult.PASS;
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer sp) || !sp.canInteractWithEntity(this, 1.0)) return InteractionResult.PASS;
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.CONSUME;
        long score = Excremania.get(sp);
        if (score < Excremania.FRIENDLY) return InteractionResult.CONSUME;
        if (isTrading()) return InteractionResult.CONSUME;
        sp.sendSystemMessage(Component.translatable(score >= Excremania.FEARED
                ? "dialogue.gonzotech.og_creeper.fear." + random.nextInt(3)
                : "dialogue.gonzotech.og_creeper.friendly." + random.nextInt(3)));
        if (score >= Excremania.MERCHANT) {
            restockForDay(Math.max(0, level().getDayTime() / 24000L));
            setTradingPlayer(sp);
            getNavigation().stop();
            openTradingScreen(sp, getDisplayName(), 1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (tickCount % 20 == 0) restockForDay(Math.max(0, level.getDayTime() / 24000L));
        if (tickCount % 100 == 0 && nearestPlayer(false, 21.0) != null) igniteNearby();
        var trader = getTradingPlayer();
        if (trader != null && !stillValid(trader)) {
            trader.closeContainer();
            setTradingPlayer(null);
        }
    }

    /** Uniform random subset, 1–3 distinct eligible creepers; no restart of an already lit fuse. */
    public int igniteNearby() {
        if (!(level() instanceof ServerLevel)) return 0;
        var candidates = level().getEntitiesOfClass(Creeper.class, getBoundingBox().inflate(64),
                c -> ExcremaniaEvents.ordinaryCreeper(c) && c.isAlive() && !c.isIgnited() && distanceToSqr(c) <= 4096);
        int count = Math.min(candidates.size(), 1 + random.nextInt(3));
        for (int i = 0; i < count; i++) {
            Collections.swap(candidates, i, i + random.nextInt(candidates.size() - i));
            candidates.get(i).ignite();
        }
        return count;
    }

    @Nullable private ServerPlayer nearestPlayer(boolean fear, double radius) {
        ServerPlayer closest = null;
        double best = radius * radius;
        for (var p : level().players()) {
            if (!(p instanceof ServerPlayer sp) || !sp.isAlive() || sp.isSpectator()) continue;
            long score = Excremania.get(sp);
            if (fear ? score < Excremania.FEARED : score >= Excremania.INDIFFERENT) continue;
            double distance = distanceToSqr(sp);
            if (distance < best) { closest = sp; best = distance; }
        }
        return closest;
    }

    private final class ApproachGoal extends Goal {
        private ServerPlayer player;
        private int nextPathTick;
        ApproachGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { player = nearestPlayer(false, 21); return player != null && !isTrading(); }
        @Override public boolean canContinueToUse() {
            return player != null && player.isAlive() && !player.isSpectator() && player.level() == level()
                    && distanceToSqr(player) < 441 && Excremania.get(player) < Excremania.INDIFFERENT && !isTrading();
        }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            getLookControl().setLookAt(player, 30, 30);
            if (tickCount >= nextPathTick) { getNavigation().moveTo(player, 1.2); nextPathTick = tickCount + 10; }
            if (distanceToSqr(player) < 2.25 && tickCount >= nextPushTick && getSensing().hasLineOfSight(player)) {
                player.knockback(0.5, getX() - player.getX(), getZ() - player.getZ());
                player.hurtMarked = true;
                playRepelSound();
                nextPushTick = tickCount + 100;
            }
        }
        @Override public void stop() { player = null; getNavigation().stop(); }
    }

    private final class FearGoal extends Goal {
        private ServerPlayer player;
        private net.minecraft.world.level.pathfinder.Path path;
        FearGoal() { setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() {
            if (isTrading()) return false;
            player = nearestPlayer(true, 16);
            if (player == null) return false;
            var away = DefaultRandomPos.getPosAway(OgCreeperEntity.this, 16, 7, player.position());
            if (away == null || player.distanceToSqr(away) <= player.distanceToSqr(OgCreeperEntity.this)) return false;
            path = getNavigation().createPath(away.x, away.y, away.z, 0);
            return path != null;
        }
        @Override public void start() { getNavigation().moveTo(path, 1.2); }
        @Override public boolean canContinueToUse() {
            return !isTrading() && !getNavigation().isDone() && player != null && player.isAlive()
                    && !player.isSpectator() && player.level() == level() && Excremania.get(player) >= Excremania.FEARED;
        }
        @Override public void stop() { player = null; getNavigation().stop(); }
    }

    /** Dedicated future sound hook; intentionally silent until the author supplies audio. */
    protected void playRepelSound() { }
}
