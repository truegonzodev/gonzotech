package com.gonzotech.core.item;
import com.gonzotech.core.registry.ModBlocks;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.*;
public final class CreeperCompostItem extends Item {
    public CreeperCompostItem(Properties props){super(props);}
    @Override public InteractionResult useOn(UseOnContext ctx){
        var p=ctx.getPlayer();var level=ctx.getLevel();var pos=ctx.getClickedPos();
        if(p==null || p.isSpectator() || !p.mayUseItemAt(pos,ctx.getClickedFace(),ctx.getItemInHand()) || !level.mayInteract(p,pos)) return InteractionResult.FAIL;
        var state=level.getBlockState(pos);Block result=null;
        if(state.is(Blocks.GRASS_BLOCK)) result=ModBlocks.CUTE_SOIL.get();
        else if(state.is(Blocks.MYCELIUM)) result=ModBlocks.VICIOUS_SOIL.get();
        else if(state.is(ModBlocks.METAL_BLOCKS.get("uranium_block").get())) result=ModBlocks.ACTIVE_SOIL.get();
        else if(state.is(Blocks.SCULK_CATALYST)) result=ModBlocks.ABSOLUTE_TERRITORY.get();
        if(result==null) return InteractionResult.PASS;
        if(level.isClientSide) return InteractionResult.SUCCESS;
        // ItemStack.useOn's NeoForge snapshot transaction supplies the normal placement-event rollback.
        if(!level.setBlock(pos,result.defaultBlockState(),Block.UPDATE_ALL)) return InteractionResult.FAIL;
        if(!p.getAbilities().instabuild)ctx.getItemInHand().shrink(1);
        return InteractionResult.SUCCESS;
    }
}
