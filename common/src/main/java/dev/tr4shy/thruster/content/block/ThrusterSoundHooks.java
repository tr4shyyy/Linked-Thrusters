package dev.tr4shy.thruster.content.block;

import dev.tr4shy.thruster.client.sound.ThrusterLoopSoundController;

public final class ThrusterSoundHooks {
    private ThrusterSoundHooks() {
    }

    public static void clientTick(final AbstractThrusterBlockEntity blockEntity) {
        if (blockEntity.getLevel() == null || !blockEntity.getLevel().isClientSide()) {
            return;
        }

        ThrusterLoopSoundController.tick(blockEntity);
    }
}
