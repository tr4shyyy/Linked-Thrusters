package dev.tr4shy.thruster.client.screen;

import dev.tr4shy.thruster.content.block.CommercialJetEngineMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class CommercialJetEngineScreen extends AbstractThrusterLinkScreen<CommercialJetEngineMenu> {
    public CommercialJetEngineScreen(final CommercialJetEngineMenu menu, final Inventory playerInventory, final Component title) {
        super(menu, playerInventory, title);
    }
}
