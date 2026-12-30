package dev.abyssaledge.client.render;

import dev.abyssaledge.AbyssalEdge;
import dev.abyssaledge.item.AbyssalBladeItem;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class AbyssalBladeRenderer extends GeoItemRenderer<AbyssalBladeItem> {
    public AbyssalBladeRenderer() {
        super(new DefaultedItemGeoModel<>(AbyssalEdge.id("abyssal_blade")));
        addRenderLayer(new AutoGlowingGeoLayer<>(this)); // abyssal_blade_glowmask.png
    }
}
