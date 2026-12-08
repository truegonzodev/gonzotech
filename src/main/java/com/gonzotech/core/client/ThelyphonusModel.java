package com.gonzotech.core.client;

import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Vanilla 1.21.4 body/legs + authored Bedrock head. Atlas: vanilla left, head U+64.
 * Bedrock -> Java: X/Y reflected; local rotations (-X,-Y,+Z). No UV rescaling.
 */
public final class ThelyphonusModel extends SpiderModel {
    public ThelyphonusModel() { super(createLayer().bakeRoot()); }
    public static LayerDefinition createLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        int i = 15;
        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0, 15, -4));
        addAuthorHead(head);
        partdefinition.addOrReplaceChild(
            "body0", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 15.0F, 0.0F)
        );
        partdefinition.addOrReplaceChild(
            "body1", CubeListBuilder.create().texOffs(0, 12).addBox(-5.0F, -4.0F, -6.0F, 10.0F, 8.0F, 12.0F), PartPose.offset(0.0F, 15.0F, 9.0F)
        );
        CubeListBuilder cubelistbuilder = CubeListBuilder.create().texOffs(18, 0).addBox(-15.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F);
        CubeListBuilder cubelistbuilder1 = CubeListBuilder.create().texOffs(18, 0).mirror().addBox(-1.0F, -1.0F, -1.0F, 16.0F, 2.0F, 2.0F);
        float f = (float) (Math.PI / 4);
        float f1 = (float) (Math.PI / 8);
        partdefinition.addOrReplaceChild(
            "right_hind_leg", cubelistbuilder, PartPose.offsetAndRotation(-4.0F, 15.0F, 2.0F, 0.0F, (float) (Math.PI / 4), (float) (-Math.PI / 4))
        );
        partdefinition.addOrReplaceChild(
            "left_hind_leg", cubelistbuilder1, PartPose.offsetAndRotation(4.0F, 15.0F, 2.0F, 0.0F, (float) (-Math.PI / 4), (float) (Math.PI / 4))
        );
        partdefinition.addOrReplaceChild(
            "right_middle_hind_leg", cubelistbuilder, PartPose.offsetAndRotation(-4.0F, 15.0F, 1.0F, 0.0F, (float) (Math.PI / 8), -0.58119464F)
        );
        partdefinition.addOrReplaceChild(
            "left_middle_hind_leg", cubelistbuilder1, PartPose.offsetAndRotation(4.0F, 15.0F, 1.0F, 0.0F, (float) (-Math.PI / 8), 0.58119464F)
        );
        partdefinition.addOrReplaceChild(
            "right_middle_front_leg", cubelistbuilder, PartPose.offsetAndRotation(-4.0F, 15.0F, 0.0F, 0.0F, (float) (-Math.PI / 8), -0.58119464F)
        );
        partdefinition.addOrReplaceChild(
            "left_middle_front_leg", cubelistbuilder1, PartPose.offsetAndRotation(4.0F, 15.0F, 0.0F, 0.0F, (float) (Math.PI / 8), 0.58119464F)
        );
        partdefinition.addOrReplaceChild(
            "right_front_leg", cubelistbuilder, PartPose.offsetAndRotation(-4.0F, 15.0F, -1.0F, 0.0F, (float) (-Math.PI / 4), (float) (-Math.PI / 4))
        );
        partdefinition.addOrReplaceChild(
            "left_front_leg", cubelistbuilder1, PartPose.offsetAndRotation(4.0F, 15.0F, -1.0F, 0.0F, (float) (Math.PI / 4), (float) (Math.PI / 4))
        );
        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    private static void addAuthorHead(PartDefinition head) {
        head.addOrReplaceChild("author_cube_0", CubeListBuilder.create().texOffs(64, 0).addBox(-4F, -4F, -7F, 8F, 8F, 8F),
            PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("author_cube_1", CubeListBuilder.create().texOffs(96, 10).addBox(0F, -1.5F, -1.5F, 2F, 2F, 3F),
            PartPose.offsetAndRotation(0.3F, 0.9F, -7.1F, -0.6272479F, -0.2136335F, 0.1524962F));
        head.addOrReplaceChild("author_cube_2", CubeListBuilder.create().texOffs(64, 28).addBox(1F, -6F, -8F, 4F, 0F, 5F),
            PartPose.offsetAndRotation(3.5F, 7.2F, -6.5F, -0.1668837F, 0.3707893F, -0.1653488F));
        head.addOrReplaceChild("author_cube_3", CubeListBuilder.create().texOffs(64, 16).addBox(-4F, -9F, -11F, 4F, 4F, 8F),
            PartPose.offsetAndRotation(-1F, 7F, -0.5F, -0.1582994F, 0.1893539F, 0.0743481F));
        head.addOrReplaceChild("author_cube_4", CubeListBuilder.create().texOffs(96, 0).addBox(-4F, -7F, -6F, 3F, 2F, 3F),
            PartPose.offsetAndRotation(-3.5F, 7.2F, -6.5F, -0.1668837F, -0.3707893F, 0.1653488F));
        head.addOrReplaceChild("author_cube_5", CubeListBuilder.create().texOffs(82, 28).addBox(-5F, -6F, -8F, 4F, 0F, 5F),
            PartPose.offsetAndRotation(-3.5F, 7.2F, -6.5F, -0.1668837F, -0.3707893F, 0.1653488F));
        head.addOrReplaceChild("author_cube_6", CubeListBuilder.create().texOffs(88, 16).addBox(0F, -9F, -11F, 4F, 4F, 8F),
            PartPose.offsetAndRotation(1F, 7F, -0.5F, -0.1582994F, -0.1893539F, -0.0743481F));
        head.addOrReplaceChild("author_cube_7", CubeListBuilder.create().texOffs(64, 33).addBox(-2F, -1.5F, -1.5F, 2F, 2F, 3F),
            PartPose.offsetAndRotation(-0.3F, 0.9F, -7.1F, -0.6272479F, 0.2136335F, -0.1524962F));
        head.addOrReplaceChild("author_cube_8", CubeListBuilder.create().texOffs(96, 5).addBox(1F, -7F, -6F, 3F, 2F, 3F),
            PartPose.offsetAndRotation(3.5F, 7.2F, -6.5F, -0.1668837F, 0.3707893F, -0.1653488F));
    }
}
