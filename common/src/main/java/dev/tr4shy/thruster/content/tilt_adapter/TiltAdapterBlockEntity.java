package dev.tr4shy.thruster.content.tilt_adapter;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.transmission.SplitShaftBlockEntity;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlockEntity.SequenceContext;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencerInstructions;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import dev.tr4shy.thruster.index.ThrusterBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class TiltAdapterBlockEntity extends SplitShaftBlockEntity {
    public static final float SIGNAL_RANGE = 15.0f;
    private static final float ANGLE_RANGE = 30.0f;

    protected int redstoneLeft;
    protected int redstoneRight;
    protected float targetAngle;
    protected float networkTargetAngle;
    protected float currentAngle;
    protected int activeMoveDirection;
    protected float activeSequenceLimit;

    public FlickerAwareTicker flickerTicker;

    public TiltAdapterBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
    }

    public static TiltAdapterBlockEntity standard(final BlockPos pos, final BlockState state) {
        return new TiltAdapterBlockEntity(ThrusterBlockEntityTypes.TILT_ADAPTER.get(), pos, state);
    }

    @Override
    public void addBehaviours(final List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        this.flickerTicker = new FlickerAwareTicker(this, 60);
        behaviours.add(this.flickerTicker);
    }

    @Override
    public void tick() {
        super.tick();
        final Level level = getLevel();
        if (level == null || level.isClientSide) {
            return;
        }

        final float speed = Math.abs(getTheoreticalSpeed());
        if (activeMoveDirection != 0 && speed > 0 && activeSequenceLimit > 0) {
            final float step = KineticBlockEntity.convertToAngular(speed);
            final float actualStep = Math.min(step, activeSequenceLimit);
            currentAngle += actualStep * activeMoveDirection;
            activeSequenceLimit -= actualStep;

            if (activeSequenceLimit <= 0) {
                activeSequenceLimit = 0;
                currentAngle = networkTargetAngle;
                flickerTicker.scheduleUpdate(this::syncNetworkState);
            }
        }

        checkRedstoneAndSpeed();
    }

    public int getLeft() {
        return redstoneLeft;
    }

    public int getRight() {
        return redstoneRight;
    }

    private void checkRedstoneAndSpeed() {
        final Level level = getLevel();
        if (level == null) {
            return;
        }

        final BlockState state = getBlockState();
        final Direction.Axis axis = state.getValue(RotatedPillarKineticBlock.AXIS);
        final boolean positiveDir = state.getValue(TiltAdapterBlock.POSITIVE);
        final boolean alignedX = state.getValue(TiltAdapterBlock.ALIGNED_X);

        Direction posSignalSide = axis == Direction.Axis.X
                ? Direction.SOUTH
                : (axis == Direction.Axis.Z ? Direction.WEST : (alignedX ? Direction.NORTH : Direction.EAST));
        Direction negSignalSide = axis == Direction.Axis.X
                ? Direction.NORTH
                : (axis == Direction.Axis.Z ? Direction.EAST : (alignedX ? Direction.SOUTH : Direction.WEST));

        if (!positiveDir) {
            final Direction temp = posSignalSide;
            posSignalSide = negSignalSide;
            negSignalSide = temp;
        }

        final int newLeft = level.getSignal(worldPosition.relative(posSignalSide), posSignalSide);
        final int newRight = level.getSignal(worldPosition.relative(negSignalSide), negSignalSide);

        if (newLeft != redstoneLeft || newRight != redstoneRight) {
            redstoneLeft = newLeft;
            redstoneRight = newRight;
            sendData();
        }

        if (getTheoreticalSpeed() == 0) {
            if (activeMoveDirection != 0) {
                flickerTicker.scheduleUpdate(this::syncNetworkState);
            }
            return;
        }

        final int diff = redstoneLeft - redstoneRight;
        final float newTarget = (diff / SIGNAL_RANGE) * ANGLE_RANGE;

        if (Math.abs(newTarget - targetAngle) > 0.001f) {
            targetAngle = newTarget;
            flickerTicker.scheduleUpdate(this::syncNetworkState);
        }
    }

    private void syncNetworkState() {
        final float speed = Math.abs(getTheoreticalSpeed());
        final float delta = targetAngle - currentAngle;

        if (Math.abs(delta) > 0.001f && speed > 0) {
            activeMoveDirection = (int) Math.signum(delta);
            activeSequenceLimit = Math.abs(delta);
            networkTargetAngle = targetAngle;

            final float kineticSpeed = speed * activeMoveDirection;
            sequenceContext = new SequenceContext(SequencerInstructions.TURN_ANGLE, activeSequenceLimit / Math.abs(kineticSpeed));
            ((ISnappingSequenceContext) (Object) sequenceContext).setSnapToZero(Math.abs(targetAngle) < 0.001f);
        } else {
            activeMoveDirection = 0;
            activeSequenceLimit = 0;
            sequenceContext = null;
            currentAngle = targetAngle;
        }

        detachKinetics();
        attachKinetics();
        sendData();
    }

    @Override
    public float propagateRotationTo(final KineticBlockEntity target,
                                     final BlockState stateFrom,
                                     final BlockState stateTo,
                                     final BlockPos diff,
                                     final boolean connectedViaAxes,
                                     final boolean connectedViaCogs) {
        final Direction directionToTarget = Direction.getNearest(diff.getX(), diff.getY(), diff.getZ());
        if (directionToTarget == getBackFace(stateFrom)) {
            return 0;
        }
        return super.propagateRotationTo(target, stateFrom, stateTo, diff, connectedViaAxes, connectedViaCogs);
    }

    @Override
    public float getRotationSpeedModifier(final Direction face) {
        if (face == TiltAdapterBlock.getDirection(getBlockState())) {
            return activeMoveDirection;
        }
        if (hasSource() && getSourceFacing() != getBackFace(getBlockState())) {
            return 0;
        }
        return 1;
    }

    private Direction getBackFace(final BlockState state) {
        final Direction.Axis axis = state.getValue(RotatedPillarKineticBlock.AXIS);
        final boolean positive = state.getValue(TiltAdapterBlock.POSITIVE);
        return Direction.get(positive ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE, axis);
    }

    @Override
    public void initialize() {
        super.initialize();
        final Level level = getLevel();
        if (level != null && !level.isClientSide) {
            flickerTicker.scheduleUpdate(this::syncNetworkState);
        }
    }

    @Override
    protected void write(final CompoundTag compound, final HolderLookup.Provider registries, final boolean clientPacket) {
        compound.putFloat("TargetAngle", targetAngle);
        compound.putFloat("NetworkTargetAngle", networkTargetAngle);
        compound.putFloat("CurrentAngle", currentAngle);
        compound.putInt("ActiveMoveDirection", activeMoveDirection);
        compound.putFloat("ActiveSequenceLimit", activeSequenceLimit);
        compound.putInt("RedstoneLeft", redstoneLeft);
        compound.putInt("RedstoneRight", redstoneRight);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(final CompoundTag compound, final HolderLookup.Provider registries, final boolean clientPacket) {
        targetAngle = compound.getFloat("TargetAngle");
        networkTargetAngle = compound.getFloat("NetworkTargetAngle");
        currentAngle = compound.getFloat("CurrentAngle");
        activeMoveDirection = compound.getInt("ActiveMoveDirection");
        activeSequenceLimit = compound.getFloat("ActiveSequenceLimit");
        redstoneLeft = compound.getInt("RedstoneLeft");
        redstoneRight = compound.getInt("RedstoneRight");
        super.read(compound, registries, clientPacket);
    }

    @Override
    protected void copySequenceContextFrom(final KineticBlockEntity sourceBE) {
    }

    @Override
    protected boolean syncSequenceContext() {
        return true;
    }
}
