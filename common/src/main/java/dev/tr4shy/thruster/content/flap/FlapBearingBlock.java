package dev.tr4shy.thruster.content.flap;

import com.simibubi.create.api.contraption.transformable.TransformableBlock;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.contraptions.bearing.BearingBlock;
import com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import dev.tr4shy.thruster.index.ThrusterBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import java.util.function.Consumer;

public class FlapBearingBlock extends BearingBlock implements IBE<FlapBearingBlockEntity>, TransformableBlock {
    public FlapBearingBlock(final Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE);
        super.createBlockStateDefinition(builder);
    }

    protected Direction getFacingForPlacement(final BlockPlaceContext context) {
        Direction facing = context.getNearestLookingDirection().getOpposite();
        if (context.getPlayer() != null && context.getPlayer().isShiftKeyDown()) {
            facing = facing.getOpposite();
        }
        return facing;
    }

    protected boolean getAxisAlignmentForPlacement(final BlockPlaceContext context) {
        return context.getHorizontalDirection().getAxis() == Direction.Axis.X;
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos,
                                              final Player player, final InteractionHand hand, final net.minecraft.world.phys.BlockHitResult hitResult) {
        if (!player.mayBuild()) {
            return ItemInteractionResult.FAIL;
        }
        if (player.isShiftKeyDown()) {
            return ItemInteractionResult.FAIL;
        }
        if (stack.isEmpty()) {
            if (!level.isClientSide) {
                withBlockEntityDo(level, pos, (Consumer<FlapBearingBlockEntity>) be -> {
                    if (be.isRunning()) {
                        be.disassemble();
                        return;
                    }
                    be.setAssembleNextTick(true);
                });
            }
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction facing = getFacingForPlacement(context);
        final Direction.Axis faceAxis = facing.getAxis();

        final boolean alongFirst;
        if (faceAxis.isHorizontal()) {
            alongFirst = faceAxis == Direction.Axis.Z;
        } else {
            alongFirst = getAxisAlignmentForPlacement(context);
        }

        return defaultBlockState()
                .setValue(FACING, facing)
                .setValue(DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE, alongFirst);
    }

    @Override
    public InteractionResult onWrenched(final BlockState state, final UseOnContext context) {
        final InteractionResult resultType = super.onWrenched(state, context);
        if (!context.getLevel().isClientSide && resultType.consumesAction()) {
            withBlockEntityDo(context.getLevel(), context.getClickedPos(), FlapBearingBlockEntity::disassemble);
        }
        return resultType;
    }

    @Override
    public BlockState transform(final BlockState state, final StructureTransform transform) {
        BlockState transformed = state;
        if (transform.mirror != null) {
            transformed = mirror(transformed, transform.mirror);
        }

        if (transform.rotationAxis == Direction.Axis.Y) {
            return rotate(transformed, transform.rotation);
        }

        final Direction newFacing = transform.rotateFacing(transformed.getValue(FACING));
        if (transform.rotationAxis == newFacing.getAxis() && transform.rotation.ordinal() % 2 == 1) {
            transformed = transformed.cycle(DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE);
        }
        return transformed.setValue(FACING, newFacing);
    }

    @Override
    public Class<FlapBearingBlockEntity> getBlockEntityClass() {
        return FlapBearingBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FlapBearingBlockEntity> getBlockEntityType() {
        return ThrusterBlockEntityTypes.FLAP_BEARING.get();
    }
}
