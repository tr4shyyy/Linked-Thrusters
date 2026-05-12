package dev.tr4shy.thruster.neoforge;

import dev.tr4shy.thruster.ThrusterAddon;
import dev.tr4shy.thruster.index.ThrusterParticleTypes;
import dev.tr4shy.thruster.index.ThrusterSoundEvents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(ThrusterAddon.MOD_ID)
public class ThrusterAddonNeoForge {
    public ThrusterAddonNeoForge(final IEventBus modBus, final ModContainer modContainer) {
        ThrusterAddon.getRegistrate().registerEventListeners(modBus);
        ThrusterParticleTypes.REGISTER.register(modBus);
        ThrusterSoundEvents.REGISTER.register(modBus);
        ThrusterAddon.init();
    }
}
