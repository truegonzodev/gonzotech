package com.gonzotech.core.entity;

import com.gonzotech.core.registry.ModEntities;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;

/** Consumed drink remainder: a projectile, never a second collectible bottle. */
public class AltBottleEntity extends ThrowableItemProjectile {
    public AltBottleEntity(EntityType<? extends AltBottleEntity> type, Level level) { super(type, level); }
    public AltBottleEntity(Level level, LivingEntity owner) {
        super(ModEntities.ALT_BOTTLE.get(), owner, level, new ItemStack(Items.GLASS_BOTTLE));
    }
    @Override protected Item getDefaultItem() { return Items.GLASS_BOTTLE; }
    @Override protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (level() instanceof ServerLevel server)
            hit.getEntity().hurtServer(server, damageSources().thrown(this, getOwner()), 3.0F);
    }
    @Override protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel server) {
            server.playSound(null, blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 0.8F, 1.1F);
            server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.GLASS_BOTTLE)),
                getX(), getY(), getZ(), 12, .12, .12, .12, .08);
            discard();
        }
    }
    @Override public void tick() { super.tick(); if (!level().isClientSide && tickCount > 200) discard(); }
}
