package dev.tr4shy.thruster.client.sound;

import dev.tr4shy.thruster.content.block.AbstractThrusterBlockEntity;
import dev.tr4shy.thruster.index.ThrusterSoundEvents;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class ThrusterLoopSoundInstance extends AbstractTickableSoundInstance {
    private final AbstractThrusterBlockEntity blockEntity;

    public ThrusterLoopSoundInstance(final AbstractThrusterBlockEntity blockEntity) {
        super(ThrusterSoundEvents.THRUSTER_LOOP.get(), SoundSource.BLOCKS, RandomSource.create());
        this.blockEntity = blockEntity;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01f;
        this.pitch = 1.0f;
        updatePosition();
    }

    @Override
    public void tick() {
        if (this.blockEntity.isRemoved() || this.blockEntity.getLevel() == null || !this.blockEntity.isActive()) {
            this.stop();
            return;
        }

        updatePosition();
        final float throttle = this.blockEntity.getThrottleForSound();
        this.volume = Mth.lerp(throttle, 0.14f, 0.8f);
        this.pitch = Mth.lerp(throttle, 0.7f, 1.2f);
    }

    private void updatePosition() {
        final var pos = this.blockEntity.getBlockPos();
        this.x = pos.getX() + 0.5;
        this.y = pos.getY() + 0.5;
        this.z = pos.getZ() + 0.5;
    }

    public void requestStop() {
        this.stop();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public boolean canPlaySound() {
        return !this.blockEntity.isRemoved() && this.blockEntity.getLevel() != null;
    }
}
