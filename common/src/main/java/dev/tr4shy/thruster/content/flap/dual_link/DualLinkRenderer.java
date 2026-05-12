package dev.tr4shy.thruster.content.flap.dual_link;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;

public final class DualLinkRenderer {
    private DualLinkRenderer() {
    }

    public static void renderOnBlockEntity(final SmartBlockEntity be, final PoseStack ms,
                                           final MultiBufferSource buffer, final int light, final int overlay) {
        renderBehaviour(be, ms, buffer, light, overlay, DualLinkBehaviour.FRONT_TYPE);
        renderBehaviour(be, ms, buffer, light, overlay, DualLinkBehaviour.BACK_TYPE);
    }

    private static void renderBehaviour(final SmartBlockEntity be, final PoseStack ms, final MultiBufferSource buffer,
                                        final int light, final int overlay, final com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType<DualLinkBehaviour> type) {
        final DualLinkBehaviour behaviour = be.getBehaviour(type);
        if (behaviour == null) {
            return;
        }

        renderSlot(be, ms, buffer, light, overlay, behaviour, true,
                behaviour.getNetworkKey().getFirst().getStack(), behaviour.firstSlot);
        renderSlot(be, ms, buffer, light, overlay, behaviour, false,
                behaviour.getNetworkKey().getSecond().getStack(), behaviour.secondSlot);
    }

    private static void renderSlot(final SmartBlockEntity be, final PoseStack ms, final MultiBufferSource buffer,
                                   final int light, final int overlay, final DualLinkBehaviour behaviour,
                                   final boolean first, final ItemStack stack,
                                   final com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform transform) {
        ms.pushPose();
        transform.transform(be.getLevel(), be.getBlockPos(), be.getBlockState(), ms);
        ValueBoxRenderer.renderItemIntoValueBox(stack, ms, buffer, light, overlay);
        ms.popPose();
    }
}
