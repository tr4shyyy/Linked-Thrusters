package dev.tr4shy.thruster.content.flap;

import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.Contraption;
import dev.tr4shy.thruster.index.ThrusterContraptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class FlapContraption extends Contraption {
    private static final Map<String, String> LEGACY_BLOCK_RENAMES = Map.of(
            "createpropulsionsimulated:copycat_wing", "createpropulsion:copycat_wing",
            "createpropulsionsimulated:copycat_wing_8", "createpropulsion:copycat_wing_8",
            "createpropulsionsimulated:copycat_wing_12", "createpropulsion:copycat_wing_12"
    );

    public int offset;
    protected Direction facing;

    @Override
    public boolean assemble(final Level world, final BlockPos pos) throws AssemblyException {
        return searchMovedStructure(world, pos, facing);
    }

    @Override
    public boolean searchMovedStructure(final Level world, final BlockPos pos, final Direction direction) throws AssemblyException {
        return super.searchMovedStructure(world, pos.relative(direction, offset + 1), null);
    }

    @Override
    protected boolean moveBlock(final Level world, final Direction direction, final Queue<BlockPos> frontier, final Set<BlockPos> visited)
            throws AssemblyException {
        return super.moveBlock(world, direction, frontier, visited);
    }

    @Override
    public CompoundTag writeNBT(final net.minecraft.core.HolderLookup.Provider registries, final boolean spawnPacket) {
        final CompoundTag tag = super.writeNBT(registries, spawnPacket);
        tag.putInt("facing", facing.get3DDataValue());
        tag.putInt("offset", offset);
        return tag;
    }

    @Override
    public void readNBT(final Level world, final CompoundTag tag, final boolean spawnData) {
        facing = Direction.from3DDataValue(tag.getInt("facing"));
        offset = tag.getInt("offset");
        super.readNBT(world, tag, spawnData);
        this.remapLegacyCopycatWings(tag);
        this.ensureBoundsInitialized();
    }

    @Override
    public ContraptionType getType() {
        return ThrusterContraptions.FLAP.value();
    }

    @Override
    public boolean isAnchoringBlockAt(final BlockPos pos) {
        return pos.equals(anchor.relative(facing.getOpposite(), offset + 1));
    }

    @Override
    public boolean canBeStabilized(final Direction facing, final BlockPos localPos) {
        if (BlockPos.ZERO.equals(localPos) || BlockPos.ZERO.equals(localPos.relative(facing))) {
            return false;
        }
        return facing.getAxis() == this.facing.getAxis();
    }

    public static FlapContraption assembleFlap(final Level world, final BlockPos pos, final Direction direction) throws AssemblyException {
        final FlapContraption contraption = new FlapContraption();
        contraption.facing = direction;
        if (!contraption.assemble(world, pos)) {
            return null;
        }
        contraption.startMoving(world);
        contraption.expandBoundsAroundAxis(direction.getAxis());
        return contraption;
    }

    private void ensureBoundsInitialized() {
        if (this.bounds != null) {
            return;
        }

        if (this.blocks == null || this.blocks.isEmpty()) {
            this.bounds = new AABB(BlockPos.ZERO);
            return;
        }

        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;

        for (final BlockPos localPos : this.blocks.keySet()) {
            minX = Math.min(minX, localPos.getX());
            minY = Math.min(minY, localPos.getY());
            minZ = Math.min(minZ, localPos.getZ());
            maxX = Math.max(maxX, localPos.getX() + 1);
            maxY = Math.max(maxY, localPos.getY() + 1);
            maxZ = Math.max(maxZ, localPos.getZ() + 1);
        }

        this.bounds = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
        this.expandBoundsAroundAxis(this.facing.getAxis());
    }

    private void remapLegacyCopycatWings(final CompoundTag tag) {
        if (this.blocks == null || this.blocks.isEmpty() || !tag.contains("Blocks", Tag.TAG_COMPOUND)) {
            return;
        }

        final CompoundTag blocksTag = tag.getCompound("Blocks");
        if (!blocksTag.contains("BlockList", Tag.TAG_LIST)) {
            return;
        }

        final ListTag blockList = blocksTag.getList("BlockList", Tag.TAG_COMPOUND);
        final Map<BlockPos, String> remapsByPos = new HashMap<>();
        for (int i = 0; i < blockList.size(); i++) {
            final CompoundTag blockTag = blockList.getCompound(i);
            if (!blockTag.contains("Data", Tag.TAG_COMPOUND)) {
                continue;
            }

            final CompoundTag dataTag = blockTag.getCompound("Data");
            final String legacyId = dataTag.getString("id");
            final String replacementId = LEGACY_BLOCK_RENAMES.get(legacyId);
            if (replacementId != null) {
                remapsByPos.put(BlockPos.of(blockTag.getLong("Pos")), replacementId);
            }
        }

        if (remapsByPos.isEmpty()) {
            return;
        }

        for (final Map.Entry<BlockPos, String> entry : remapsByPos.entrySet()) {
            final BlockPos localPos = entry.getKey();
            final StructureTemplate.StructureBlockInfo blockInfo = this.blocks.get(localPos);
            if (blockInfo == null || !blockInfo.state().isAir()) {
                continue;
            }

            final Block replacementBlock = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(entry.getValue()));
            if (replacementBlock == net.minecraft.world.level.block.Blocks.AIR) {
                continue;
            }

            this.blocks.put(localPos, new StructureTemplate.StructureBlockInfo(
                    blockInfo.pos(),
                    replacementBlock.defaultBlockState(),
                    blockInfo.nbt()
            ));
        }
    }
}
