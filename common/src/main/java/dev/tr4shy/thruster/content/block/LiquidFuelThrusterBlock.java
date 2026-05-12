package dev.tr4shy.thruster.content.block;

import dev.simulated_team.simulated.service.SimMenuService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import dev.tr4shy.thruster.index.ThrusterBlockEntityTypes;
import dev.tr4shy.thruster.index.ThrusterBlocks;

public class LiquidFuelThrusterBlock extends AbstractThrusterBlock<LiquidFuelThrusterBlockEntity> {
    public LiquidFuelThrusterBlock(final Properties properties) {
        super(properties, LiquidFuelThrusterBlockEntity.class, ThrusterBlockEntityTypes.LIQUID_FUEL_THRUSTER::get);
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos,
                                              final Player player, final net.minecraft.world.InteractionHand hand,
                                              final BlockHitResult hitResult) {
        if (!player.isShiftKeyDown()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            this.withBlockEntityDo(level, pos, be -> SimMenuService.INSTANCE.openScreen((ServerPlayer) player, be, be::sendToMenu));
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState state = super.getStateForPlacement(context);
        final BlockPos nozzlePos = context.getClickedPos().relative(state.getValue(FACING));
        if (!context.getLevel().getBlockState(nozzlePos).canBeReplaced(context)) {
            return null;
        }
        return state;
    }

    @Override
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide && !oldState.is(state.getBlock())) {
            final BlockPos nozzlePos = pos.relative(state.getValue(FACING));
            final BlockState nozzleState = ThrusterBlocks.THRUSTER_NOZZLE.getDefaultState().setValue(ThrusterNozzleBlock.FACING, state.getValue(FACING));
            if (!level.getBlockState(nozzlePos).is(ThrusterBlocks.THRUSTER_NOZZLE.get())) {
                level.setBlock(nozzlePos, nozzleState, Block.UPDATE_ALL);
            }
        }
    }

    @Override
    public void onRemove(final BlockState state, final Level level, final BlockPos pos, final BlockState newState, final boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            final BlockPos nozzlePos = pos.relative(state.getValue(FACING));
            if (level.getBlockState(nozzlePos).is(ThrusterBlocks.THRUSTER_NOZZLE.get())) {
                level.setBlock(nozzlePos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
