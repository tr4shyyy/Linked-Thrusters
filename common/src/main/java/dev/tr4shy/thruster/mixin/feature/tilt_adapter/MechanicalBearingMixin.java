package dev.tr4shy.thruster.mixin.feature.tilt_adapter;

import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import dev.tr4shy.thruster.content.tilt_adapter.ISnappingSequenceContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MechanicalBearingBlockEntity.class, remap = false)
public abstract class MechanicalBearingMixin extends KineticBlockEntity {
    @Shadow(remap = false)
    protected ScrollOptionBehaviour<MechanicalBearingBlockEntity.RotationMode> movementMode;
    @Shadow(remap = false)
    protected float angle;
    @Shadow(remap = false)
    protected double sequencedAngleLimit;

    @Unique
    private boolean tr4shy_thruster$shouldSnapOnStop;
    @Unique
    private double tr4shy_thruster$capturedOldLimit = -1.0;

    protected MechanicalBearingMixin(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "onSpeedChanged", at = @At("HEAD"), remap = false)
    private void tr4shy_thruster$captureOldLimit(final float prevSpeed, final CallbackInfo ci) {
        if (((Object) sequenceContext) instanceof ISnappingSequenceContext) {
            tr4shy_thruster$capturedOldLimit = this.sequencedAngleLimit;
        } else {
            tr4shy_thruster$capturedOldLimit = -1.0;
        }
    }

    @Inject(method = "onSpeedChanged", at = @At("TAIL"), remap = false)
    private void tr4shy_thruster$fixLimitReset(final float prevSpeed, final CallbackInfo ci) {
        if (tr4shy_thruster$capturedOldLimit >= 0 && ((Object) sequenceContext) instanceof ISnappingSequenceContext) {
            this.sequencedAngleLimit = tr4shy_thruster$capturedOldLimit;
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private void tr4shy_thruster$captureSnapFlag(final CallbackInfo ci) {
        final Level level = getLevel();
        if (level == null || level.isClientSide || sequenceContext == null) {
            return;
        }
        if (((Object) sequenceContext) instanceof final ISnappingSequenceContext snapContext) {
            tr4shy_thruster$shouldSnapOnStop = snapContext.shouldSnapToZero();
        } else {
            tr4shy_thruster$shouldSnapOnStop = false;
        }
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "FIELD",
                    target = "Lcom/simibubi/create/content/contraptions/bearing/MechanicalBearingBlockEntity;assembleNextTick:Z",
                    opcode = 181,
                    shift = At.Shift.AFTER,
                    remap = false
            ),
            remap = false
    )
    private void tr4shy_thruster$onTickSnapCheck(final CallbackInfo ci) {
        final Level level = getLevel();
        if (level == null || level.isClientSide) {
            return;
        }
        if (movementMode.get() != MechanicalBearingBlockEntity.RotationMode.ROTATE_NEVER_PLACE) {
            return;
        }
        if (getSpeed() != 0 || !tr4shy_thruster$shouldSnapOnStop) {
            return;
        }
        if (this.sequencedAngleLimit <= 0.001f) {
            tr4shy_thruster$shouldSnapOnStop = false;
            this.angle = 0;
            setChanged();
            sendData();
        }
    }
}
