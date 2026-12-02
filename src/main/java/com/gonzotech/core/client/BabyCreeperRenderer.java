package com.gonzotech.core.client;

import com.gonzotech.core.entity.BabyCreeperEntity;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.ResourceLocation;

public final class BabyCreeperRenderer extends MobRenderer<BabyCreeperEntity, CreeperRenderState, BabyCreeperModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("gonzotech", "textures/entity/baby_creeper.png");
    public BabyCreeperRenderer(EntityRendererProvider.Context ctx) { super(ctx, new BabyCreeperModel(), .25F); }
    @Override public CreeperRenderState createRenderState() { return new CreeperRenderState(); }
    @Override public ResourceLocation getTextureLocation(CreeperRenderState state) { return TEXTURE; }
    // The authored mesh is already 13/16 blocks high. No second half-scale or age scaling.
}
