package dev.c4chr79.rx7sakura.client.render.model;

import dev.c4chr79.rx7sakura.Rx7SakuraMod;
import dev.c4chr79.rx7sakura.entity.Rx7Entity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** RX-7 body plus separate animated bonnet, engine, fan and windscreen wipers. */
public class Rx7Model extends EntityModel<Rx7Entity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Rx7SakuraMod.id("rx7"), "main");
    private final ModelPart body, headlamps, hood, engine, fan, leftWiper, rightWiper;

    public Rx7Model(ModelPart root) {
        body = root.getChild("body"); headlamps = root.getChild("headlamps");
        hood = root.getChild("hood"); engine = root.getChild("engine"); fan = engine.getChild("fan");
        leftWiper = root.getChild("left_wiper"); rightWiper = root.getChild("right_wiper");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData(); ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create()
                .uv(0,0).cuboid(-13,-5,-24,26,5,48).uv(0,0).cuboid(-10,-8,-14,20,3,28)
                .uv(0,0).cuboid(-15,-4,-24,30,3,4).uv(0,0).cuboid(-15,-4,20,30,3,4)
                .uv(64,0).cuboid(-9,-13,-10,18,2,2).uv(64,0).cuboid(-8,-13,8,16,2,2)
                .uv(64,0).cuboid(-9,-12,-8,2,6,16).uv(64,0).cuboid(7,-12,-8,2,6,16)
                .uv(0,0).cuboid(-9,-13,-9,18,2,18).uv(0,0).cuboid(-16,-5,-19,3,3,12)
                .uv(0,0).cuboid(13,-5,-19,3,3,12).uv(0,0).cuboid(-16,-5,7,3,3,12)
                .uv(0,0).cuboid(13,-5,7,3,3,12).uv(74,74).cuboid(-15,-2,-9,30,2,18)
                .uv(0,0).cuboid(-12,-2,21,24,2,4).uv(0,100).cuboid(-17,-4,-17,4,9,8)
                .uv(0,100).cuboid(13,-4,-17,4,9,8).uv(0,100).cuboid(-17,-4,9,4,9,8)
                .uv(0,100).cuboid(13,-4,9,4,9,8).uv(120,16).cuboid(-13,-5,-23,2,1,2)
                .uv(120,16).cuboid(11,-5,-23,2,1,2).uv(120,32).cuboid(-12,-5,23,8,2,1)
                .uv(120,32).cuboid(4,-5,23,8,2,1).uv(120,48).cuboid(-8,-2,23,2,2,3)
                .uv(120,48).cuboid(6,-2,23,2,2,3).uv(0,0).cuboid(-12,-9,-8,3,2,3)
                .uv(0,0).cuboid(9,-9,-8,3,2,3).uv(0,0).cuboid(-14,-10,17,2,4,2)
                .uv(0,0).cuboid(12,-10,17,2,4,2).uv(0,0).cuboid(-16,-7,16,32,2,8),
                ModelTransform.pivot(0,20,0));
        root.addChild("headlamps",ModelPartBuilder.create().uv(120,0).cuboid(-10,-6,-23,7,1,2).uv(120,0).cuboid(3,-6,-23,7,1,2),ModelTransform.pivot(0,20,0));
        // Hinged bonnet: its rear edge is the pivot, so rotation lifts the front into service position.
        root.addChild("hood",ModelPartBuilder.create().uv(0,0).cuboid(-10,0,-13,20,1,13),ModelTransform.pivot(0,14,-4));
        ModelPartData engine=root.addChild("engine",ModelPartBuilder.create()
                .uv(150,0).cuboid(-5,-3,-5,10,5,9).uv(150,16).cuboid(-7,-2,-4,2,3,8)
                .uv(150,16).cuboid(5,-2,-4,2,3,8).uv(150,28).cuboid(-4,-5,-3,8,2,6)
                .uv(150,40).cuboid(-3,2,-2,6,2,4).uv(150,52).cuboid(-2,-6,-5,4,2,3),ModelTransform.pivot(0,14,-14));
        engine.addChild("fan",ModelPartBuilder.create().uv(150,60).cuboid(-5,-1,0,10,2,1).uv(150,60).cuboid(-1,-5,0,2,10,1),ModelTransform.pivot(0,0,-5));
        root.addChild("left_wiper",ModelPartBuilder.create().uv(190,0).cuboid(0,0,0,8,1,1),ModelTransform.pivot(-8,9,-12));
        root.addChild("right_wiper",ModelPartBuilder.create().uv(190,0).cuboid(-8,0,0,8,1,1),ModelTransform.pivot(8,9,-12));
        return TexturedModelData.of(data,256,128);
    }

    public void renderHeadlamps(MatrixStack matrices,VertexConsumer vertices,int light,int overlay){headlamps.render(matrices,vertices,light,overlay);}
    public void renderFeatures(Rx7Entity entity,MatrixStack matrices,VertexConsumer vertices,int light,int overlay,float tickDelta){
        if(entity.isHoodOpen()){
            hood.pitch=-0.72f;
            hood.render(matrices,vertices,light,overlay);
            engine.render(matrices,vertices,light,overlay);
            fan.roll=entity.isEngineRunning()?(entity.age+tickDelta)*0.55f:0.0f;
            fan.render(matrices,vertices,light,overlay);
        } else { hood.pitch=0; }
        if(entity.areWipersOn()){
            float angle=MathHelper.sin((entity.age+tickDelta)*0.30f)*0.62f;
            leftWiper.roll=angle; rightWiper.roll=-angle;
            leftWiper.render(matrices,vertices,light,overlay); rightWiper.render(matrices,vertices,light,overlay);
        }
    }
    @Override public void setAngles(Rx7Entity entity,float limbAngle,float limbDistance,float animationProgress,float headYaw,float headPitch){}
    @Override public void render(MatrixStack matrices,VertexConsumer vertices,int light,int overlay,float red,float green,float blue,float alpha){body.render(matrices,vertices,light,overlay,red,green,blue,alpha);}
}
