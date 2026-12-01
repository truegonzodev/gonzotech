package com.gonzotech.core.client;

import com.gonzotech.core.entity.OgCreeperEntity;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.ResourceLocation;

/** Standard creeper mesh, independent texture; no fuse flash or charged layer. */
public final class OgCreeperRenderer extends MobRenderer<OgCreeperEntity, CreeperRenderState, CreeperModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            "gonzotech", "textures/entity/og_creeper.png");
    public OgCreeperRenderer(EntityRendererProvider.Context context) {
        super(context, new CreeperModel(context.bakeLayer(ModelLayers.CREEPER)), 0.5F);
    }
    @Override public CreeperRenderState createRenderState() { return new CreeperRenderState(); }
    @Override public ResourceLocation getTextureLocation(CreeperRenderState state) { return TEXTURE; }
}
