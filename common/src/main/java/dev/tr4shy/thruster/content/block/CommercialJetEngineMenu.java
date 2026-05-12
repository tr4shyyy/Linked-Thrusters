package dev.tr4shy.thruster.content.block;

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

public class CommercialJetEngineMenu extends GhostItemMenu<CommercialJetEngineBlockEntity> {
    private static final int[] PLAYER_SLOT_X = {14, 36, 58, 80, 102, 124, 146, 168, 190};
    private static final int[] PLAYER_SLOT_Y = {93, 117, 139};
    private static final int HOTBAR_Y = 173;
    private static final int FIRST_FREQUENCY_X = 92;
    private static final int SECOND_FREQUENCY_X = 110;    
    private static final int FREQUENCY_Y = 36;

    public CommercialJetEngineMenu(final MenuType<?> type, final int id, final Inventory inv, final RegistryFriendlyByteBuf extraData) {
        super(type, id, inv, extraData);
    }

    public CommercialJetEngineMenu(final MenuType<?> type, final int id, final Inventory inv, final CommercialJetEngineBlockEntity be) {
        super(type, id, inv, be);
    }

    public static CommercialJetEngineMenu create(final int id, final Inventory inv, final CommercialJetEngineBlockEntity be) {
        return new CommercialJetEngineMenu(ThrusterMenuTypes.COMMERCIAL_JET_ENGINE.get(), id, inv, be);
    }

    @Override
    protected CommercialJetEngineBlockEntity createOnClient(final RegistryFriendlyByteBuf extraData) {
        final ClientLevel world = Minecraft.getInstance().level;
        final BlockEntity blockEntity = world.getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof final CommercialJetEngineBlockEntity engine) {
            engine.readClient(extraData.readNbt(), extraData.registryAccess());
            return engine;
        }
        return null;
    }

    @Override
    protected ItemStackHandler createGhostInventory() {
        final ItemStackHandler inventory = new ItemStackHandler(2);
        inventory.setStackInSlot(0, contentHolder.getFrequencyBehaviour().getFirstStack().copy());
        inventory.setStackInSlot(1, contentHolder.getFrequencyBehaviour().getSecondStack().copy());
        return inventory;
    }

    @Override
    protected boolean allowRepeats() {
        return false;
    }

    @Override
    protected void addSlots() {
        addCustomPlayerSlots();
        addSlot(new SlotItemHandler(ghostInventory, 0, FIRST_FREQUENCY_X, FREQUENCY_Y));
        addSlot(new SlotItemHandler(ghostInventory, 1, SECOND_FREQUENCY_X, FREQUENCY_Y));
    }

    @Override
    protected void saveData(final CommercialJetEngineBlockEntity be) {
        be.getFrequencyBehaviour().setFrequencyPair(ghostInventory.getStackInSlot(0), ghostInventory.getStackInSlot(1));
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
