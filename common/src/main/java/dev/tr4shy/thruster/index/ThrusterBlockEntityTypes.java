package dev.tr4shy.thruster.index;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.simulated_team.simulated.service.SimInventoryService;
import dev.tr4shy.thruster.ThrusterAddon;
import dev.tr4shy.thruster.content.block.CommercialJetEngineBlockEntity;
import dev.tr4shy.thruster.content.block.CreativeThrusterBlockEntity;
import dev.tr4shy.thruster.content.block.LiquidFuelThrusterBlockEntity;
import dev.tr4shy.thruster.content.flap.FlapBearingBlockEntity;
import dev.tr4shy.thruster.content.flap.SmartFlapBearingBlockEntity;
import dev.tr4shy.thruster.client.renderer.TiltAdapterRenderer;
import dev.tr4shy.thruster.client.renderer.FlapBearingRenderer;
import dev.tr4shy.thruster.content.tilt_adapter.TiltAdapterBlockEntity;

public class ThrusterBlockEntityTypes {
    private static final SimulatedRegistrate REGISTRATE = ThrusterAddon.getRegistrate();

    public static final BlockEntityEntry<LiquidFuelThrusterBlockEntity> LIQUID_FUEL_THRUSTER = REGISTRATE
            .blockEntity("liquid_fuel_thruster", LiquidFuelThrusterBlockEntity::new)
            .onRegister(SimInventoryService.INSTANCE.registerTank((be, dir) -> be.getExposedTank(dir)))
            .validBlocks(ThrusterBlocks.LIQUID_FUEL_THRUSTER)
            .register();

    public static final BlockEntityEntry<CommercialJetEngineBlockEntity> COMMERCIAL_JET_ENGINE = REGISTRATE
            .blockEntity("commercial_jet_engine", CommercialJetEngineBlockEntity::new)
            .onRegister(SimInventoryService.INSTANCE.registerTank((be, dir) -> be.getExposedTank(dir)))
            .validBlocks(ThrusterBlocks.COMMERCIAL_JET_ENGINE)
            .register();

    public static final BlockEntityEntry<CreativeThrusterBlockEntity> CREATIVE_THRUSTER = REGISTRATE
            .blockEntity("creative_thruster", CreativeThrusterBlockEntity::new)
            .validBlocks(ThrusterBlocks.CREATIVE_THRUSTER)
            .register();

    public static final BlockEntityEntry<TiltAdapterBlockEntity> TILT_ADAPTER = REGISTRATE
            .blockEntity("tilt_adapter", TiltAdapterBlockEntity::new)
            .validBlocks(ThrusterBlocks.TILT_ADAPTER)
            .renderer(() -> TiltAdapterRenderer::new)
            .register();

    public static final BlockEntityEntry<FlapBearingBlockEntity> FLAP_BEARING = REGISTRATE
            .blockEntity("andesite_flap_bearing", FlapBearingBlockEntity::new)
            .validBlocks(ThrusterBlocks.ANDESITE_FLAP_BEARING)
            .renderer(() -> FlapBearingRenderer::new)
            .register();

    public static final BlockEntityEntry<SmartFlapBearingBlockEntity> SMART_FLAP_BEARING = REGISTRATE
            .blockEntity("smart_flap_bearing", SmartFlapBearingBlockEntity::new)
            .validBlocks(ThrusterBlocks.SMART_FLAP_BEARING)
            .renderer(() -> FlapBearingRenderer::new)
            .register();

    public static void init() {
    }
}
