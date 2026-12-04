package com.gonzotech.mixin;

import java.util.Objects;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep the recipient of a physical NPC exchange while leaving player pickup unrestricted. */
@Mixin(ItemEntity.class)
public abstract class AltExchangeItemMergeMixin {
    @Inject(method="tryToMerge", at=@At("HEAD"), cancellable=true)
    private void gonzotech$preserveRecipient(ItemEntity other, CallbackInfo ci) {
        ItemEntity self=(ItemEntity)(Object)this;
        var a=self.getPersistentData();var b=other.getPersistentData();
        var receiverA=a.hasUUID("AltRecipient")?a.getUUID("AltRecipient"):null;
        var receiverB=b.hasUUID("AltRecipient")?b.getUUID("AltRecipient"):null;
        if(!Objects.equals(receiverA,receiverB))ci.cancel();
    }
}
