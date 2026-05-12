package dev.tr4shy.thruster.index;

import com.simibubi.create.AllTags;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntry;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import dev.tr4shy.thruster.ThrusterAddon;
import dev.tr4shy.thruster.content.block.AbstractThrusterBlock;
import dev.tr4shy.thruster.content.block.CommercialJetEngineBlock;
import dev.tr4shy.thruster.content.block.CreativeThrusterBlock;
import dev.tr4shy.thruster.content.block.LiquidFuelThrusterBlock;
import dev.tr4shy.thruster.content.block.ThrusterNozzleBlock;
import dev.tr4shy.thruster.content.flap.FlapBearingBlock;
import dev.tr4shy.thruster.content.flap.SmartFlapBearingBlock;
import dev.tr4shy.thruster.content.tilt_adapter.TiltAdapterBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.client.renderer.RenderType;

import java.util.function.Supplier;

import static com.simibubi.create.foundation.data.ModelGen.customItemModel;
import static com.simibubi.create.foundation.data.TagGen.pickaxeOnly;

public class ThrusterBlocks {
    private static final SimulatedRegistrate REGISTRATE = ThrusterAddon.getRegistrate();

    public static final BlockEntry<ThrusterNozzleBlock> THRUSTER_NOZZLE = REGISTRATE
            .block("thruster_nozzle", ThrusterNozzleBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p
                    .sound(SoundType.COPPER)
                    .noLootTable()
                    .noOcclusion()
                    .strength(-1.0f, 3600000.0f)
                    .isRedstoneConductor((state, level, pos) -> false))
            .register();

    public static final BlockEntry<LiquidFuelThrusterBlock> LIQUID_FUEL_THRUSTER = REGISTRATE
            .block("liquid_fuel_thruster", LiquidFuelThrusterBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p
                    .sound(SoundType.COPPER)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(AbstractThrusterBlock.POWERED) ? 8 : 0)
                    .isRedstoneConductor((state, level, pos) -> false))
            .transform(pickaxeOnly())
            .tag(AllTags.AllBlockTags.SAFE_NBT.tag)
            .item()
            .transform(customItemModel())
            .register();

    public static final BlockEntry<CommercialJetEngineBlock> COMMERCIAL_JET_ENGINE = REGISTRATE
            .block("commercial_jet_engine", CommercialJetEngineBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p
                    .sound(SoundType.COPPER)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(AbstractThrusterBlock.POWERED) ? 8 : 0)
                    .isRedstoneConductor((state, level, pos) -> false))
            .transform(pickaxeOnly())
            .tag(AllTags.AllBlockTags.SAFE_NBT.tag)
            .item()
            .transform(customItemModel())
            .register();

    public static final BlockEntry<CreativeThrusterBlock> CREATIVE_THRUSTER = REGISTRATE
            .block("creative_thruster", CreativeThrusterBlock::new)
            .initialProperties(SharedProperties::softMetal)
            .properties(p -> p
                    .strength(4.0f)
                    .sound(SoundType.AMETHYST)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(AbstractThrusterBlock.POWERED) ? 10 : 4)
                    .isRedstoneConductor((state, level, pos) -> false))
            .transform(pickaxeOnly())
            .tag(AllTags.AllBlockTags.SAFE_NBT.tag)
            .item()
            .transform(customItemModel())
            .register();

    public static final BlockEntry<TiltAdapterBlock> TILT_ADAPTER = REGISTRATE
            .block("tilt_adapter", TiltAdapterBlock::new)
            .initialProperties(SharedProperties::wooden)
            .properties(p -> p
                    .sound(SoundType.WOOD)
                    .strength(2.5f, 2.0f)
                    .noOcclusion())
            .transform(pickaxeOnly())
            .tag(AllTags.AllBlockTags.SAFE_NBT.tag)
            .item()
            .transform(customItemModel("tilt_adapter", "item"))
            .register();

    public static final BlockEntry<FlapBearingBlock> ANDESITE_FLAP_BEARING = REGISTRATE
            .block("andesite_flap_bearing", FlapBearingBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion())
            .addLayer(() -> () -> RenderType.cutout())
            .transform(pickaxeOnly())
            .tag(AllTags.AllBlockTags.SAFE_NBT.tag)
            .item()
            .transform(customItemModel())
            .register();

    public static final BlockEntry<SmartFlapBearingBlock> SMART_FLAP_BEARING = REGISTRATE
            .block("smart_flap_bearing", SmartFlapBearingBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.noOcclusion())
            .addLayer(() -> () -> RenderType.cutout())
            .transform(pickaxeOnly())
            .tag(AllTags.AllBlockTags.SAFE_NBT.tag)
            .item()
            .transform(customItemModel())
            .register();

    public static final BlockEntry<Block> DARK_CARBON = REGISTRATE
            .block("dark_carbon", Block::new)
            .initialProperties(SharedProperties::stone)
            .properties(BlockBehaviour.Properties::requiresCorrectToolForDrops)
            .transform(pickaxeOnly())
            .item()
            .transform(customItemModel())
            .register();

    public static final BlockEntry<Block> LIGHT_CARBON = REGISTRATE
            .block("light_carbon", Block::new)
            .initialProperties(SharedProperties::stone)
            .properties(BlockBehaviour.Properties::requiresCorrectToolForDrops)
            .transform(pickaxeOnly())
            .item()
            .transform(customItemModel())
            .register();

    public static void init() {
    }
}
