package dev.c4chr79.rx7sakura.client;

import dev.c4chr79.rx7sakura.Rx7SakuraMod;
import dev.c4chr79.rx7sakura.client.render.Rx7Renderer;
import dev.c4chr79.rx7sakura.client.render.model.Rx7ModelLayers;
import dev.c4chr79.rx7sakura.client.sound.Rx7EngineSound;
import dev.c4chr79.rx7sakura.entity.Rx7Entity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.Comparator;
import java.util.Map;
import java.util.WeakHashMap;

@Environment(EnvType.CLIENT)
public class Rx7SakuraClient implements ClientModInitializer {
    private static final Map<Rx7Entity,Rx7EngineSound> ENGINE_SOUNDS=new WeakHashMap<>();
    private static KeyBinding wipersKey,hornKey,hoodKey;
    @Override public void onInitializeClient(){
        Rx7ModelLayers.register();
        EntityRendererRegistry.register(Rx7SakuraMod.RX7,Rx7Renderer::new);
        wipersKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.rx7sakura.wipers",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_V,"category.rx7sakura"));
        hornKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.rx7sakura.horn",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_H,"category.rx7sakura"));
        hoodKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.rx7sakura.hood",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_K,"category.rx7sakura"));
        ClientTickEvents.END_CLIENT_TICK.register(Rx7SakuraClient::tick);
        HudRenderCallback.EVENT.register(Rx7SakuraClient::renderHud);
    }
    private static void tick(MinecraftClient client){
        if(client.world==null||client.player==null){ENGINE_SOUNDS.clear();return;}
        while(wipersKey.wasPressed())sendAction(client,0);
        while(hornKey.wasPressed())sendAction(client,1);
        while(hoodKey.wasPressed())sendAction(client,2);
        for(Rx7Entity car:client.world.getEntitiesByClass(Rx7Entity.class,client.player.getBoundingBox().expand(24),e->e.isAlive())){
            if(!car.isEngineRunning())continue;
            Rx7EngineSound sound=ENGINE_SOUNDS.get(car);
            if(sound==null||sound.isDone()){sound=new Rx7EngineSound(car);ENGINE_SOUNDS.put(car,sound);client.getSoundManager().play(sound);}
        }
        ENGINE_SOUNDS.entrySet().removeIf(entry->entry.getKey().isRemoved()||entry.getValue().isDone());
    }
    private static void sendAction(MinecraftClient client,int action){
        if(client.player==null||client.world==null)return;
        Rx7Entity car;
        if(action==2){
            car=client.world.getEntitiesByClass(Rx7Entity.class,client.player.getBoundingBox().expand(6),e->e.isAlive())
                    .stream().min(Comparator.comparingDouble(e->client.player.squaredDistanceTo(e))).orElse(null);
        }else car=client.player.getVehicle() instanceof Rx7Entity driven?driven:null;
        if(car==null)return;
        net.minecraft.network.PacketByteBuf packet=net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
        packet.writeVarInt(car.getId());packet.writeByte(action);ClientPlayNetworking.send(Rx7SakuraMod.VEHICLE_ACTION,packet);
    }
    private static void renderHud(DrawContext context,float tickDelta){
        MinecraftClient client=MinecraftClient.getInstance();if(client.player==null||!(client.player.getVehicle() instanceof Rx7Entity car))return;
        String label="VITESSE  "+Math.round(car.getSpeedKmh())+" km/h";int x=10,y=10,w=client.textRenderer.getWidth(label)+12;
        context.fill(x,y,x+w,y+22,0xA9000000);context.drawTextWithShadow(client.textRenderer,Text.literal(label),x+6,y+7,0xFFFFFFFF);
    }
}
