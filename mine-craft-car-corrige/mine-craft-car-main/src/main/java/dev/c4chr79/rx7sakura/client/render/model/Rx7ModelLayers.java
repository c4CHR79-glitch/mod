package dev.c4chr79.rx7sakura.client.render.model;

import dev.c4chr79.rx7sakura.Rx7SakuraMod;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;

/** Registers the custom model layer used by the RX-7 renderer. */
public final class Rx7ModelLayers {
    private Rx7ModelLayers() {}

    public static void register() {
        EntityModelLayerRegistry.registerModelLayer(Rx7Model.LAYER, Rx7Model::getTexturedModelData);
    }
}
