import com.google.gson.*;
import com.gonzotech.core.client.BabyCreeperModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import java.nio.file.*;
import java.util.*;
import org.joml.Vector3f;

/** Runs real client model classes without a window; never replaces MC classes with test doubles. */
public class BabyCreeperModelSelfTest {
    private static int checks;
    private static void near(float actual,float expected,String message) {
        checks++; if(!Float.isFinite(actual)||Math.abs(actual-expected)>0.00001F)
            throw new AssertionError(message+": "+actual+" != "+expected);
    }
    private static ModelPart.Cube cube(ModelPart part) {
        var cubes=new ArrayList<ModelPart.Cube>();
        part.visit(new PoseStack(),(pose,path,index,c)->cubes.add(c));
        if(cubes.size()!=1)throw new AssertionError("Expected one authored cube");
        return cubes.getFirst();
    }
    private static float[] values(JsonArray array) {
        float[] result=new float[array.size()];for(int i=0;i<result.length;i++)result[i]=array.get(i).getAsFloat();return result;
    }
    private static final class Capture implements VertexConsumer {
        final List<float[]> vertices = new ArrayList<>();
        float[] current;
        public VertexConsumer addVertex(float x,float y,float z){current=new float[]{x,y,z,0,0,0,0,0};vertices.add(current);return this;}
        public VertexConsumer setColor(int r,int g,int b,int a){return this;}
        public VertexConsumer setUv(float u,float v){current[3]=u;current[4]=v;return this;}
        public VertexConsumer setUv1(int u,int v){return this;}
        public VertexConsumer setUv2(int u,int v){return this;}
        public VertexConsumer setNormal(float x,float y,float z){current[5]=x;current[6]=y;current[7]=z;return this;}
    }
    public static void main(String[] args) throws Exception {
        var source=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        var model=new BabyCreeperModel();
        String[] faces={"down","up","north","south","west","east"};
        // Independent source-space corners: 0=min, 1=max (FaceBakery convention).
        int[][][] corners={{{0,0,1},{0,0,0},{1,0,0},{1,0,1}},{{0,1,0},{0,1,1},{1,1,1},{1,1,0}},
            {{1,1,0},{1,0,0},{0,0,0},{0,1,0}},{{0,1,1},{0,0,1},{1,0,1},{1,1,1}},
            {{0,1,0},{0,0,0},{0,0,1},{0,1,1}},{{1,1,1},{1,0,1},{1,0,0},{1,1,0}}};
        float[][] normals={{0,1,0},{0,-1,0},{0,0,-1},{0,0,1},{1,0,0},{-1,0,0}};
        for(var element:source.getAsJsonArray("elements")) {
            var e=element.getAsJsonObject();String name=e.get("name").getAsString();
            var part=model.root().getChild(name);var c=cube(part);
            if(c.getClass().getMethod("compile",PoseStack.Pose.class,VertexConsumer.class,int.class,int.class,int.class)
                    .getDeclaringClass()==ModelPart.Cube.class)throw new AssertionError("Must bypass constructor-cached vanilla/Sodium compile for custom face UVs");
            var emitted=new Capture();part.render(new PoseStack(),emitted,0xF000F0,0,-1);
            if(emitted.vertices.size()!=24)throw new AssertionError("Exactly six quads per cube");
            float[] pivot=values(e.getAsJsonObject("rotation").getAsJsonArray("origin"));
            near(part.x,8-pivot[0],name+" author pivot X");near(part.y,24-pivot[1],name+" author pivot Y");near(part.z,pivot[2]-8,name+" author pivot Z");
            float[] from=values(e.getAsJsonArray("from")),to=values(e.getAsJsonArray("to"));
            near(c.minX+part.x,8-to[0],name+" minX");near(c.maxX+part.x,8-from[0],name+" maxX");
            near(c.minY+part.y,24-to[1],name+" minY");near(c.maxY+part.y,24-from[1],name+" maxY");
            near(c.minZ+part.z,from[2]-8,name+" minZ");near(c.maxZ+part.z,to[2]-8,name+" maxZ");
            for(int f=0;f<6;f++) {
                var poly=c.polygons[f];float[] uv=values(e.getAsJsonObject("faces").getAsJsonObject(faces[f]).getAsJsonArray("uv"));
                near(poly.normal().x,normals[f][0],"normalX");near(poly.normal().y,normals[f][1],"normalY");near(poly.normal().z,normals[f][2],"normalZ");
                for(int v=0;v<4;v++) {
                    var vertex=poly.vertices()[v];var corner=corners[f][v];
                    var out=emitted.vertices.get(f*4+v);
                    near(out[0],(vertex.pos().x+part.x)/16F,name+" emitted X");
                    near(out[1],(vertex.pos().y+part.y)/16F,name+" emitted Y");
                    near(out[2],(vertex.pos().z+part.z)/16F,name+" emitted Z");
                    near(out[3],uv[v<2?0:2]/16F,name+" emitted U");
                    near(out[4],uv[v==0||v==3?1:3]/16F,name+" emitted V");
                    for(int axis=0;axis<3;axis++)near(out[5+axis],normals[f][axis],name+" emitted normal");
                    near(vertex.pos().x+part.x,8-(corner[0]==0?from[0]:to[0]),name+" faceX");
                    near(vertex.pos().y+part.y,24-(corner[1]==0?from[1]:to[1]),name+" faceY");
                    near(vertex.pos().z+part.z,(corner[2]==0?from[2]:to[2])-8,name+" faceZ");
                    near(vertex.u(),uv[v<2?0:2]/16F,name+" U");near(vertex.v(),uv[v==0||v==3?1:3]/16F,name+" V");
                }
            }
        }
        var vanilla=new CreeperModel(CreeperModel.createBodyLayer(CubeDeformation.NONE).bakeRoot());
        Map<String,String> names=Map.of("leftforwardleg","left_front_leg","rightbackleg","right_front_leg",
                "leftbackleg","left_hind_leg","rightforwardleg","right_hind_leg");
        for(float phase:new float[]{0,.25F,1,8,24})for(float speed:new float[]{0,.3F,1}){
            var state=new CreeperRenderState();state.walkAnimationPos=phase;state.walkAnimationSpeed=speed;state.xRot=25;state.yRot=-40;
            model.setupAnim(state);near(state.walkAnimationPos,phase,"input state unchanged");
            var reference=new CreeperRenderState();reference.walkAnimationPos=phase*1.3F;reference.walkAnimationSpeed=speed;reference.xRot=25;reference.yRot=-40;
            vanilla.setupAnim(reference);
            for(var name:names.entrySet())near(model.root().getChild(name.getKey()).xRot,vanilla.root().getChild(name.getValue()).xRot,"vanilla gait x1.3");
            near(model.root().getChild("head").xRot,vanilla.root().getChild("head").xRot,"head pitch");
            near(model.root().getChild("head").yRot,vanilla.root().getChild("head").yRot,"head yaw");
        }
        model.setupAnim(new CreeperRenderState());
        for(var p:model.allParts()){near(p.xRot,0,"idle reset X");near(p.yRot,0,"idle reset Y");}
        var frames=new JsonArray();
        for(int frame=0;frame<2;frame++){
            var s=new CreeperRenderState();if(frame==1){s.walkAnimationPos=1;s.walkAnimationSpeed=.6F;s.yRot=30;s.xRot=15;}model.setupAnim(s);
            var polygons=new JsonArray();
            model.root().visit(new PoseStack(),(pose,path,index,c)->{
                for(var poly:c.polygons){var vertices=new JsonArray();for(var v:poly.vertices()){
                    var point=pose.pose().transformPosition(v.pos().x/16,v.pos().y/16,v.pos().z/16,new Vector3f());
                    var vertex=new JsonArray();vertex.add(point.x);vertex.add(point.y);vertex.add(point.z);vertex.add(v.u());vertex.add(v.v());vertices.add(vertex);
                }polygons.add(vertices);}
            });frames.add(polygons);
        }
        Files.writeString(Path.of(args[1]),frames.toString());
        System.out.println("BABY347 PASS: "+checks+" geometry/UV/normal/animation checks on real client model classes");
    }
}
