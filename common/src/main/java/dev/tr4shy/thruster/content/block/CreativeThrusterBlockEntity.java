package dev.tr4shy.thruster.content.block;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CreativeThrusterBlockEntity extends AbstractThrusterBlockEntity implements MenuProvider {
    private static final double BASE_THRUST = 5000.0;
    private static final double BASE_AIRFLOW = 0.03;

    private ThrusterFrequencyBehaviour frequencyBehaviour;
    private int receivedSignal;

    public CreativeThrusterBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(final List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        this.frequencyBehaviour = new ThrusterFrequencyBehaviour(this, this::setReceivedSignal);
        behaviours.add(this.frequencyBehaviour);
    }

    @Override
    protected boolean canThrust() {
        return true;
    }

    @Override
    protected double getBaseThrust() {
        return BASE_THRUST;
    }

    @Override
    protected double getBaseAirflow() {
        return BASE_AIRFLOW;
    }

    @Override
    protected boolean appendTooltip(final List<net.minecraft.network.chat.Component> tooltip, final boolean isPlayerSneaking) {
        tooltip.add(Component.literal("Infinite fuel").withStyle(ChatFormatting.LIGHT_PURPLE));
        return true;
    }

    @Override
    public void updateSignal() {
        if (this.level == null) {
            return;
        }

        final int clampedSignal = Math.clamp(Math.max(this.level.getBestNeighborSignal(this.worldPosition), this.receivedSignal), 0, 15);
        final boolean powered = clampedSignal > 0;
        final BlockState currentState = this.getBlockState();

        if (currentState.getValue(AbstractThrusterBlock.POWERED) != powered) {
            this.level.setBlock(this.worldPosition, currentState.setValue(AbstractThrusterBlock.POWERED, powered), 3);
        }

        this.signalStrength = clampedSignal;
        this.setChanged();
        this.sendData();
    }

    public void setReceivedSignal(final int signalStrength) {
        this.receivedSignal = signalStrength;
        this.updateSignal();
    }

    public ThrusterFrequencyBehaviour getFrequencyBehaviour() {
        return this.frequencyBehaviour;
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(final int id, final Inventory inventory, final Player player) {
        return CreativeThrusterMenu.create(id, inventory, this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(this.getBlockState().getBlock().getDescriptionId());
    }
}
