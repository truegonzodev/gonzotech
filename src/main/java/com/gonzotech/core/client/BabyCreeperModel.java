package com.gonzotech.core.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** Author's Blockbench mesh; face UVs are copied exactly, not converted to box UVs. */
public final class BabyCreeperModel extends EntityModel<CreeperRenderState> {
    private final ModelPart head, leftFront, rightFront, leftBack, rightBack;

    public BabyCreeperModel() {
        super(createRoot());
        head = root.getChild("head");
        leftFront = root.getChild("leftforwardleg");
        leftBack = root.getChild("leftbackleg");
        // The author's two right-leg names are swapped relative to their Z positions.
        rightFront = root.getChild("rightbackleg");
        rightBack = root.getChild("rightforwardleg");
    }

    @Override public void setupAnim(CreeperRenderState state) {
        super.setupAnim(state);
        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;
        float phase = state.walkAnimationPos * 0.6662F * 1.3F;
        float amplitude = 1.4F * state.walkAnimationSpeed;
        // Vanilla diagonal gait: only the phase frequency is multiplied by 1.3.
        rightFront.xRot = leftBack.xRot = Mth.cos(phase) * amplitude;
        leftFront.xRot = rightBack.xRot = Mth.cos(phase + Mth.PI) * amplitude;
    }

    private static ModelPart createRoot() {
        Map<String, ModelPart> parts = new LinkedHashMap<>();
        parts.put("torso", part(new float[]{6F, 2F, 6F}, new float[]{10F, 8F, 9F},
                new float[]{8F, 5F, 7.5F}, new float[][]{
                    new float[]{10F, 4.5F, 8F, 6F},
                    new float[]{10F, 4.5F, 8F, 3F},
                    new float[]{3F, 6F, 5F, 9F},
                    new float[]{6F, 3F, 8F, 6F},
                    new float[]{6.5F, 6F, 8F, 9F},
                    new float[]{5F, 6F, 6.5F, 9F}}));
        parts.put("head", part(new float[]{5F, 7F, 4.5F}, new float[]{11F, 13F, 10.5F},
                new float[]{8F, 8F, 7.5F}, new float[][]{
                    new float[]{9F, 0F, 6F, 3F},
                    new float[]{3F, 9F, 0F, 6F},
                    new float[]{0F, 0F, 3F, 3F},
                    new float[]{3F, 0F, 6F, 3F},
                    new float[]{3F, 3F, 6F, 6F},
                    new float[]{0F, 3F, 3F, 6F}}));
        parts.put("leftforwardleg", part(new float[]{5F, 0F, 4F}, new float[]{8F, 3F, 7F},
                new float[]{6.5F, 2.5F, 6.5F}, new float[][]{
                    new float[]{10.5F, 1.5F, 9F, 3F},
                    new float[]{3F, 10.5F, 1.5F, 9F},
                    new float[]{8F, 6F, 9.5F, 7.5F},
                    new float[]{0F, 9F, 1.5F, 10.5F},
                    new float[]{9F, 0F, 10.5F, 1.5F},
                    new float[]{8F, 7.5F, 9.5F, 9F}}));
        parts.put("rightforwardleg", part(new float[]{8F, 0F, 8F}, new float[]{11F, 3F, 11F},
                new float[]{9.5F, 2.5F, 8.5F}, new float[][]{
                    new float[]{10.5F, 10.5F, 9F, 12F},
                    new float[]{9F, 12F, 7.5F, 10.5F},
                    new float[]{10.5F, 1.5F, 12F, 3F},
                    new float[]{4.5F, 10.5F, 6F, 12F},
                    new float[]{6F, 10.5F, 7.5F, 12F},
                    new float[]{3F, 10.5F, 4.5F, 12F}}));
        parts.put("leftbackleg", part(new float[]{5F, 0F, 8F}, new float[]{8F, 3F, 11F},
                new float[]{6.5F, 2.5F, 8.5F}, new float[][]{
                    new float[]{3F, 10.5F, 1.5F, 12F},
                    new float[]{12F, 1.5F, 10.5F, 0F},
                    new float[]{9.5F, 7.5F, 11F, 9F},
                    new float[]{10F, 4.5F, 11.5F, 6F},
                    new float[]{0F, 10.5F, 1.5F, 12F},
                    new float[]{10F, 3F, 11.5F, 4.5F}}));
        parts.put("rightbackleg", part(new float[]{8F, 0F, 4F}, new float[]{11F, 3F, 7F},
                new float[]{9.5F, 2.5F, 6.5F}, new float[][]{
                    new float[]{11F, 6F, 9.5F, 7.5F},
                    new float[]{10.5F, 10.5F, 9F, 9F},
                    new float[]{3F, 9F, 4.5F, 10.5F},
                    new float[]{6F, 9F, 7.5F, 10.5F},
                    new float[]{7.5F, 9F, 9F, 10.5F},
                    new float[]{4.5F, 9F, 6F, 10.5F}}));
        return new ModelPart(List.of(), parts);
    }

    /** Source coordinates: X/Y up, centred on (8,0,8). Entity coordinates: X/Y flipped, ground Y=24. */
    private static ModelPart part(float[] from, float[] to, float[] pivot, float[][] faceUvs) {
        float px = 8 - pivot[0], py = 24 - pivot[1], pz = pivot[2] - 8;
        var cube = new FaceUvCube(
                pivot[0] - to[0], pivot[1] - to[1], from[2] - pivot[2],
                to[0] - from[0], to[1] - from[1], to[2] - from[2],
                32, 32);
        // Same vertex order and face-UV orientation as vanilla FaceBakery, including reversed UV ranges.
        float[] bounds = new float[6];
        bounds[Direction.WEST.get3DDataValue()] = from[0];
        bounds[Direction.DOWN.get3DDataValue()] = from[1];
        bounds[Direction.NORTH.get3DDataValue()] = from[2];
        bounds[Direction.EAST.get3DDataValue()] = to[0];
        bounds[Direction.UP.get3DDataValue()] = to[1];
        bounds[Direction.SOUTH.get3DDataValue()] = to[2];
        Direction[] faces = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
        for (int face = 0; face < faces.length; face++) {
            Direction direction = faces[face];
            var uv = new BlockFaceUV(faceUvs[face], 0);
            var vertices = new ModelPart.Vertex[4];
            for (int i = 0; i < 4; i++) {
                var v = FaceInfo.fromFacing(direction).getVertexInfo(i);
                vertices[i] = new ModelPart.Vertex(pivot[0] - bounds[v.xFace], pivot[1] - bounds[v.yFace],
                        bounds[v.zFace] - pivot[2], uv.getU(i) / 16F, uv.getV(i) / 16F);
            }
            cube.polygons[face] = new ModelPart.Polygon(vertices,
                    new Vector3f(-direction.getStepX(), -direction.getStepY(), direction.getStepZ()));
        }
        var result = new ModelPart(List.of(cube), Map.of());
        var pose = PartPose.offset(px, py, pz);
        result.setInitialPose(pose);
        result.loadPose(pose);
        return result;
    }

    /** Sodium caches constructor box UVs in Cube.compile; author face UVs need their own dispatch. */
    private static final class FaceUvCube extends ModelPart.Cube {
        FaceUvCube(float x, float y, float z, float dx, float dy, float dz, float width, float height) {
            super(0, 0, x, y, z, dx, dy, dz, 0, 0, 0, false, width, height, EnumSet.allOf(Direction.class));
        }

        @Override public void compile(PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color) {
            // Deliberately do not call super.compile: that path can use a stale third-party box-UV cache.
            var normal = new Vector3f();
            var position = new Vector3f();
            for (ModelPart.Polygon polygon : polygons) {
                pose.transformNormal(polygon.normal(), normal);
                for (ModelPart.Vertex vertex : polygon.vertices()) {
                    pose.pose().transformPosition(vertex.pos().x / 16F, vertex.pos().y / 16F, vertex.pos().z / 16F, position);
                    buffer.addVertex(position.x, position.y, position.z, color, vertex.u(), vertex.v(),
                            overlay, light, normal.x, normal.y, normal.z);
                }
            }
        }
    }

}
