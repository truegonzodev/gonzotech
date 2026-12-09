package com.gonzotech.core.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;

/** Neutral at every light level; ground navigation with ordinary jumps; never climbs walls. */
public final class ThelyphonusEntity extends Spider {
    public ThelyphonusEntity(EntityType<? extends ThelyphonusEntity> type, Level level) { super(type, level); }
    public static AttributeSupplier.Builder createAttributes() {
        return Spider.createAttributes().add(Attributes.MAX_HEALTH, 12);
    }
    @Override protected PathNavigation createNavigation(Level level) {
        return new GroundPathNavigation(this, level);
    }
    @Override public boolean onClimbable() { return false; }
    // Spider.tick calls this on horizontal collision; keep its synced flag clear too.
    @Override public void setClimbing(boolean climbing) { super.setClimbing(false); }
    @Override protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(3, new LeapAtTargetGoal(this, .4F));
        goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, .8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }
    // Do not inherit vanilla spider jockeys or random permanent potion effects.
    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            EntitySpawnReason reason, @Nullable SpawnGroupData group) { return group; }
    @Override protected @Nullable SoundEvent getAmbientSound() { return null; }
    @Override protected @Nullable SoundEvent getHurtSound(DamageSource source) { return null; }
    @Override protected @Nullable SoundEvent getDeathSound() { return null; }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { }
}
