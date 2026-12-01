package com.gonzotech.mixin;

import com.gonzotech.core.entity.ExcremaniaEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** SwellGoal caches its own target, independently from Mob.target. */
@Mixin(SwellGoal.class)
public abstract class CreeperSwellExcremaniaMixin {
    @Shadow @Final private Creeper creeper;
    @Shadow private LivingEntity target;
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void gonzotech$forgetProtectedTarget(CallbackInfo ci) {
        if (com.gonzotech.core.entity.BabyCreeperEffects.hesitate(creeper)) {
            creeper.setSwellDir(-1); ci.cancel(); return;
        }
        if (ExcremaniaEvents.protectedFrom(creeper, target)) {
            target = null;
            if (!creeper.isIgnited()) creeper.setSwellDir(-1);
            ci.cancel();
        }
    }
}
