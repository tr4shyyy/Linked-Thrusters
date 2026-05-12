package dev.tr4shy.thruster.content.block;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import dev.eriksonn.aeronautics.content.blocks.propeller.behaviour.PropellerActorBehaviour;
import dev.ryanhcode.sable.api.block.propeller.BlockEntityPropeller;
import dev.ryanhcode.sable.api.block.propeller.BlockEntitySubLevelPropellerActor;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.tr4shy.thruster.index.ThrusterParticleTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.List;

public abstract class AbstractThrusterBlockEntity extends SmartBlockEntity
        implements BlockEntitySubLevelPropellerActor, BlockEntityPropeller, IHaveGoggleInformation {
    private static final double THRUST_FORCE_SCALE = 0.75d;
    private static final int PLUME_DAMAGE_INTERVAL_TICKS = 2;
    private static final float PLUME_DAMAGE_AMOUNT = 40.0f;
    private static final int PLUME_FIRE_TICKS = 100;
    private static final double PLUME_DAMAGE_LENGTH = 6.0d;
    private static final double PLUME_DAMAGE_RADIUS = 0.85d;

    protected final Vector3d thrustDirection = new Vector3d(0, 0, 1);
    protected PropellerActorBehaviour behavior;
    protected int signalStrength;
    protected int tickCounter;

    protected AbstractThrusterBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(final List<BlockEntityBehaviour> behaviours) {
        this.behavior = this.createBehavior();
        behaviours.add(this.behavior);
    }

    protected PropellerActorBehaviour createBehavior() {
        final PropellerActorBehaviour propellerBehavior = new PropellerActorBehaviour(this, this);
        propellerBehavior.addSimpleLayer(0.0, this.getParticleRadius());
        propellerBehavior.setParticleAmountUpdater(() -> this.isActive() ? this.getParticleAmount() : 0.0);
        propellerBehavior.setParticleCountProperties(12, 4);
        propellerBehavior.setParticlePositionUpdater((vec, random) -> {
            final double radius = Math.sqrt(random.nextDouble()) * this.getParticleRadius();
            final double angle = Math.PI * 2.0 * random.nextDouble();
            final Direction facing = this.getBlockDirection();
            switch (facing.getAxis()) {
                case X -> vec.set(0.0, Math.cos(angle) * radius, Math.sin(angle) * radius);
                case Y -> vec.set(Math.cos(angle) * radius, 0.0, Math.sin(angle) * radius);
                case Z -> vec.set(Math.cos(angle) * radius, Math.sin(angle) * radius, 0.0);
            }
        });
        return propellerBehavior;
    }

    protected double getParticleRadius() {
        return 0.42;
    }

    protected double getParticleAmount() {
        return 3.0 + this.signalStrength * 0.35;
    }

    protected int getExhaustParticleCount() {
        return 2 + (int) Math.ceil(this.getThrottle() * 4.0);
    }

    protected double getExhaustOriginOffset() {
        return 0.54;
    }

    protected Direction getExhaustDirection() {
        return this.getBlockDirection();
    }

    protected Vec3 getExhaustAnchorOffset(final Direction exhaustDirection) {
        return Vec3.ZERO;
    }

    protected double getExhaustParticleSpeed() {
        return 4.0 * Math.max(this.getThrottle(), 5.0 / 15.0);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.updateSignal();
        this.updateThrustDirection();
    }

    @Override
    public void tick() {
        super.tick();
        this.tickCounter++;

        this.updateThrustDirection();

        if (!this.level.isClientSide) {
            this.serverTick();
            if (this.isActive() && this.tickCounter % PLUME_DAMAGE_INTERVAL_TICKS == 0) {
                this.damageEntitiesInExhaustPlume();
            }
        }

        if (this.isActive() && !this.isVirtual() && this.behavior != null) {
            this.behavior.pushEntities();
            if (this.level.isClientSide) {
                ThrusterSoundHooks.clientTick(this);
                this.spawnThrusterExhaust();
            }
        }
    }

    protected void serverTick() {
    }

    protected Direction getForceDirection() {
        return this.getBlockDirection();
    }

    protected void updateThrustDirection() {
        final Direction direction = this.getForceDirection();
        this.thrustDirection.set(direction.getStepX(), direction.getStepY(), direction.getStepZ());
        if (this.behavior != null) {
            this.behavior.setThrustDirection(this.thrustDirection);
        }
    }

    protected void spawnThrusterExhaust() {
        final Direction nozzleDirection = this.getExhaustDirection();
        final Vec3 nozzleVec = Vec3.atLowerCornerOf(nozzleDirection.getNormal());
        final Vec3 plumeOrigin = Vec3.atCenterOf(this.worldPosition)
                .add(nozzleVec.scale(this.getExhaustOriginOffset()))
                .add(this.getExhaustAnchorOffset(nozzleDirection));
        final int particleCount = this.getExhaustParticleCount();
        final double baseSpeed = this.getExhaustParticleSpeed();

        for (int i = 0; i < particleCount; i++) {
            final Vec3 lateral = this.randomNozzleOffset(nozzleDirection);
            final Vec3 position = plumeOrigin.add(lateral);
            final double speedScale = baseSpeed * (0.7 + this.level.random.nextDouble() * 0.6);
            final Vec3 motion = nozzleVec.scale(speedScale).add(lateral.scale(0.12));
            this.level.addParticle(ThrusterParticleTypes.PLUME.get(), position.x, position.y, position.z, motion.x, motion.y, motion.z);
        }
    }

    protected void damageEntitiesInExhaustPlume() {
        if (this.level == null || this.level.isClientSide || !this.isActive()) {
            return;
        }

        final Direction exhaustDirection = this.getExhaustDirection();
        final Vec3 nozzleDirection = Vec3.atLowerCornerOf(exhaustDirection.getNormal());
        final Vec3 nozzleOrigin = Vec3.atCenterOf(this.worldPosition)
                .add(nozzleDirection.scale(this.getExhaustOriginOffset()))
                .add(this.getExhaustAnchorOffset(exhaustDirection));
        final Vec3 plumeEnd = nozzleOrigin.add(nozzleDirection.scale(PLUME_DAMAGE_LENGTH));
        final AABB queryBox = new AABB(nozzleOrigin, plumeEnd).inflate(PLUME_DAMAGE_RADIUS);
        final DamageSource damageSource = this.level.damageSources().onFire();

        for (final LivingEntity entity : this.level.getEntitiesOfClass(LivingEntity.class, queryBox)) {
            final double distanceSq = distanceSqPointToSegment(entity.position(), nozzleOrigin, plumeEnd);
            if (distanceSq > PLUME_DAMAGE_RADIUS * PLUME_DAMAGE_RADIUS) {
                continue;
            }

            entity.hurt(damageSource, PLUME_DAMAGE_AMOUNT);
            entity.setRemainingFireTicks(Math.max(entity.getRemainingFireTicks(), PLUME_FIRE_TICKS));
        }
    }

    private static double distanceSqPointToSegment(final Vec3 point, final Vec3 a, final Vec3 b) {
        final Vec3 ab = b.subtract(a);
        final double abLenSq = ab.lengthSqr();
        if (abLenSq < 1.0e-7d) {
            return point.distanceToSqr(a);
        }

        final double t = Math.clamp(point.subtract(a).dot(ab) / abLenSq, 0.0d, 1.0d);
        final Vec3 projection = a.add(ab.scale(t));
        return point.distanceToSqr(projection);
    }

    private Vec3 randomNozzleOffset(final Direction nozzleDirection) {
        final double spreadA = (this.level.random.nextDouble() - 0.5) * 0.28;
        final double spreadB = (this.level.random.nextDouble() - 0.5) * 0.28;

        return switch (nozzleDirection.getAxis()) {
            case X -> new Vec3(0.0, spreadA, spreadB);
            case Y -> new Vec3(spreadA, 0.0, spreadB);
            case Z -> new Vec3(spreadA, spreadB, 0.0);
        };
    }

    public void updateSignal() {
        if (this.level == null) {
            return;
        }

        final int newSignalStrength = this.level.getBestNeighborSignal(this.worldPosition);
        final boolean powered = newSignalStrength > 0;
        final BlockState currentState = this.getBlockState();

        if (currentState.getValue(AbstractThrusterBlock.POWERED) != powered) {
            this.level.setBlock(this.worldPosition, currentState.setValue(AbstractThrusterBlock.POWERED, powered), 3);
        }

        if (newSignalStrength != this.signalStrength) {
            this.signalStrength = newSignalStrength;
            this.setChanged();
            this.sendData();
        }
    }

    protected double getThrottle() {
        return this.signalStrength / 15.0;
    }

    public float getThrottleForSound() {
        return (float) this.getThrottle();
    }

    @Override
    public Direction getBlockDirection() {
        return this.getBlockState().getValue(AbstractThrusterBlock.FACING);
    }

    @Override
    public double getThrust() {
        return this.getBaseThrust() * this.getThrottle() * THRUST_FORCE_SCALE;
    }

    @Override
    public double getAirflow() {
        return this.getBaseAirflow() * this.getThrottle();
    }

    @Override
    public double getScaledThrust() {
        // Thrusters should provide steady force; propeller airflow scaling incorrectly
        // collapses thrust to zero once contraption velocity approaches the airflow speed.
        return -this.getThrust() * this.getCurrentAirPressure();
    }

    @Override
    public boolean isActive() {
        return this.signalStrength > 0 && this.canThrust();
    }

    protected abstract boolean canThrust();

    protected abstract double getBaseThrust();

    protected abstract double getBaseAirflow();

    protected boolean appendTooltip(final List<Component> tooltip, final boolean isPlayerSneaking) {
        return false;
    }

    @Override
    public boolean addToGoggleTooltip(final List<Component> tooltip, final boolean isPlayerSneaking) {
        boolean shown = false;
        if (this.isActive() && this.behavior != null) {
            shown = this.behavior.addToGoggleTooltip(tooltip, isPlayerSneaking);
        }

        final boolean appended = this.appendTooltip(tooltip, isPlayerSneaking);
        if (!shown && !appended) {
            final MutableComponent status = Component.literal(this.signalStrength > 0 ? "Awaiting fuel" : "No redstone")
                    .withStyle(ChatFormatting.GRAY);
            tooltip.add(Component.translatable(this.getBlockState().getBlock().getDescriptionId()).withStyle(ChatFormatting.WHITE));
            tooltip.add(status);
            return true;
        }

        return shown || appended;
    }

    @Override
    public void sable$physicsTick(final ServerSubLevel subLevel, final RigidBodyHandle handle, final double timeStep) {
        if (this.isActive()) {
            this.applyForces(subLevel, JOMLConversion.toMojang(this.thrustDirection), timeStep);
        }
    }

    @Override
    protected void write(final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
        tag.putInt("SignalStrength", this.signalStrength);
        super.write(tag, registries, clientPacket);
    }

    @Override
    protected void read(final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
        this.signalStrength = tag.getInt("SignalStrength");
        super.read(tag, registries, clientPacket);
    }

    public BlockEntityPropeller getPropeller() {
        return this;
    }
}
