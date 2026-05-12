package dev.tr4shy.thruster.index;

import dev.tr4shy.thruster.ThrusterAddon;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ThrusterParticleTypes {
    public static final DeferredRegister<ParticleType<?>> REGISTER =
            DeferredRegister.create(Registries.PARTICLE_TYPE, ThrusterAddon.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PLUME =
            REGISTER.register("plume", () -> new SimpleParticleType(false) {
            });

    private ThrusterParticleTypes() {
    }
}
