package dev.tr4shy.thruster.client;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.tr4shy.thruster.ThrusterAddon;

public final class ThrusterPartialModels {
    public static final PartialModel BEARING_TOP_FLAP = block("flap_bearing_top");
    public static final PartialModel TILT_ADAPTER_INPUT_SHAFT = partial("tilt_adapter_input_shaft");
    public static final PartialModel TILT_ADAPTER_OUTPUT_SHAFT = partial("tilt_adapter_output_shaft");
    public static final PartialModel TILT_ADAPTER_GANTRY = partial("tilt_adapter_screw_overlay");
    public static final PartialModel TILT_ADAPTER_SIDE_INDICATOR = partial("tilt_adapter_side_overlay");

    private ThrusterPartialModels() {
    }

    private static PartialModel partial(final String path) {
        return PartialModel.of(ThrusterAddon.path("partial/" + path));
    }

    private static PartialModel block(final String path) {
        return PartialModel.of(ThrusterAddon.path("block/" + path));
    }

    public static void init() {
    }
}
