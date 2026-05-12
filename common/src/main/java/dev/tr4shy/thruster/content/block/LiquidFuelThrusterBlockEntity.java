package dev.tr4shy.thruster.content.block;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import dev.simulated_team.simulated.multiloader.tanks.CFluidType;
import dev.simulated_team.simulated.multiloader.tanks.SingleTank;
import dev.simulated_team.simulated.service.SimPlatformService;
import dev.tr4shy.thruster.index.ThrusterTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

public class LiquidFuelThrusterBlockEntity extends AbstractThrusterBlockEntity implements MenuProvider {
    private static final String CDG_MOD_ID = "createdieselgenerators";
    public static final int TANK_CAPACITY_MB = 4000;
    private static final double BASE_THRUST = 5000.0;
    private static final double BASE_AIRFLOW = 0.03;
    private static final float DEFAULT_BURN_RATE = 0.05f;
    private static final float DIESEL_BASE_STRENGTH = 6144.0f;
    private static final FuelProfile DEFAULT_FUEL_PROFILE = new FuelProfile(1.0f, DEFAULT_BURN_RATE);

    private static @Nullable ReflectionCache reflectionCache;

    private final CallbackTank tank = new CallbackTank(TANK_CAPACITY_MB);
    private ThrusterFrequencyBehaviour frequencyBehaviour;
    private int receivedSignal;
    private float fuelTicksRemaining;

    public LiquidFuelThrusterBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(final List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        this.frequencyBehaviour = new ThrusterFrequencyBehaviour(this, this::setReceivedSignal);
        behaviours.add(this.frequencyBehaviour);
    }

    @Override
    protected void serverTick() {
        if (!this.isActive()) {
            return;
        }

        final FuelProfile fuelProfile = this.getFuelProfile();
        if (fuelProfile == null) {
            return;
        }

        if (this.fuelTicksRemaining < 1.0f) {
            if (this.tank.amount < 1) {
                return;
            }
            this.fuelTicksRemaining += 1.0f / fuelProfile.burnRate();
            this.tank.extract(this.tank.type, 1, false);
        }

        this.fuelTicksRemaining = Math.max(0.0f, this.fuelTicksRemaining - 1.0f);
    }

    protected boolean hasValidFuel() {
        return this.getFuelProfile() != null;
    }

    @Override
    protected boolean canThrust() {
        return this.hasValidFuel() && (this.fuelTicksRemaining > 0.0f || this.tank.amount >= 1);
    }

    @Override
    protected double getBaseThrust() {
        final FuelProfile fuelProfile = this.getFuelProfile();
        return BASE_THRUST * (fuelProfile == null ? 0.0 : fuelProfile.strengthScale());
    }

    @Override
    protected double getBaseAirflow() {
        final FuelProfile fuelProfile = this.getFuelProfile();
        return BASE_AIRFLOW * (fuelProfile == null ? 0.0 : fuelProfile.strengthScale());
    }

    @Override
    protected double getExhaustOriginOffset() {
        return 1.52;
    }

    @Override
    protected boolean appendTooltip(final List<Component> tooltip, final boolean isPlayerSneaking) {
        final MutableComponent line = Component.literal("Fuel: " + this.tank.amount + " / " + this.tank.capacity + " mB")
                .withStyle(ChatFormatting.AQUA);
        tooltip.add(line);
        final FuelProfile fuelProfile = this.getFuelProfile();
        if (fuelProfile != null) {
            tooltip.add(Component.literal(String.format("Fuel Tier: x%.2f", fuelProfile.strengthScale())).withStyle(ChatFormatting.GOLD));
        }
        if (!this.hasValidFuel() && !this.tank.type.isBlank()) {
            tooltip.add(Component.literal("Invalid fuel").withStyle(ChatFormatting.RED));
        }
        return true;
    }

    public SingleTank getExposedTank(@Nullable final net.minecraft.core.Direction direction) {
        return this.tank;
    }

    @Override
    public void updateSignal() {
        if (this.level == null) {
            return;
        }

        final int clampedSignal = Math.clamp(Math.max(this.level.getBestNeighborSignal(this.worldPosition), this.receivedSignal), 0, 15);
        final boolean powered = clampedSignal > 0;
        final BlockState currentState = this.getBlockState();

        if (currentState.getValue(AbstractThrusterBlock.POWERED) != powered) {
            this.level.setBlock(this.worldPosition, currentState.setValue(AbstractThrusterBlock.POWERED, powered), 3);
        }

        this.signalStrength = clampedSignal;
        this.setChanged();
        this.sendData();
    }

    public void setReceivedSignal(final int signalStrength) {
        this.receivedSignal = signalStrength;
        this.updateSignal();
    }

    public ThrusterFrequencyBehaviour getFrequencyBehaviour() {
        return this.frequencyBehaviour;
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(final int id, final Inventory inventory, final Player player) {
        return LiquidFuelThrusterMenu.create(id, inventory, this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(this.getBlockState().getBlock().getDescriptionId());
    }

    @Override
    protected void write(final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
        tag.put("FuelTank", this.tank.write());
        tag.putFloat("FuelTicksRemaining", this.fuelTicksRemaining);
        super.write(tag, registries, clientPacket);
    }

    @Override
    protected void read(final CompoundTag tag, final HolderLookup.Provider registries, final boolean clientPacket) {
        if (tag.contains("FuelTank")) {
            this.tank.read(tag.getCompound("FuelTank"));
        }
        this.fuelTicksRemaining = tag.getFloat("FuelTicksRemaining");
        super.read(tag, registries, clientPacket);
    }

    private @Nullable FuelProfile getFuelProfile() {
        if (this.tank.type.isBlank()) {
            return null;
        }

        if (SimPlatformService.INSTANCE.isLoaded(CDG_MOD_ID)) {
            final FuelProfile dieselFuelProfile = this.getDieselGeneratorsFuelProfile(this.tank.type.fluid);
            if (dieselFuelProfile != null) {
                return dieselFuelProfile;
            }
        }

        if (this.tank.type.fluid.builtInRegistryHolder().is(ThrusterTags.LIQUID_THRUSTER_FUEL)) {
            return DEFAULT_FUEL_PROFILE;
        }

        return null;
    }

    private @Nullable FuelProfile getDieselGeneratorsFuelProfile(final Fluid fluid) {
        final ReflectionCache cache = ReflectionCache.get(this.level);
        if (cache == null) {
            return null;
        }

        try {
            final Optional<?> lookupOptional = (Optional<?>) cache.lookupMethod.invoke(this.level.registryAccess(), cache.fuelTypeKey);
            if (lookupOptional.isEmpty()) {
                return null;
            }

            final Object fuelType = cache.getTypeForMethod.invoke(null, lookupOptional.get(), fluid);
            if (fuelType == null || fuelType.equals(cache.emptyFuelType)) {
                return null;
            }

            final Object normalProperties = cache.normalMethod.invoke(fuelType);
            final float strength = ((Float) cache.strengthMethod.invoke(normalProperties));
            final float burnRate = ((Float) cache.burnMethod.invoke(normalProperties));
            return new FuelProfile(strength / DIESEL_BASE_STRENGTH, burnRate);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private record FuelProfile(float strengthScale, float burnRate) {
    }

    private record ReflectionCache(
            Object fuelTypeKey,
            Object emptyFuelType,
            Method lookupMethod,
            Method getTypeForMethod,
            Method normalMethod,
            Method strengthMethod,
            Method burnMethod
    ) {
        private static @Nullable ReflectionCache get(final net.minecraft.world.level.Level level) {
            if (level == null) {
                return null;
            }

            if (reflectionCache != null) {
                return reflectionCache;
            }

            try {
                final Class<?> registriesClass = Class.forName("com.jesz.createdieselgenerators.CDGRegistries");
                final Class<?> fuelTypeClass = Class.forName("com.jesz.createdieselgenerators.fuel_type.FuelType");
                final Class<?> propertiesClass = Class.forName("com.jesz.createdieselgenerators.fuel_type.FuelType$PerEngineProperties");

                final Field fuelTypeField = registriesClass.getField("FUEL_TYPE");
                final Field emptyField = fuelTypeClass.getField("EMPTY");
                final Method lookupMethod = level.registryAccess().getClass().getMethod("lookup", ResourceKey.class);
                final Method getTypeForMethod = fuelTypeClass.getMethod("getTypeFor", HolderLookup.RegistryLookup.class, Fluid.class);
                final Method normalMethod = fuelTypeClass.getMethod("normal");
                final Method strengthMethod = propertiesClass.getMethod("strength");
                final Method burnMethod = propertiesClass.getMethod("burn");

                reflectionCache = new ReflectionCache(
                        fuelTypeField.get(null),
                        emptyField.get(null),
                        lookupMethod,
                        getTypeForMethod,
                        normalMethod,
                        strengthMethod,
                        burnMethod
                );
                return reflectionCache;
            } catch (ReflectiveOperationException ignored) {
                return null;
            }
        }
    }

    private class CallbackTank extends SingleTank {
        private CallbackTank(final int capacity) {
            super(capacity);
        }

        @Override
        public long insert(final CFluidType insertedType, final long maxAmount, final boolean simulate, @Nullable final Runnable beforeApply) {
            final long inserted = super.insert(insertedType, maxAmount, simulate, beforeApply);
            if (!simulate && inserted > 0) {
                LiquidFuelThrusterBlockEntity.this.setChanged();
                LiquidFuelThrusterBlockEntity.this.sendData();
            }
            return inserted;
        }

        @Override
        public long extract(final CFluidType extractedType, final long maxAmount, final boolean simulate, @Nullable final Runnable beforeApply) {
            final long extracted = super.extract(extractedType, maxAmount, simulate, beforeApply);
            if (!simulate && extracted > 0) {
                LiquidFuelThrusterBlockEntity.this.setChanged();
                LiquidFuelThrusterBlockEntity.this.sendData();
            }
            return extracted;
        }
    }
}
