package com.gonzotech.core.block;
import com.gonzotech.core.entity.CompostSoilSpawning;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
public final class CompostSoilBlock extends Block {
    public enum Kind { CUTE, VICIOUS, ACTIVE, ABSOLUTE }
    private final Kind kind;
    public CompostSoilBlock(Kind kind,Properties props){super(props);this.kind=kind;}
    public Kind kind(){return kind;}
    @Override protected void onPlace(BlockState state,Level level,BlockPos pos,BlockState old,boolean moved){
        super.onPlace(state,level,pos,old,moved);
        if(level instanceof ServerLevel server) CompostSoilSpawning.add(server,pos,kind);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moved){
        if(!state.is(next.getBlock()) && level instanceof ServerLevel server) CompostSoilSpawning.remove(server,pos);
        super.onRemove(state,level,pos,next,moved);
    }
}
