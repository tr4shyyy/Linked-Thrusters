package dev.tr4shy.thruster;

import com.tterrag.registrate.util.nullness.NonNullSupplier;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.tr4shy.thruster.index.ThrusterBlockEntityTypes;
import dev.tr4shy.thruster.index.ThrusterBlocks;
import dev.tr4shy.thruster.index.ThrusterContraptions;
import dev.tr4shy.thruster.index.ThrusterMenuTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ThrusterAddon {
    public static final String MOD_ID = "tr4shy_thruster";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final NonNullSupplier<SimulatedRegistrate> REGISTRATE = NonNullSupplier.lazy(() ->
            (SimulatedRegistrate) new SimulatedRegistrate(path(MOD_ID), MOD_ID)
                    .defaultCreativeTab((ResourceKey<CreativeModeTab>) null));

    public static void init() {
        ThrusterContraptions.init();
        ThrusterBlocks.init();
        ThrusterBlockEntityTypes.init();
        ThrusterMenuTypes.init();
    }

    public static SimulatedRegistrate getRegistrate() {
        return REGISTRATE.get();
    }

    public static ResourceLocation path(final String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
