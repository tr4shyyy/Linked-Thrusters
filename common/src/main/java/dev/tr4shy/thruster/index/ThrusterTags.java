package dev.tr4shy.thruster.index;

import dev.tr4shy.thruster.ThrusterAddon;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

public class ThrusterTags {
    public static final TagKey<Fluid> LIQUID_THRUSTER_FUEL = TagKey.create(Registries.FLUID, ThrusterAddon.path("liquid_thruster_fuel"));

    private ThrusterTags() {
    }
}
