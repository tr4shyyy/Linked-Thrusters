package dev.tr4shy.thruster.neoforge;

import dev.tr4shy.thruster.ThrusterAddon;
import dev.tr4shy.thruster.client.ThrusterPartialModels;
import dev.tr4shy.thruster.client.particle.ThrusterPlumeParticle;
import dev.tr4shy.thruster.index.ThrusterParticleTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(modid = ThrusterAddon.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ThrusterAddonClientNeoForge {
    private ThrusterAddonClientNeoForge() {
    }

    @SubscribeEvent
    public static void registerParticleProviders(final RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ThrusterParticleTypes.PLUME.get(), ThrusterPlumeParticle.Factory::new);
    }

    @SubscribeEvent
    public static void onClientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(ThrusterPartialModels::init);
    }
}
