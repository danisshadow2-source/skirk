package dev.abyssaledge.client;

import dev.abyssaledge.AbyssalEdge;
import dev.abyssaledge.client.particle.AbyssParticles;
import dev.abyssaledge.client.render.CrystalSpearRenderer;
import dev.abyssaledge.client.render.SubtletyHud;
import dev.abyssaledge.client.render.VoidRiftRenderer;
import dev.abyssaledge.registry.ModRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = AbyssalEdge.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) {
        e.register(ClientEvents.SKILL);
        e.register(ClientEvents.BURST);
    }

    @SubscribeEvent
    public static void layers(RegisterGuiLayersEvent e) {
        e.registerAbove(VanillaGuiLayers.HOTBAR, AbyssalEdge.id("subtlety"), SubtletyHud::render);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModRegistry.VOID_RIFT.get(), VoidRiftRenderer::new);
        e.registerEntityRenderer(ModRegistry.CRYSTAL_SPEAR.get(), CrystalSpearRenderer::new);
    }

    @SubscribeEvent
    public static void particles(RegisterParticleProvidersEvent e) {
        e.registerSpriteSet(ModRegistry.SLASH.get(), AbyssParticles.Slash.Provider::new);
        e.registerSpriteSet(ModRegistry.SHARD.get(), AbyssParticles.Shard.Provider::new);
        e.registerSpriteSet(ModRegistry.MOTE.get(), AbyssParticles.Mote.Provider::new);
    }
}
