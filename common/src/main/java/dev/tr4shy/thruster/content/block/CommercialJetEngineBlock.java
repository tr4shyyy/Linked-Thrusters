package dev.tr4shy.thruster.content.block;

import dev.tr4shy.thruster.index.ThrusterBlockEntityTypes;
import dev.simulated_team.simulated.service.SimMenuService;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

public class CommercialJetEngineBlock extends AbstractThrusterBlock<CommercialJetEngineBlockEntity> {
    public CommercialJetEngineBlock(final Properties properties) {
        super(properties, CommercialJetEngineBlockEntity.class, ThrusterBlockEntityTypes.COMMERCIAL_JET_ENGINE::get);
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
