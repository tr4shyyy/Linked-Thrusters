package dev.tr4shy.thruster.content.flap;

import dev.simulated_team.simulated.service.SimMenuService;
import dev.tr4shy.thruster.index.ThrusterBlockEntityTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

public class SmartFlapBearingBlock extends FlapBearingBlock {
    public SmartFlapBearingBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(BlockStateProperties.POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.POWERED);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState getStateForPlacement(final net.minecraft.world.item.context.BlockPlaceContext context) {
        return super.getStateForPlacement(context)
                .setValue(BlockStateProperties.POWERED, false);
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level,
                                              final net.minecraft.core.BlockPos pos, final Player player,
                                              final net.minecraft.world.InteractionHand hand, final BlockHitResult hitResult) {
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                this.withBlockEntityDo(level, pos, be -> {
                    if (be instanceof final SmartFlapBearingBlockEntity smart) {
                        SimMenuService.INSTANCE.openScreen((ServerPlayer) player, smart, smart::sendToMenu);
                    }
                });
            }
            return ItemInteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public BlockEntityType<? extends FlapBearingBlockEntity> getBlockEntityType() {
        return ThrusterBlockEntityTypes.SMART_FLAP_BEARING.get();
    }
}
