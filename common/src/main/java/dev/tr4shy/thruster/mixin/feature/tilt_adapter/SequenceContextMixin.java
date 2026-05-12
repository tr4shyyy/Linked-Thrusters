package dev.tr4shy.thruster.mixin.feature.tilt_adapter;

import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlockEntity;
import dev.tr4shy.thruster.content.tilt_adapter.ISnappingSequenceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(SequencedGearshiftBlockEntity.SequenceContext.class)
public class SequenceContextMixin implements ISnappingSequenceContext {
    @Unique
    private boolean tr4shy_thruster$shouldSnap;

    @Override
    public void setSnapToZero(final boolean snap) {
        this.tr4shy_thruster$shouldSnap = snap;
    }

    @Override
    public boolean shouldSnapToZero() {
        return this.tr4shy_thruster$shouldSnap;
    }
}
