package dev.tr4shy.thruster.client.screen;

import dev.tr4shy.thruster.content.block.CreativeThrusterMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class CreativeThrusterScreen extends AbstractThrusterLinkScreen<CreativeThrusterMenu> {
    public CreativeThrusterScreen(final CreativeThrusterMenu menu, final Inventory playerInventory, final Component title) {
        super(menu, playerInventory, title);
    }
}
