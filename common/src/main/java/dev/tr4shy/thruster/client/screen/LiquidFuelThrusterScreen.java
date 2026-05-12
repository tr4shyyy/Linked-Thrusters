package dev.tr4shy.thruster.client.screen;

import dev.tr4shy.thruster.content.block.LiquidFuelThrusterMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class LiquidFuelThrusterScreen extends AbstractThrusterLinkScreen<LiquidFuelThrusterMenu> {
    public LiquidFuelThrusterScreen(final LiquidFuelThrusterMenu menu, final Inventory playerInventory, final Component title) {
        super(menu, playerInventory, title);
    }
}
