package dev.tr4shy.thruster.content.flap;

import com.simibubi.create.foundation.gui.menu.GhostItemMenu;
import dev.tr4shy.thruster.index.ThrusterMenuTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class LinkedFlapBearingMenu extends GhostItemMenu<SmartFlapBearingBlockEntity> {
    private static final int[] PLAYER_SLOT_X = {14, 36, 58, 80, 102, 124, 146, 168, 190};
    private static final int[] PLAYER_SLOT_Y = {93, 117, 139};
    private static final int HOTBAR_Y = 173;
    private static final int FIRST_EAST_X = 41;
    private static final int SECOND_EAST_X = 58;
    private static final int FIRST_WEST_X = 93;
    private static final int SECOND_WEST_X = 110;
    private static final int FREQUENCY_Y = 36;

    public LinkedFlapBearingMenu(final MenuType<?> type, final int id, final Inventory inv, final RegistryFriendlyByteBuf extraData) {
        super(type, id, inv, extraData);
    }

    public LinkedFlapBearingMenu(final MenuType<?> type, final int id, final Inventory inv, final SmartFlapBearingBlockEntity be) {
        super(type, id, inv, be);
    }

    public static LinkedFlapBearingMenu create(final int id, final Inventory inv, final SmartFlapBearingBlockEntity be) {
        return new LinkedFlapBearingMenu(ThrusterMenuTypes.LINKED_FLAP_BEARING.get(), id, inv, be);
    }

    @Override
    protected SmartFlapBearingBlockEntity createOnClient(final RegistryFriendlyByteBuf extraData) {
        final ClientLevel world = Minecraft.getInstance().level;
        final BlockEntity blockEntity = world.getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof final SmartFlapBearingBlockEntity bearing) {
            bearing.readClient(extraData.readNbt(), extraData.registryAccess());
            return bearing;
        }
        return null;
    }

    @Override
    protected ItemStackHandler createGhostInventory() {
        final ItemStackHandler inventory = new ItemStackHandler(4);
        inventory.setStackInSlot(0, contentHolder.getFrontLink().getNetworkKey().getFirst().getStack().copy());
        inventory.setStackInSlot(1, contentHolder.getFrontLink().getNetworkKey().getSecond().getStack().copy());
        inventory.setStackInSlot(2, contentHolder.getBackLink().getNetworkKey().getFirst().getStack().copy());
        inventory.setStackInSlot(3, contentHolder.getBackLink().getNetworkKey().getSecond().getStack().copy());
        return inventory;
    }

    @Override
    protected boolean allowRepeats() {
        return false;
    }

    @Override
    protected void addSlots() {
        addCustomPlayerSlots();
        addSlot(new SlotItemHandler(ghostInventory, 0, FIRST_EAST_X, FREQUENCY_Y));
        addSlot(new SlotItemHandler(ghostInventory, 1, SECOND_EAST_X, FREQUENCY_Y));
        addSlot(new SlotItemHandler(ghostInventory, 2, FIRST_WEST_X, FREQUENCY_Y));
        addSlot(new SlotItemHandler(ghostInventory, 3, SECOND_WEST_X, FREQUENCY_Y));
    }

    @Override
    protected void saveData(final SmartFlapBearingBlockEntity be) {
        // Left pair in the GUI configures the east/red side of the bearing.
        be.getFrontLink().setFrequency(true, ghostInventory.getStackInSlot(0));
        be.getFrontLink().setFrequency(false, ghostInventory.getStackInSlot(1));
        // Right pair configures the west/blue side.
        be.getBackLink().setFrequency(true, ghostInventory.getStackInSlot(2));
        be.getBackLink().setFrequency(false, ghostInventory.getStackInSlot(3));
    }

    private void addCustomPlayerSlots() {
        for (int row = 0; row < PLAYER_SLOT_Y.length; row++) {
            for (int col = 0; col < PLAYER_SLOT_X.length; col++) {
                final int slotIndex = col + row * 9 + 9;
                addSlot(createPlayerSlot(playerInventory, slotIndex, PLAYER_SLOT_X[col], PLAYER_SLOT_Y[row]));
            }
        }

        for (int hotbarSlot = 0; hotbarSlot < PLAYER_SLOT_X.length; hotbarSlot++) {
            addSlot(createPlayerSlot(playerInventory, hotbarSlot, PLAYER_SLOT_X[hotbarSlot], HOTBAR_Y));
        }
    }
}
