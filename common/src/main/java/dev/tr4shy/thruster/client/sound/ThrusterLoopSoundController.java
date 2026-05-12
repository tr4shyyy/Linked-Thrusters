package dev.tr4shy.thruster.client.sound;

import dev.tr4shy.thruster.content.block.AbstractThrusterBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import java.util.HashMap;
import java.util.Map;

public final class ThrusterLoopSoundController {
    private static final Map<BlockPos, ThrusterLoopSoundInstance> ACTIVE_SOUNDS = new HashMap<>();

    private ThrusterLoopSoundController() {
    }

    public static void tick(final AbstractThrusterBlockEntity blockEntity) {
        final Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.isPaused()) {
            return;
        }

        final BlockPos pos = blockEntity.getBlockPos();
        final ThrusterLoopSoundInstance current = ACTIVE_SOUNDS.get(pos);

        if (!blockEntity.isActive()) {
            if (current != null) {
                current.requestStop();
                ACTIVE_SOUNDS.remove(pos);
            }
            return;
        }

        if (current == null || current.isStopped()) {
            final ThrusterLoopSoundInstance created = new ThrusterLoopSoundInstance(blockEntity);
            ACTIVE_SOUNDS.put(pos, created);
            minecraft.getSoundManager().play(created);
        }
    }
}
