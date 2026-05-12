package dev.tr4shy.thruster.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.bearing.BearingBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.tr4shy.thruster.client.ThrusterPartialModels;
import dev.tr4shy.thruster.content.flap.FlapBearingBlockEntity;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class FlapBearingRenderer extends KineticBlockEntityRenderer<FlapBearingBlockEntity> {
    public FlapBearingRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(final FlapBearingBlockEntity be, final float partialTicks, final PoseStack ms,
                              final MultiBufferSource buffer, final int light, final int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);

        final Direction facing = be.getBlockState().getValue(BlockStateProperties.FACING);
        final boolean axisAlong = be.getBlockState().getValue(com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE);
        final float interpolatedAngle = be.getInterpolatedAngle(partialTicks);

        final SuperByteBuffer top = CachedBuffers.partial(ThrusterPartialModels.BEARING_TOP_FLAP, be.getBlockState());
        kineticRotationTransform(top, be, facing.getAxis(), AngleHelper.rad(interpolatedAngle), light);
        if (facing.getAxis().isHorizontal()) {
            top.rotateCentered(AngleHelper.rad(AngleHelper.horizontalAngle(facing.getOpposite())), Direction.UP);
        } else if (!axisAlong) {
            top.rotateCentered(AngleHelper.rad(90.0), Direction.UP);
        }
        top.rotateCentered(AngleHelper.rad(-90.0 - AngleHelper.verticalAngle(facing)), Direction.EAST);
        top.renderInto(ms, buffer.getBuffer(RenderType.solid()));

        renderRotatingBuffer(be, getRotatedModel(be, be.getBlockState()), ms, buffer.getBuffer(RenderType.solid()), light);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(final FlapBearingBlockEntity te, final BlockState state) {
        return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, state.getValue(BearingBlock.FACING).getOpposite());
    }
}
