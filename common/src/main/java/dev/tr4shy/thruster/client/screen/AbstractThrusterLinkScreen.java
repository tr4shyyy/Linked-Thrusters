package dev.tr4shy.thruster.client.screen;

import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.gui.AllIcons;
import dev.tr4shy.thruster.ThrusterAddon;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.network.chat.Component;

public abstract class AbstractThrusterLinkScreen<T extends AbstractContainerMenu> extends AbstractSimiContainerScreen<T> {
    private static final ResourceLocation BACKGROUND = ThrusterAddon.path("textures/gui/thruster_link_gui.png");
    private static final int BACKGROUND_WIDTH = 220;
    private static final int BACKGROUND_HEIGHT = 201;
    private static final int CONFIRM_BUTTON_X = 182;
    private static final int CONFIRM_BUTTON_Y = 36;
    private IconButton confirmButton;

    protected AbstractThrusterLinkScreen(final T menu, final Inventory playerInventory, final Component title) {
        super(menu, playerInventory, title);
	setWindowSize(BACKGROUND_WIDTH, BACKGROUND_HEIGHT);
    }

     @Override
    protected void init() {
        super.init();

        confirmButton = new IconButton(this.leftPos + CONFIRM_BUTTON_X, this.topPos + CONFIRM_BUTTON_Y, AllIcons.I_CONFIRM);
        confirmButton.withCallback(() -> this.minecraft.player.closeContainer());
        addRenderableWidget(confirmButton);
    }

    @Override
    protected void renderBg(final GuiGraphics guiGraphics, final float partialTicks, final int mouseX, final int mouseY) {
        guiGraphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
    }

    @Override
    protected void renderLabels(final GuiGraphics guiGraphics, final int mouseX, final int mouseY) {
    }
}
