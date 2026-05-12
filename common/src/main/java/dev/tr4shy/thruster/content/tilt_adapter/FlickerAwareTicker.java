package dev.tr4shy.thruster.content.tilt_adapter;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

public class FlickerAwareTicker extends BlockEntityBehaviour {
    public static final BehaviourType<FlickerAwareTicker> TYPE = new BehaviourType<>();

    private final int flickerThreshold;
    private Runnable pendingUpdate;
    private int internalTally;

    public FlickerAwareTicker(final SmartBlockEntity blockEntity, final int flickerThreshold) {
        super(blockEntity);
        this.flickerThreshold = flickerThreshold;
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }

    @Override
    public void tick() {
        super.tick();

        if (internalTally > 0) {
            internalTally--;
        }

        if (getWorld().isClientSide || pendingUpdate == null) {
            return;
        }

        if (canUpdate()) {
            execute(pendingUpdate);
        }
    }

    public void scheduleUpdate(final Runnable updateAction) {
        if (canUpdate()) {
            execute(updateAction);
        } else {
            this.pendingUpdate = updateAction;
        }
    }

    private void execute(final Runnable action) {
        action.run();
        pendingUpdate = null;
        internalTally += 10;
    }

    private boolean canUpdate() {
        if (internalTally > flickerThreshold) {
            return false;
        }
        if (blockEntity instanceof final KineticBlockEntity kineticBlockEntity) {
            return kineticBlockEntity.getFlickerScore() <= flickerThreshold;
        }
        return true;
    }
}
