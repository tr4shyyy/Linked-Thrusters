package dev.tr4shy.thruster.content.flap.dual_link;

import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.clipboard.ClipboardCloneable;
import com.simibubi.create.content.redstone.link.IRedstoneLinkable;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import net.createmod.catnip.data.Couple;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;

import java.util.function.IntConsumer;

public class DualLinkBehaviour extends BlockEntityBehaviour implements IRedstoneLinkable, ClipboardCloneable {
    public static final BehaviourType<DualLinkBehaviour> FRONT_TYPE = new BehaviourType<>("front_flap_bearing_behaviour");
    public static final BehaviourType<DualLinkBehaviour> BACK_TYPE = new BehaviourType<>("back_flap_bearing_behaviour");

    protected final boolean front;
    protected RedstoneLinkNetworkHandler.Frequency frequencyFirst = RedstoneLinkNetworkHandler.Frequency.EMPTY;
    protected RedstoneLinkNetworkHandler.Frequency frequencyLast = RedstoneLinkNetworkHandler.Frequency.EMPTY;
    protected final ValueBoxTransform firstSlot;
    protected final ValueBoxTransform secondSlot;
    protected Vec3 textShift = Vec3.ZERO;
    protected boolean newPosition = true;
    protected final IntConsumer signalCallback;

    public DualLinkBehaviour(final SmartBlockEntity be,
                             final Pair<ValueBoxTransform, ValueBoxTransform> slots,
                             final IntConsumer signalCallback,
                             final boolean front) {
        super(be);
        this.signalCallback = signalCallback;
        this.front = front;
        this.firstSlot = slots.getLeft();
        this.secondSlot = slots.getRight();
    }

    public DualLinkBehaviour moveText(final Vec3 shift) {
        textShift = shift;
        return this;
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

    public void notifySignalChange() {
        Create.REDSTONE_LINK_NETWORK_HANDLER.updateNetworkOf(getWorld(), this);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (getWorld().isClientSide) {
            return;
        }
        Create.REDSTONE_LINK_NETWORK_HANDLER.addToNetwork(getWorld(), this);
        newPosition = true;
    }

    @Override
    public Couple<RedstoneLinkNetworkHandler.Frequency> getNetworkKey() {
        return Couple.create(frequencyFirst, frequencyLast);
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
    public boolean isSafeNBT() {
        return true;
    }

    @Override
    public void write(final CompoundTag nbt, final HolderLookup.Provider registries, final boolean clientPacket) {
        super.write(nbt, registries, clientPacket);
        nbt.put("FrequencyFirst" + front, frequencyFirst.getStack().saveOptional(registries));
        nbt.put("FrequencyLast" + front, frequencyLast.getStack().saveOptional(registries));
        nbt.putLong("LastKnownPosition", blockEntity.getBlockPos().asLong());
    }

    @Override
    public void read(final CompoundTag nbt, final HolderLookup.Provider registries, final boolean clientPacket) {
        final long positionInTag = blockEntity.getBlockPos().asLong();
        final long positionKey = nbt.getLong("LastKnownPosition");
        newPosition = positionInTag != positionKey;

        super.read(nbt, registries, clientPacket);
        frequencyFirst = RedstoneLinkNetworkHandler.Frequency.of(ItemStack.parseOptional(registries, nbt.getCompound("FrequencyFirst" + front)));
        frequencyLast = RedstoneLinkNetworkHandler.Frequency.of(ItemStack.parseOptional(registries, nbt.getCompound("FrequencyLast" + front)));
    }

    public void setFrequency(final boolean first, ItemStack stack) {
        stack = stack.copy();
        stack.setCount(1);
        final ItemStack toCompare = first ? frequencyFirst.getStack() : frequencyLast.getStack();
        final boolean changed = !ItemStack.isSameItemSameComponents(stack, toCompare);

        if (changed) {
            Create.REDSTONE_LINK_NETWORK_HANDLER.removeFromNetwork(getWorld(), this);
        }

        if (first) {
            frequencyFirst = RedstoneLinkNetworkHandler.Frequency.of(stack);
        } else {
            frequencyLast = RedstoneLinkNetworkHandler.Frequency.of(stack);
        }

        if (!changed) {
            return;
        }

        blockEntity.sendData();
        Create.REDSTONE_LINK_NETWORK_HANDLER.addToNetwork(getWorld(), this);
    }

    public boolean testHit(final boolean first, final Vec3 hit) {
        final BlockState state = blockEntity.getBlockState();
        final Vec3 localHit = hit.subtract(Vec3.atLowerCornerOf(blockEntity.getBlockPos()));
        return (first ? firstSlot : secondSlot).testHit(getWorld(), getPos(), state, localHit);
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
    public BlockPos getLocation() {
        return getPos();
    }

    @Override
    public String getClipboardKey() {
        return "Frequencies";
    }

    @Override
    public boolean writeToClipboard(final HolderLookup.Provider registries, final CompoundTag tag, final Direction side) {
        tag.put("First", frequencyFirst.getStack().saveOptional(registries));
        tag.put("Last", frequencyLast.getStack().saveOptional(registries));
        return true;
    }

    @Override
    public boolean readFromClipboard(final HolderLookup.Provider registries, final CompoundTag tag, final Player player,
                                     final Direction side, final boolean simulate) {
        if (!tag.contains("First") || !tag.contains("Last")) {
            return false;
        }
        if (simulate) {
            return true;
        }
        setFrequency(true, ItemStack.parseOptional(registries, tag.getCompound("First")));
        setFrequency(false, ItemStack.parseOptional(registries, tag.getCompound("Last")));
        return true;
    }

    @Override
    public BehaviourType<?> getType() {
        return front ? FRONT_TYPE : BACK_TYPE;
    }
}
