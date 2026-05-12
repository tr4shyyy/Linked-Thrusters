package dev.tr4shy.thruster.index;

import com.simibubi.create.AllContraptionTypes;
import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.contraptions.Contraption;
import dev.tr4shy.thruster.ThrusterAddon;
import dev.tr4shy.thruster.content.flap.FlapContraption;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;

import java.util.function.Supplier;

public final class ThrusterContraptions {
    public static final Holder.Reference<ContraptionType> FLAP = register("flap", FlapContraption::new);

    private ThrusterContraptions() {
    }

    private static Holder.Reference<ContraptionType> register(final String name, final Supplier<? extends Contraption> factory) {
        final ContraptionType type = new ContraptionType(factory);
        AllContraptionTypes.BY_LEGACY_NAME.put(name, type);
        return Registry.registerForHolder(CreateBuiltInRegistries.CONTRAPTION_TYPE, ThrusterAddon.path(name), type);
    }

    public static void init() {
    }
}
