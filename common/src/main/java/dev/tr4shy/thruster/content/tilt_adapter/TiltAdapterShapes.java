package dev.tr4shy.thruster.content.tilt_adapter;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class TiltAdapterShapes {
    public static final VoxelShaper TILT_ADAPTER = ShapeBuilder.shape()
            .add(Block.box(0, 0, 3, 16, 16, 16))
            .forDirectional();

    private TiltAdapterShapes() {
    }

    public static final class ShapeBuilder {
        private VoxelShape shape;

        private ShapeBuilder(final VoxelShape shape) {
            this.shape = shape;
        }

        public static ShapeBuilder shape() {
            return new ShapeBuilder(Shapes.empty());
        }

        public ShapeBuilder add(final VoxelShape shape) {
            this.shape = Shapes.or(this.shape, shape);
            return this;
        }

        public VoxelShaper forDirectional() {
            return VoxelShaper.forDirectional(this.shape, Direction.NORTH);
        }
    }
}
