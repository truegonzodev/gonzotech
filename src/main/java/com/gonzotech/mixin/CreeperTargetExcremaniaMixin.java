package com.gonzotech.mixin;

import com.gonzotech.core.entity.ExcremaniaEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Filter before nearest-target selection, so an immune player cannot hide another valid target. */
@Mixin(LivingEntity.class)
public abstract class CreeperTargetExcremaniaMixin {
    @Inject(method = "canAttack", at = @At("HEAD"), cancellable = true)
    private void gonzotech$ignoreProtectedPlayer(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        if ((Object)this instanceof Creeper creeper && ExcremaniaEvents.protectedFrom(creeper, target))
            cir.setReturnValue(false);
    }
}
