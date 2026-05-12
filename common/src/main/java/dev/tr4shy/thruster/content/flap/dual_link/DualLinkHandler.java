package dev.tr4shy.thruster.content.flap.dual_link;

import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.RaycastHelper;
import dev.tr4shy.thruster.content.flap.SmartFlapBearingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

public final class DualLinkHandler {
    private DualLinkHandler() {
    }

    public static Direction getFrontFacing(final net.minecraft.world.level.block.state.BlockState state) {
        final Direction direction = state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING);
        final boolean axisAlong = state.getValue(com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE);

        Direction originalDirection = switch (direction) {
            case EAST -> Direction.NORTH;
            case WEST -> Direction.SOUTH;
            case NORTH -> Direction.WEST;
            default -> Direction.EAST;
        };

        if (direction.getAxis().isVertical() && axisAlong) {
            originalDirection = originalDirection.getClockWise();
        }

        return originalDirection;
    }

    public static ItemInteractionResult handleItemUse(final Player player, final InteractionHand hand,
                                                      final BlockPos pos, final BlockHitResult result) {
        final var world = player.level();
        if (!player.isShiftKeyDown() || player.isSpectator()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        final var state = world.getBlockState(pos);
        if (!(world.getBlockEntity(pos) instanceof final SmartFlapBearingBlockEntity ignored)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        final var heldItem = player.getItemInHand(hand);
        if (AllItems.LINKED_CONTROLLER.isIn(heldItem) || AllItems.WRENCH.isIn(heldItem)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        final var ray = RaycastHelper.rayTraceRange(world, player, 10.0);
        if (ray == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        final DualLinkBehaviour frontBehaviour = BlockEntityBehaviour.get(world, pos, DualLinkBehaviour.FRONT_TYPE);
        if (tryApply(world, pos, heldItem, ray.getLocation(), frontBehaviour)) {
            return ItemInteractionResult.SUCCESS;
        }

        final DualLinkBehaviour backBehaviour = BlockEntityBehaviour.get(world, pos, DualLinkBehaviour.BACK_TYPE);
        if (tryApply(world, pos, heldItem, ray.getLocation(), backBehaviour)) {
            return ItemInteractionResult.SUCCESS;
        }

        return ItemInteractionResult.FAIL;
    }

    private static boolean tryApply(final net.minecraft.world.level.Level world, final BlockPos pos,
                                    final net.minecraft.world.item.ItemStack heldItem, final net.minecraft.world.phys.Vec3 hitLocation,
                                    final DualLinkBehaviour behaviour) {
        if (behaviour == null) {
            return false;
        }

        for (final boolean first : new boolean[]{false, true}) {
            if (!behaviour.testHit(first, hitLocation)) {
                continue;
            }
            if (!world.isClientSide()) {
                behaviour.setFrequency(first, heldItem);
            }
            world.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, .25f, .1f);
            return true;
        }

        return false;
    }
}
