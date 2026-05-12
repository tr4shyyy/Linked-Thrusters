package dev.tr4shy.thruster.content.flap.dual_link;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public class FlapBearingFrequencySlot extends ValueBoxTransform.Dual {
    private final boolean front;

    public FlapBearingFrequencySlot(final boolean first, final boolean front) {
        super(first);
        this.front = front;
    }

    @Override
    public Vec3 getLocalOffset(final LevelAccessor level, final BlockPos blockPos, final BlockState state) {
        final Direction facing = state.getValue(BlockStateProperties.FACING);
        final boolean axisAlong = state.getValue(DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE);
        final Vec3 center = new Vec3(0.5, 0.5, 0.5);

        Vec3 location = front ? VecHelper.voxelSpace(16.01, 5.0, 6.0) : VecHelper.voxelSpace(-0.01, 5.0, 6.0);
        if (isFirst()) {
            location = location.add(0.0, 6.0 / 16.0, 0.0);
        }

        if (facing.getAxis() != Direction.Axis.Y) {
            location = VecHelper.rotate(location.subtract(center), AngleHelper.horizontalAngle(facing), Direction.Axis.Y).add(center);
        } else if (facing == Direction.UP) {
            location = VecHelper.rotate(location.subtract(center), -90.0, Direction.Axis.X).add(center);
        } else if (facing == Direction.DOWN) {
            location = VecHelper.rotate(location.subtract(center), 90.0, Direction.Axis.X).add(center);
        }

        if (facing.getAxis() == Direction.Axis.Y && axisAlong) {
            location = VecHelper.rotate(location.subtract(center), -90.0, Direction.Axis.Y).add(center);
        }

        return location;
    }

    @Override
    public void rotate(final LevelAccessor level, final BlockPos blockPos, final BlockState state, final PoseStack ms) {
        final Direction facing = state.getValue(BlockStateProperties.FACING);
        final boolean axisAlong = state.getValue(DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE);

        double yRot;
        switch (facing) {
            case NORTH -> yRot = 90.0;
            case UP, DOWN, SOUTH -> yRot = -90.0;
            case EAST -> yRot = 0.0;
            default -> yRot = 180.0;
        }
        if (facing.getAxis() == Direction.Axis.Y && axisAlong) {
            yRot -= 90.0;
        }
        if (!front) {
            yRot += 180.0;
        }

        TransformStack.of(ms)
                .rotateXDegrees(0.0f)
                .rotateYDegrees((float) yRot);
    }

    @Override
    public float getScale() {
        return 0.4975f;
    }
}
