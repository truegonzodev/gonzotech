package com.gonzotech.chalkboard.item;

import com.gonzotech.chalkboard.notes.ScholarNoteFlags;
import com.gonzotech.chalkboard.network.NotesNetwork;
import com.gonzotech.chalkboard.progress.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

/** One real activation: unlock, achievement, visual and sound; never opens a screen or chat. */
public final class StrangeWritingItem extends Item {
    public StrangeWritingItem(Properties props) { super(props); }
    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer sp) {
            var progress = sp.getData(ModAttachments.CHALKBOARD_PROGRESS);
            if (progress.unlockNoteFlag(ScholarNoteFlags.STRANGE_WRITING)) {
                player.getItemInHand(hand).shrink(1);
                sp.setData(ModAttachments.CHALKBOARD_PROGRESS, progress);
                NotesNetwork.sendToPlayer(sp);
                com.gonzotech.chalkboard.advancement.ModAdvancements.awardStrangeWriting(sp);
                PacketDistributor.sendToPlayer(sp, new NotesNetwork.SketchActivationPayload());
                level.playSound(null,sp.getX(),sp.getY(),sp.getZ(),net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP,
                    net.minecraft.sounds.SoundSource.PLAYERS,.8F,1.2F);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
