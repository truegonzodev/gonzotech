package com.gonzotech.core.client;
import com.gonzotech.core.entity.BabyCreeperEntity;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;
public final class BabyCreeperRenderer extends MobRenderer<BabyCreeperEntity,CreeperRenderState,CreeperModel> {
    public BabyCreeperRenderer(EntityRendererProvider.Context ctx) {super(ctx,new CreeperModel(ctx.bakeLayer(ModelLayers.CREEPER)),.25F);}
    @Override public CreeperRenderState createRenderState(){return new CreeperRenderState();}
    @Override public ResourceLocation getTextureLocation(CreeperRenderState state){return ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper.png");}
    @Override protected void scale(CreeperRenderState state,PoseStack pose){pose.scale(.5F,.5F,.5F);}
}
