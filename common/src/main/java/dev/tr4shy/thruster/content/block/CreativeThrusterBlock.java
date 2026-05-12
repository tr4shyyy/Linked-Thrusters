package dev.tr4shy.thruster.content.block;

import dev.simulated_team.simulated.service.SimMenuService;
import dev.tr4shy.thruster.index.ThrusterBlockEntityTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

public class CreativeThrusterBlock extends AbstractThrusterBlock<CreativeThrusterBlockEntity> {
    public CreativeThrusterBlock(final Properties properties) {
        super(properties, CreativeThrusterBlockEntity.class, ThrusterBlockEntityTypes.CREATIVE_THRUSTER::get);
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack stack, final net.minecraft.world.level.block.state.BlockState state,
                                              final net.minecraft.world.level.Level level, final net.minecraft.core.BlockPos pos,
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
}
