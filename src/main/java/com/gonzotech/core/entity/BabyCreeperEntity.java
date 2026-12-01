package com.gonzotech.core.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** A permanent small pet, never a hostile Creeper and never an explosive. */
public class BabyCreeperEntity extends TamableAnimal {
    private long nextFullHealthFeed;
    public BabyCreeperEntity(EntityType<? extends BabyCreeperEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, .3);
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new FollowOwnerGoal(this, 1.15, 5, 2));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, .8));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean isFood(ItemStack stack) { return stack.is(Items.MOSS_BLOCK); }
    @Override @Nullable public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) { return null; }
    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!isAlive() || !isOwnedBy(player) || player.isSpectator()) return InteractionResult.PASS;
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.CONSUME;
        if (!(level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (!(player instanceof net.minecraft.server.level.ServerPlayer sp) || !sp.canInteractWithEntity(this, 1.0)) return InteractionResult.FAIL;
        if (!isFood(stack)) {
            var item=asItem();
            var inventory=player.getInventory();
            // Creative Inventory.add may report success by deleting an item when every slot is full.
            if (inventory.getFreeSlot()<0 && inventory.getSlotWithRemainingSpace(item)<0) return InteractionResult.FAIL;
            if (!inventory.add(item)) return InteractionResult.FAIL;
            discard();
            player.containerMenu.broadcastChanges();
            return InteractionResult.SUCCESS;
        }
        long now = level.getServer().overworld().getGameTime();
        boolean full = getHealth() >= getMaxHealth();
        if (full && now < nextFullHealthFeed) return InteractionResult.CONSUME;
        if (!player.getAbilities().instabuild) stack.shrink(1);
        heal(4);
        // Healing is not throttled; any successful feed starts the full-health affection cooldown.
        nextFullHealthFeed = now + 900;
        level.sendParticles(ParticleTypes.HEART, getX(), getY() + .8, getZ(), 5, .2, .15, .2, 0);
        return InteractionResult.SUCCESS;
    }
    public ItemStack asItem() {
        var stack=new ItemStack(com.gonzotech.core.registry.ModItems.BABY_CREEPER.get());
        var state=new CompoundTag();state.putFloat("Health",getHealth());state.putLong("GtFullFeedReady",nextFullHealthFeed);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.of(state));
        if(hasCustomName())stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,getCustomName());
        return stack;
    }
    public void restoreItemState(ItemStack stack) {
        var state=stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        if(state.contains("Health")) {
            float health=state.getFloat("Health");
            setHealth(Float.isFinite(health) && health>0F ? Math.min(health,getMaxHealth()) : getMaxHealth());
        }
        nextFullHealthFeed=Math.max(0,state.getLong("GtFullFeedReady"));
        var name=stack.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME);if(name!=null)setCustomName(name);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag); tag.putLong("GtFullFeedReady", nextFullHealthFeed);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag); nextFullHealthFeed = tag.getLong("GtFullFeedReady"); setPersistenceRequired();
    }
}
