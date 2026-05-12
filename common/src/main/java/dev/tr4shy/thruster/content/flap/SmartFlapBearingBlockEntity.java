package dev.tr4shy.thruster.content.flap;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.infrastructure.config.AllConfigs;
import dev.tr4shy.thruster.content.flap.dual_link.DualLinkBehaviour;
import dev.tr4shy.thruster.content.flap.dual_link.FlapBearingFrequencySlot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SmartFlapBearingBlockEntity extends FlapBearingBlockEntity implements MenuProvider {
    protected int firstReceivedSignal;
    protected int secondReceivedSignal;
    protected DualLinkBehaviour linkFirst;
    protected DualLinkBehaviour linkSecond;

    public SmartFlapBearingBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.updatePoweredState();
    }

    @Override
    protected int getPower() {
        if (firstReceivedSignal == 0 && secondReceivedSignal == 0) {
            return super.getPower();
        }
        if (!getBlockState().hasProperty(BlockStateProperties.FACING)) {
            return 0;
        }
        final Direction facing = getBlockState().getValue(BlockStateProperties.FACING);
        if (facing == Direction.EAST || facing == Direction.SOUTH) {
            return secondReceivedSignal - firstReceivedSignal;
        }
        return firstReceivedSignal - secondReceivedSignal;
    }

    @Override
    public void addBehaviours(final List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        createSmartFlap();
        behaviours.add(linkFirst);
        behaviours.add(linkSecond);
    }

    private void createSmartFlap() {
        final var valueBoxes = ValueBoxTransform.Dual.makeSlots(first -> new FlapBearingFrequencySlot(first, true));
        final var valueBoxesSecond = ValueBoxTransform.Dual.makeSlots(first -> new FlapBearingFrequencySlot(first, false));
        linkFirst = new DualLinkBehaviour(this, valueBoxes, this::setFirstSignal, true);
        linkSecond = new DualLinkBehaviour(this, valueBoxesSecond, this::setSecondSignal, false);
    }

    public void setFirstSignal(final int power) {
        firstReceivedSignal = power;
        updatePoweredState();
    }

    public void setSecondSignal(final int power) {
        secondReceivedSignal = power;
        updatePoweredState();
    }

    public DualLinkBehaviour getFrontLink() {
        return linkFirst;
    }

    public DualLinkBehaviour getBackLink() {
        return linkSecond;
    }

    @Override
    public int getMaxSize() {
        return AllConfigs.server().kinetics.maxBlocksMoved.get();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(final int id, final Inventory inventory, final Player player) {
        return LinkedFlapBearingMenu.create(id, inventory, this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(this.getBlockState().getBlock().getDescriptionId());
    }

    private void updatePoweredState() {
        if (level == null) {
            return;
        }
        final BlockState state = getBlockState();
        if (!state.hasProperty(BlockStateProperties.POWERED)) {
            return;
        }

        final boolean powered = firstReceivedSignal > 0 || secondReceivedSignal > 0;
        if (state.getValue(BlockStateProperties.POWERED) != powered) {
            level.setBlock(worldPosition, state.setValue(BlockStateProperties.POWERED, powered), 3);
        }
    }
}
