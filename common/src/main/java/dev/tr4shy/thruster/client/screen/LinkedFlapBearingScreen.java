package dev.tr4shy.thruster.client.screen;

import dev.tr4shy.thruster.ThrusterAddon;
import dev.tr4shy.thruster.content.flap.LinkedFlapBearingMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class LinkedFlapBearingScreen extends AbstractThrusterLinkScreen<LinkedFlapBearingMenu> {
    private static final ResourceLocation BACKGROUND = ThrusterAddon.path("textures/gui/linked_flap_bearing_gui.png");

    public LinkedFlapBearingScreen(final LinkedFlapBearingMenu menu, final Inventory playerInventory, final Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void renderBg(final GuiGraphics guiGraphics, final float partialTicks, final int mouseX, final int mouseY) {
        guiGraphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
    }
}
