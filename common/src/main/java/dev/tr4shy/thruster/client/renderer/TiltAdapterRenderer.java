package dev.tr4shy.thruster.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.tr4shy.thruster.client.ThrusterPartialModels;
import dev.tr4shy.thruster.content.tilt_adapter.TiltAdapterBlock;
import dev.tr4shy.thruster.content.tilt_adapter.TiltAdapterBlockEntity;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class TiltAdapterRenderer extends KineticBlockEntityRenderer<TiltAdapterBlockEntity> {
    private static final Vector3f AOM_INPUT = new Vector3f();
    private static final Vector3f AOM_OUTPUT = new Vector3f();
    private static final Quaternionf ROT_Y_270 = Axis.YP.rotationDegrees(270.0f);
    private static final Quaternionf ROT_Y_180 = Axis.YP.rotationDegrees(180.0f);
    private static final Quaternionf ROT_Z_180 = Axis.ZP.rotationDegrees(180.0f);

    public TiltAdapterRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(final TiltAdapterBlockEntity blockEntity, final float partialTicks, final PoseStack ms,
                              final MultiBufferSource buffer, final int light, final int overlay) {
        final Level level = blockEntity.getLevel();
        if (level == null) {
            return;
        }

        final Block block = blockEntity.getBlockState().getBlock();
        final Direction.Axis axis = ((IRotate) block).getRotationAxis(blockEntity.getBlockState());
        final BlockPos pos = blockEntity.getBlockPos();
        final BlockState blockState = blockEntity.getBlockState();
        final Direction direction = TiltAdapterBlock.getDirection(blockState);
        final Direction invDirection = direction.getOpposite();
        final boolean alignedX = blockState.getValue(TiltAdapterBlock.ALIGNED_X);
        final boolean positive = blockState.getValue(TiltAdapterBlock.POSITIVE);
        final float time = AnimationTickHolder.getRenderTime(level);

        final SuperByteBuffer inputShaft = CachedBuffers.partialFacing(ThrusterPartialModels.TILT_ADAPTER_INPUT_SHAFT, blockState, invDirection);
        final SuperByteBuffer outputShaft = CachedBuffers.partialFacing(ThrusterPartialModels.TILT_ADAPTER_OUTPUT_SHAFT, blockState, invDirection);

        final float angle = (time * blockEntity.getSpeed() * 3f / 10) % 360;
        final float offset = getRotationOffsetForPosition(blockEntity, pos, axis);
        final float outputModifier = blockEntity.getRotationSpeedModifier(direction);

        AOM_INPUT.set(angle, offset, 1);
        AOM_OUTPUT.set(angle, offset, outputModifier);

        renderShaft(AOM_INPUT, inputShaft, blockEntity, axis, light, ms, buffer);
        renderShaft(AOM_OUTPUT, outputShaft, blockEntity, axis, light, ms, buffer);
        renderOverlays(blockEntity, blockState, invDirection, AOM_INPUT, light, ms, buffer, direction, alignedX, positive);
    }

    private void renderShaft(final Vector3f aom, final SuperByteBuffer shaft, final TiltAdapterBlockEntity blockEntity,
                             final Direction.Axis axis, final int light, final PoseStack ms, final MultiBufferSource buffer) {
        final float angle = getAngle(aom);
        kineticRotationTransform(shaft, blockEntity, axis, angle, light);
        shaft.renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }

    private void renderOverlays(final TiltAdapterBlockEntity blockEntity, final BlockState blockState, final Direction invDirection,
                                final Vector3f aom, final int light, final PoseStack ms, final MultiBufferSource buffer,
                                final Direction direction, final boolean alignedX, final boolean positive) {
        final float redstoneLeft = blockEntity.getLeft() / 15.0f;
        final float redstoneRight = blockEntity.getRight() / 15.0f;
        final float angle = getAngle(aom);

        final SuperByteBuffer gantry = CachedBuffers.partialFacing(ThrusterPartialModels.TILT_ADAPTER_GANTRY, blockState, invDirection);
        final SuperByteBuffer sideOverlay = CachedBuffers.partialFacing(ThrusterPartialModels.TILT_ADAPTER_SIDE_INDICATOR, blockState, invDirection);

        renderOverlaySide(redstoneLeft, angle, gantry, sideOverlay, light, ms, buffer, direction, true, alignedX, positive);
        renderOverlaySide(redstoneRight, angle, gantry, sideOverlay, light, ms, buffer, direction, false, alignedX, positive);
    }

    private void renderOverlaySide(final float redstoneSignal, final float angle, final SuperByteBuffer gantry,
                                   final SuperByteBuffer sideOverlay, final int light, final PoseStack ms,
                                   final MultiBufferSource buffer, final Direction direction, final boolean isRight,
                                   final boolean alignedX, final boolean positive) {
        final int color = Color.mixColors(0x470102, 0xCD0000, redstoneSignal);
        final boolean isHorizontal = direction.getAxis().isHorizontal();
        final Axis rotationAxis = isHorizontal ? Axis.YP : Axis.ZP;
        final boolean flipRightCondition = !isHorizontal && (!positive ^ alignedX);
        final boolean shouldFlip = isRight ^ flipRightCondition;
        float offset = shouldFlip ? 1 / 16.0f : -1 / 16.0f;

        ms.pushPose();
        applyLocalTransforms(ms, alignedX, shouldFlip, rotationAxis);
        translateInDirection(ms, direction, offset);
        sideOverlay.color(color).light(light).renderInto(ms, buffer.getBuffer(RenderType.cutout()));

        final Direction offsetDirection = isHorizontal ? direction.getClockWise() : Direction.EAST;
        final Direction rotationDirection = isHorizontal ? (positive ? Direction.DOWN : Direction.UP) : Direction.NORTH;
        offset = -(0.5f + 4) / 16.0f;
        translateInDirection(ms, offsetDirection, offset);
        gantry.rotateCentered(angle, rotationDirection).color(color).light(light).renderInto(ms, buffer.getBuffer(RenderType.solid()));
        ms.popPose();
    }

    private void applyLocalTransforms(final PoseStack ms, final boolean alignedX, final boolean shouldFlip, final Axis rotationAxis) {
        ms.translate(0.5, 0.5, 0.5);
        if (alignedX) {
            ms.mulPose(ROT_Y_270);
        }
        if (shouldFlip) {
            ms.mulPose(rotationAxis == Axis.YP ? ROT_Y_180 : ROT_Z_180);
        }
        ms.translate(-0.5, -0.5, -0.5);
    }

    private void translateInDirection(final PoseStack ms, final Direction direction, final float offset) {
        ms.translate(direction.getStepX() * offset, direction.getStepY() * offset, direction.getStepZ() * offset);
    }

    private float getAngle(final Vector3f aom) {
        float angle = aom.x;
        angle *= aom.z;
        angle += aom.y;
        angle = angle / 180f * (float) Math.PI;
        return angle;
    }
}
