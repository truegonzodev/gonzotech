package com.gonzotech.core.client;

import com.gonzotech.core.entity.ThelyphonusEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;

/** Own atlas; no vanilla glowing-eye overlay across the custom head. */
public final class ThelyphonusRenderer extends MobRenderer<ThelyphonusEntity, LivingEntityRenderState, ThelyphonusModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("gonzotech", "textures/entity/thelyphonus.png");
    public ThelyphonusRenderer(EntityRendererProvider.Context context) { super(context, new ThelyphonusModel(), .6F); }
    @Override public LivingEntityRenderState createRenderState() { return new LivingEntityRenderState(); }
    @Override public ResourceLocation getTextureLocation(LivingEntityRenderState state) { return TEXTURE; }
    @Override protected void scale(LivingEntityRenderState state, PoseStack pose) { pose.scale(.75F, .75F, .75F); }
    @Override protected float getFlipDegrees() { return 180; }
}
