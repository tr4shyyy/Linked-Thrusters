package dev.tr4shy.thruster.content.block;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class CommercialJetEngineBlockEntity extends LiquidFuelThrusterBlockEntity implements MenuProvider {
    private static final double STRENGTH_MULTIPLIER = 4.0d;
    private static final double EXHAUST_VERTICAL_OFFSET = -0.4d;

    private ThrusterFrequencyBehaviour frequencyBehaviour;
    private int receivedSignal;

    public CommercialJetEngineBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(final List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        this.frequencyBehaviour = new ThrusterFrequencyBehaviour(this, this::setReceivedSignal);
        behaviours.add(this.frequencyBehaviour);
    }

    @Override
    protected double getBaseThrust() {
        return super.getBaseThrust() * STRENGTH_MULTIPLIER;
    }

    @Override
    protected double getBaseAirflow() {
        return super.getBaseAirflow() * STRENGTH_MULTIPLIER;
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

    @Override
    protected Direction getExhaustDirection() {
        return this.getBlockDirection().getOpposite();
    }

    @Override
    protected Direction getForceDirection() {
        return this.getExhaustDirection();
    }

    @Override
    protected Vec3 getExhaustAnchorOffset(final Direction exhaustDirection) {
        return new Vec3(0.0d, EXHAUST_VERTICAL_OFFSET, 0.0d);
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
        return CommercialJetEngineMenu.create(id, inventory, this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(this.getBlockState().getBlock().getDescriptionId());
    }

    @Override
    protected void write(final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
        super.write(tag, registries, clientPacket);
    }

    @Override
    protected void read(final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
        super.read(tag, registries, clientPacket);
    }
}
