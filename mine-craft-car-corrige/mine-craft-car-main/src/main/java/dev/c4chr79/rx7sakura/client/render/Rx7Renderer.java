package dev.c4chr79.rx7sakura.client.render;

import dev.c4chr79.rx7sakura.client.render.model.Rx7Model;
import dev.c4chr79.rx7sakura.entity.Rx7Entity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public class Rx7Renderer extends EntityRenderer<Rx7Entity> {
    private static final Identifier TEXTURE=new Identifier("rx7sakura","textures/entity/rx7.png");
    private final Rx7Model model;
    public Rx7Renderer(EntityRendererFactory.Context context){super(context);model=new Rx7Model(context.getPart(Rx7Model.LAYER));shadowRadius=0.9f;}
    @Override public void render(Rx7Entity entity,float yaw,float tickDelta,MatrixStack matrices,VertexConsumerProvider vertices,int light){
        matrices.push(); matrices.scale(0.78f,0.78f,0.78f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f-entity.getYaw(tickDelta)));
        matrices.scale(-1.0f,-1.0f,1.0f); matrices.translate(0.0f,-1.501f,0.0f); // repère des ModelPart : Y vers le bas
        model.setAngles(entity,0,0,entity.age+tickDelta,0,0);
        model.render(matrices,vertices.getBuffer(model.getLayer(TEXTURE)),light,OverlayTexture.DEFAULT_UV,1,1,1,1);
        model.renderFeatures(entity,matrices,vertices.getBuffer(model.getLayer(TEXTURE)),light,OverlayTexture.DEFAULT_UV,tickDelta);
        if(entity.areHeadlightsOn())model.renderHeadlamps(matrices,vertices.getBuffer(RenderLayer.getEyes(TEXTURE)),0x00F000F0,OverlayTexture.DEFAULT_UV);
        matrices.pop(); super.render(entity,yaw,tickDelta,matrices,vertices,light);
    }
    @Override public Identifier getTexture(Rx7Entity entity){return TEXTURE;}
}
