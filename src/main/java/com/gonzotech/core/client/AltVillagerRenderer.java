package com.gonzotech.core.client;

import com.gonzotech.core.entity.AltVillagerEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Рендерер «альт-жителя»: ванильный меш {@code ModelLayers.VILLAGER}, та же
 * тень 0.5, что у {@code VillagerRenderer}, и скин по варианту сущности
 * (0.3.36): четыре текстуры в {@code textures/entity/alt/}, выбор —
 * взвешенная рулетка 70/15/11/4 в самой сущности. Слоёв профессий/шляп нет:
 * наш житель один на все случаи.
 */
public class AltVillagerRenderer extends MobRenderer<AltVillagerEntity, AltVillagerRenderState, AltVillagerModel> {

    public AltVillagerRenderer(EntityRendererProvider.Context context) {
        super(context, new AltVillagerModel(context.bakeLayer(ModelLayers.VILLAGER)), 0.5F);
        addLayer(new net.minecraft.client.renderer.entity.layers.CrossedArmsItemLayer<AltVillagerRenderState, AltVillagerModel>(this) {
            @Override protected void applyTranslation(AltVillagerRenderState state, com.mojang.blaze3d.vertex.PoseStack pose) {
                if(state.drinking) {
                    // Vanilla WitchItemLayer transform, on the villager's matching nose hierarchy.
                    getParentModel().root().translateAndRotate(pose);
                    getParentModel().getHead().translateAndRotate(pose);
                    getParentModel().getHead().getChild("nose").translateAndRotate(pose);
                    pose.translate(.0625F,.25F,0);
                    pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180));
                    pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(140+(float)Math.sin(state.ageInTicks*.5)*5));
                    pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(10));
                    pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(180));
                } else super.applyTranslation(state, pose);
            }
        });
    }

    @Override
    public void extractRenderState(AltVillagerEntity entity, AltVillagerRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.texture = entity.getVariant().texture();
        net.minecraft.client.renderer.entity.state.HoldingEntityRenderState.extractHoldingEntityRenderState(entity,state,itemModelResolver);
        state.drinking=entity.isDrinking();
        if(entity.isInComa()) {
            state.pose=net.minecraft.world.entity.Pose.SLEEPING;
            state.bedOrientation=entity.getDirection();
            state.walkAnimationSpeed=0;
        }
    }

    @Override
    public ResourceLocation getTextureLocation(AltVillagerRenderState state) {
        return state.texture;
    }

    @Override
    public AltVillagerRenderState createRenderState() {
        return new AltVillagerRenderState();
    }
}
