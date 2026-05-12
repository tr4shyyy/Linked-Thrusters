package dev.tr4shy.thruster.content.block;

import com.simibubi.create.Create;
import com.simibubi.create.content.redstone.link.IRedstoneLinkable;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.createmod.catnip.data.Couple;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.IntConsumer;

public class ThrusterFrequencyBehaviour extends BlockEntityBehaviour implements IRedstoneLinkable {
    public static final BehaviourType<ThrusterFrequencyBehaviour> TYPE = new BehaviourType<>("thruster_frequency");

    private RedstoneLinkNetworkHandler.Frequency frequencyFirst = RedstoneLinkNetworkHandler.Frequency.EMPTY;
    private RedstoneLinkNetworkHandler.Frequency frequencySecond = RedstoneLinkNetworkHandler.Frequency.EMPTY;
    private final IntConsumer signalCallback;

    public ThrusterFrequencyBehaviour(final SmartBlockEntity be, final IntConsumer signalCallback) {
        super(be);
        this.signalCallback = signalCallback;
    }

    @Override
    public boolean isListening() {
        return true;
    }

    @Override
    public int getTransmittedStrength() {
        return 0;
    }

    @Override
    public void setReceivedStrength(final int networkPower) {
        signalCallback.accept(networkPower);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (getWorld().isClientSide) {
            return;
        }
        Create.REDSTONE_LINK_NETWORK_HANDLER.addToNetwork(getWorld(), this);
    }

    @Override
    public void unload() {
        super.unload();
        if (getWorld().isClientSide) {
            return;
        }
        Create.REDSTONE_LINK_NETWORK_HANDLER.removeFromNetwork(getWorld(), this);
    }

    @Override
    public Couple<RedstoneLinkNetworkHandler.Frequency> getNetworkKey() {
        return Couple.create(frequencyFirst, frequencySecond);
    }

    @Override
    public BlockPos getLocation() {
        return getPos();
    }

    @Override
    public boolean isSafeNBT() {
        return true;
    }

    @Override
    public void write(final CompoundTag nbt, final HolderLookup.Provider registries, final boolean clientPacket) {
        super.write(nbt, registries, clientPacket);
        nbt.put("FrequencyFirst", frequencyFirst.getStack().saveOptional(registries));
        nbt.put("FrequencySecond", frequencySecond.getStack().saveOptional(registries));
    }

    @Override
    public void read(final CompoundTag nbt, final HolderLookup.Provider registries, final boolean clientPacket) {
        super.read(nbt, registries, clientPacket);
        frequencyFirst = RedstoneLinkNetworkHandler.Frequency.of(ItemStack.parseOptional(registries, nbt.getCompound("FrequencyFirst")));
        frequencySecond = RedstoneLinkNetworkHandler.Frequency.of(ItemStack.parseOptional(registries, nbt.getCompound("FrequencySecond")));
    }

    public void setFrequencyPair(ItemStack first, ItemStack second) {
        first = normalize(first);
        second = normalize(second);

        final boolean changed = !ItemStack.isSameItemSameComponents(first, frequencyFirst.getStack())
                || !ItemStack.isSameItemSameComponents(second, frequencySecond.getStack());

        if (changed) {
            Create.REDSTONE_LINK_NETWORK_HANDLER.removeFromNetwork(getWorld(), this);
        }

        frequencyFirst = RedstoneLinkNetworkHandler.Frequency.of(first);
        frequencySecond = RedstoneLinkNetworkHandler.Frequency.of(second);

        if (!changed) {
            return;
        }

        blockEntity.sendData();
        Create.REDSTONE_LINK_NETWORK_HANDLER.addToNetwork(getWorld(), this);
    }

    public ItemStack getFirstStack() {
        return frequencyFirst.getStack();
    }

    public ItemStack getSecondStack() {
        return frequencySecond.getStack();
    }

    private static ItemStack normalize(final ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        final ItemStack normalized = stack.copy();
        normalized.setCount(1);
        return normalized;
    }

    @Override
    public boolean isAlive() {
        final Level level = getWorld();
        final BlockPos pos = getPos();
        if (blockEntity.isChunkUnloaded() || blockEntity.isRemoved() || !level.isLoaded(pos)) {
            return false;
        }
        return level.getBlockEntity(pos) == blockEntity;
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }
}
