package dev.tr4shy.thruster.content.tilt_adapter;

import com.simibubi.create.content.kinetics.base.AbstractEncasedShaftBlock;
import com.simibubi.create.foundation.block.IBE;
import dev.tr4shy.thruster.index.ThrusterBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class TiltAdapterBlock extends AbstractEncasedShaftBlock implements IBE<TiltAdapterBlockEntity> {
    public static final BooleanProperty POSITIVE = BooleanProperty.create("positive");
    public static final BooleanProperty ALIGNED_X = BooleanProperty.create("aligned_x");

    public TiltAdapterBlock(final Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(AXIS, Direction.Axis.Y)
                .setValue(POSITIVE, true)
                .setValue(ALIGNED_X, false));
    }

    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction baseDirection = context.getNearestLookingDirection();
        final Player player = context.getPlayer();
        final Direction placeDirection = player != null && !player.isShiftKeyDown()
                ? baseDirection.getOpposite()
                : baseDirection;

        final Direction.Axis axis = placeDirection.getAxis();
        final boolean isPositive = placeDirection.getAxisDirection() == Direction.AxisDirection.POSITIVE;
        final boolean alignedX = axis == Direction.Axis.Y && context.getHorizontalDirection().getAxis() == Direction.Axis.X;

        return defaultBlockState()
                .setValue(AXIS, axis)
                .setValue(POSITIVE, isPositive)
                .setValue(ALIGNED_X, alignedX);
    }

    @Override
    public VoxelShape getShape(@Nullable final BlockState state,
                               @Nullable final BlockGetter level,
                               @Nullable final BlockPos pos,
                               @Nullable final CollisionContext context) {
        Direction direction = getDirection(state == null ? defaultBlockState() : state);
        if (direction.getAxis() == Direction.Axis.Y) {
            direction = direction.getOpposite();
        }
        return TiltAdapterShapes.TILT_ADAPTER.get(direction);
    }

    public static Direction getDirection(final BlockState state) {
        final Direction.Axis axis = state.getValue(AXIS);
        final boolean isPositive = state.getValue(POSITIVE);

        return switch (axis) {
            case X -> isPositive ? Direction.EAST : Direction.WEST;
            case Y -> isPositive ? Direction.UP : Direction.DOWN;
            case Z -> isPositive ? Direction.SOUTH : Direction.NORTH;
        };
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POSITIVE, ALIGNED_X);
    }

    @Override
    public Class<TiltAdapterBlockEntity> getBlockEntityClass() {
        return TiltAdapterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TiltAdapterBlockEntity> getBlockEntityType() {
        return ThrusterBlockEntityTypes.TILT_ADAPTER.get();
    }

    @Override
    protected boolean areStatesKineticallyEquivalent(final BlockState oldState, final BlockState newState) {
        return false;
    }
}
