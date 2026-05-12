package dev.tr4shy.thruster.index;

import com.tterrag.registrate.builders.MenuBuilder.ForgeMenuFactory;
import com.tterrag.registrate.builders.MenuBuilder.ScreenFactory;
import com.tterrag.registrate.util.entry.MenuEntry;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import dev.tr4shy.thruster.ThrusterAddon;
import dev.tr4shy.thruster.client.screen.CommercialJetEngineScreen;
import dev.tr4shy.thruster.client.screen.CreativeThrusterScreen;
import dev.tr4shy.thruster.client.screen.LinkedFlapBearingScreen;
import dev.tr4shy.thruster.client.screen.LiquidFuelThrusterScreen;
import dev.tr4shy.thruster.content.block.CommercialJetEngineMenu;
import dev.tr4shy.thruster.content.block.CreativeThrusterMenu;
import dev.tr4shy.thruster.content.block.LiquidFuelThrusterMenu;
import dev.tr4shy.thruster.content.flap.LinkedFlapBearingMenu;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class ThrusterMenuTypes {
    public static final MenuEntry<CommercialJetEngineMenu> COMMERCIAL_JET_ENGINE =
            register("commercial_jet_engine", CommercialJetEngineMenu::new, () -> CommercialJetEngineScreen::new);
    public static final MenuEntry<LiquidFuelThrusterMenu> LIQUID_FUEL_THRUSTER =
            register("liquid_fuel_thruster", LiquidFuelThrusterMenu::new, () -> LiquidFuelThrusterScreen::new);
    public static final MenuEntry<CreativeThrusterMenu> CREATIVE_THRUSTER =
            register("creative_thruster", CreativeThrusterMenu::new, () -> CreativeThrusterScreen::new);
    public static final MenuEntry<LinkedFlapBearingMenu> LINKED_FLAP_BEARING =
            register("linked_flap_bearing", LinkedFlapBearingMenu::new, () -> LinkedFlapBearingScreen::new);

    private static <C extends AbstractContainerMenu, S extends Screen & MenuAccess<C>> MenuEntry<C> register(
            final String name, final ForgeMenuFactory<C> factory, final NonNullSupplier<ScreenFactory<C, S>> screenFactory) {
        return ThrusterAddon.getRegistrate()
                .menu(name, factory, screenFactory)
                .register();
    }

    public static void init() {
    }
}
