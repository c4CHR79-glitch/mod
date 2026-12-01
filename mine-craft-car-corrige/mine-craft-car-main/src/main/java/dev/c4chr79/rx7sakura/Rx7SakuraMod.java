package dev.c4chr79.rx7sakura;

import dev.c4chr79.rx7sakura.entity.Rx7Entity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class Rx7SakuraMod implements ModInitializer {
    public static final String MOD_ID="rx7sakura";
    public static final Identifier VEHICLE_ACTION=id("vehicle_action");
    public static final EntityType<Rx7Entity> RX7=Registry.register(Registries.ENTITY_TYPE,id("rx7"),FabricEntityTypeBuilder.create(SpawnGroup.MISC,Rx7Entity::new).dimensions(EntityDimensions.fixed(2.15f,1.25f)).trackRangeBlocks(24).trackedUpdateRate(1).forceTrackedVelocityUpdates(true).build());
    public static final SoundEvent RX7_ENGINE=Registry.register(Registries.SOUND_EVENT,id("rx7_engine"),SoundEvent.of(id("rx7_engine")));
    public static final Item RX7_SPAWN_EGG=Registry.register(Registries.ITEM,id("rx7_spawn_egg"),new SpawnEggItem(asMob(RX7),0xf4f1ed,0xe7a6c1,new Item.Settings()));
    @Override public void onInitialize(){
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries->entries.add(RX7_SPAWN_EGG));
        ServerPlayNetworking.registerGlobalReceiver(VEHICLE_ACTION,(server,player,handler,buf,response)->{
            int entityId=buf.readVarInt(); byte action=buf.readByte();
            server.execute(()->{
                if(!(player.getWorld().getEntityById(entityId) instanceof Rx7Entity car)||player.squaredDistanceTo(car)>36.0)return;
                if(action==0&&player.getVehicle()==car)car.toggleWipers();
                else if(action==1&&player.getVehicle()==car)car.honk();
                else if(action==2&&!player.hasVehicle())car.toggleHood();
            });
        });
    }
    /** SpawnEggItem exige un EntityType<? extends MobEntity> ; la voiture n'est pas un mob, d'où le cast (sans risque, génériques effacés). */
    @SuppressWarnings("unchecked")
    private static EntityType<? extends MobEntity> asMob(EntityType<?> type){return (EntityType<? extends MobEntity>)type;}
    public static Identifier id(String path){return new Identifier(MOD_ID,path);}
}
