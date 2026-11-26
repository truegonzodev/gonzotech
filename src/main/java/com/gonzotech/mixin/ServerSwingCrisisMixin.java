package com.gonzotech.mixin;

import com.gonzotech.core.psyche.PsycheCrisis;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerSwingCrisisMixin {
    @Shadow public ServerPlayer player;

    // TAIL is after vanilla ensureRunningOnSameThread and the actual swing.
    // A swing is a server-observed game action, not proof of a physical mouse click.
    @Inject(method = "handleAnimate", at = @At("TAIL"))
    private void gonzotech$crisisSwing(ServerboundSwingPacket packet, CallbackInfo ci) {
        if (packet.getHand() == InteractionHand.MAIN_HAND) PsycheCrisis.onItemUsed(player);
    }
}
