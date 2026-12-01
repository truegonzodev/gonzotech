package com.gonzotech.mixin;

import com.gonzotech.core.entity.ExcremaniaEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Stops only automatic aggression at a protected player. Deliberate ignition stays dangerous. */
@Mixin(Creeper.class)
public abstract class CreeperExcremaniaMixin {
    @Shadow private int swell;
    @Shadow private int oldSwell;

    @Inject(method = "tick", at = @At("HEAD"))
    private void gonzotech$protectBeforeFuse(CallbackInfo ci) {
        var self = (Creeper)(Object)this;
        if (com.gonzotech.core.entity.BabyCreeperEffects.hesitate(self)) {
            swell = oldSwell = 0;
            self.setSwellDir(-1);
        }
        if (ExcremaniaEvents.protectedFrom(self, self.getTarget())) {
            self.setTarget(null);
            if (!self.isIgnited()) {
                swell = oldSwell = 0;
                self.setSwellDir(-1);
            }
        }
    }

    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void gonzotech$noProtectedTarget(LivingEntity target, CallbackInfo ci) {
        var self = (Creeper)(Object)this;
        if (ExcremaniaEvents.protectedFrom(self, target)) {
            self.setTarget(null);
            if (!self.isIgnited()) { swell = oldSwell = 0; self.setSwellDir(-1); }
            ci.cancel();
        }
    }

    @Inject(method = "mobInteract", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/monster/Creeper;ignite()V"))
    private void gonzotech$rememberIgniter(Player player, InteractionHand hand,
                                          CallbackInfoReturnable<InteractionResult> cir) {
        var self = (Creeper)(Object)this;
        if (player instanceof ServerPlayer && !self.isIgnited()
                && !self.getPersistentData().hasUUID(ExcremaniaEvents.IGNITER)) {
            self.getPersistentData().putUUID(ExcremaniaEvents.IGNITER, player.getUUID());
        }
    }
}
