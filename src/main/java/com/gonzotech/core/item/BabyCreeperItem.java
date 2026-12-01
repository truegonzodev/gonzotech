package com.gonzotech.core.item;

import com.gonzotech.core.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.AABB;

public final class BabyCreeperItem extends Item {
    public BabyCreeperItem(Properties props) { super(props); }
    @Override public InteractionResult useOn(UseOnContext ctx) {
        var player=ctx.getPlayer(); var pos=ctx.getClickedPos().above();
        if (player == null || player.isSpectator() || ctx.getClickedFace()!=Direction.UP
                || !player.mayUseItemAt(pos, ctx.getClickedFace(), ctx.getItemInHand())
                || !ctx.getLevel().mayInteract(player, ctx.getClickedPos())) return InteractionResult.FAIL;
        if (!(ctx.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)) return InteractionResult.FAIL;
        var pet=ModEntities.BABY_CREEPER.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (pet==null) return InteractionResult.FAIL;
        pet.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,player.getYRot(),0);
        if (!level.noCollision(pet) || !level.getEntities(pet,pet.getBoundingBox()).isEmpty()) return InteractionResult.FAIL;
        pet.tame(player);
        pet.restoreItemState(ctx.getItemInHand());
        if (!level.addFreshEntity(pet)) return InteractionResult.FAIL;
        if (!player.getAbilities().instabuild) ctx.getItemInHand().shrink(1);
        return InteractionResult.SUCCESS;
    }
}
