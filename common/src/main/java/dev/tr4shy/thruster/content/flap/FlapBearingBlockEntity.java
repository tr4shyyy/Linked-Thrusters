package dev.tr4shy.thruster.content.flap;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;
import com.simibubi.create.content.contraptions.IDisplayAssemblyExceptions;
import com.simibubi.create.content.contraptions.bearing.BearingBlock;
import com.simibubi.create.content.contraptions.bearing.IBearingBlockEntity;
import com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.utility.ServerSpeedProvider;
import net.createmod.catnip.animation.LerpedFloat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class FlapBearingBlockEntity extends KineticBlockEntity implements IBearingBlockEntity, IDisplayAssemblyExceptions {
    protected boolean running;
    protected boolean assembleNextTick;
    protected ControlledContraptionEntity movedContraption;
    protected AssemblyException lastException;
    protected final LerpedFloat bearingAngle = LerpedFloat.linear();
    protected final LerpedFloat.Chaser chaser = LerpedFloat.Chaser.LINEAR;
    protected int lastPower;
    protected int currentPower;
    protected boolean locked;

    public FlapBearingBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
    }

    public static FlapBearingBlockEntity standard(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        return new FlapBearingBlockEntity(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();

        bearingAngle.tickChaser();
        if (running) {
            applyRotations();
        }

        if (level == null || level.isClientSide) {
            return;
        }

        if (movedContraption != null) {
            movedContraption.tick();
        }
        if (assembleNextTick) {
            assembleNextTick = false;
            assemble();
        }

        if (locked) {
            return;
        }

        lastPower = currentPower;
        currentPower = getPower();
        bearingAngle.chase(currentPower * 22.5 / 15.0, angularSpeed(), chaser);

        if (lastPower != currentPower) {
            sendData();
        }
    }

    protected float angularSpeed() {
        float speed = Math.abs(getSpeed() * 3 / 10f);
        if (level != null && level.isClientSide) {
            speed *= ServerSpeedProvider.get();
        }
        return speed;
    }

    @Override
    protected void read(final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
        bearingAngle.setValue(tag.getFloat("BearingAngle"));
        bearingAngle.chase(tag.getFloat("TargetAngle"), (float) tag.getDouble("AngularSpeed"), chaser);
        running = tag.getBoolean("IsRunning");
        locked = tag.getBoolean("IsLocked");
        lastException = AssemblyException.read(tag, registries);
        super.read(tag, registries, clientPacket);
    }

    @Override
    protected void write(final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
        tag.putFloat("BearingAngle", bearingAngle.getValue());
        tag.putFloat("TargetAngle", bearingAngle.getChaseTarget());
        tag.putBoolean("IsRunning", running);
        tag.putDouble("AngularSpeed", angularSpeed());
        tag.putBoolean("IsLocked", locked);
        AssemblyException.write(tag, registries, lastException);
        super.write(tag, registries, clientPacket);
    }

    protected Direction getPowerDirection() {
        final BlockState state = getBlockState();
        if (!state.hasProperty(DirectionalAxisKineticBlock.FACING)
                || !state.hasProperty(DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE)) {
            return Direction.UP;
        }

        final Direction facing = state.getValue(DirectionalAxisKineticBlock.FACING);
        final boolean axisAlong = state.getValue(DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE);

        if (facing.getAxis() == Direction.Axis.Y) {
            return axisAlong ? Direction.WEST : Direction.NORTH;
        }
        return facing.getAxisDirection() == Direction.AxisDirection.POSITIVE ? facing.getClockWise() : facing.getCounterClockWise();
    }

    protected int getPower() {
        final Direction powerDirection = getPowerDirection();
        int power = 0;
        power += level.getSignal(worldPosition.relative(powerDirection), powerDirection);
        power -= level.getSignal(worldPosition.relative(powerDirection.getOpposite()), powerDirection.getOpposite());
        return power;
    }

    public void assemble() {
        if (!(level.getBlockState(worldPosition).getBlock() instanceof FlapBearingBlock)) {
            return;
        }
        final Direction direction = getBlockState().getValue(BlockStateProperties.FACING);
        final FlapContraption contraption;
        try {
            contraption = FlapContraption.assembleFlap(level, worldPosition, direction);
            lastException = null;
        } catch (final AssemblyException e) {
            lastException = e;
            sendData();
            return;
        }
        if (contraption == null || contraption.getBlocks().isEmpty()) {
            return;
        }
        if (getMaxSize() != -1 && contraption.getBlocks().size() > getMaxSize()) {
            lastException = new AssemblyException("structureTooLarge", getMaxSize());
            sendData();
            return;
        }
        final BlockPos anchor = worldPosition.relative(direction);
        contraption.removeBlocksFromWorld(level, BlockPos.ZERO);
        movedContraption = ControlledContraptionEntity.create(level, this, contraption);
        movedContraption.setPos(anchor.getX(), anchor.getY(), anchor.getZ());
        movedContraption.setRotationAxis(direction.getAxis());
        level.addFreshEntity(movedContraption);

        running = true;
        bearingAngle.setValue(0);
        sendData();
    }

    public void disassemble() {
        if (!running && movedContraption == null) {
            return;
        }
        bearingAngle.setValue(0);
        applyRotations();
        if (movedContraption != null) {
            movedContraption.disassemble();
        }
        movedContraption = null;
        running = false;
        sendData();
    }

    protected void applyRotations() {
        if (movedContraption == null) {
            return;
        }
        Direction.Axis axis = Direction.Axis.X;
        if (getBlockState().hasProperty(BlockStateProperties.FACING)) {
            axis = getBlockState().getValue(BlockStateProperties.FACING).getAxis();
        }
        movedContraption.setAngle(bearingAngle.getValue());
        movedContraption.setRotationAxis(axis);
    }

    @Override
    public void remove() {
        if (level != null && !level.isClientSide) {
            disassemble();
        }
        super.remove();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (movedContraption != null && level != null && !level.isClientSide) {
            sendData();
        }
    }

    @Override
    public void attach(final ControlledContraptionEntity contraption) {
        if (!(contraption.getContraption() instanceof FlapContraption)) {
            return;
        }
        if (!getBlockState().hasProperty(BearingBlock.FACING)) {
            return;
        }
        movedContraption = contraption;
        setChanged();
        final BlockPos anchor = worldPosition.relative(getBlockState().getValue(BearingBlock.FACING));
        movedContraption.setPos(anchor.getX(), anchor.getY(), anchor.getZ());
        if (level != null && !level.isClientSide) {
            running = true;
            sendData();
        }
    }

    @Override
    public float getInterpolatedAngle(final float partialTicks) {
        return bearingAngle.getValue(partialTicks);
    }

    @Override
    public void onSpeedChanged(final float prevSpeed) {
        super.onSpeedChanged(prevSpeed);
        assembleNextTick = true;
    }

    @Override
    public void setAngle(final float forcedAngle) {
        bearingAngle.setValue(forcedAngle);
        bearingAngle.updateChaseTarget(forcedAngle);
    }

    @Override
    public void onStall() {
        if (level != null && level.isClientSide) {
            sendData();
        }
    }

    @Override
    public boolean isValid() {
        return !isRemoved();
    }

    @Override
    public BlockPos getBlockPosition() {
        return worldPosition;
    }

    @Override
    public boolean isWoodenTop() {
        return false;
    }

    @Override
    public boolean isAttachedTo(final AbstractContraptionEntity contraption) {
        return movedContraption == contraption;
    }

    @Override
    public AssemblyException getLastAssemblyException() {
        return lastException;
    }

    public boolean isRunning() {
        return running;
    }

    public void setAssembleNextTick(final boolean assembleNextTick) {
        this.assembleNextTick = assembleNextTick;
    }

    public int getMaxSize() {
        return 16;
    }
}
