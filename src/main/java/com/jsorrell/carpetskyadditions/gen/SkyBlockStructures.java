package com.jsorrell.carpetskyadditions.gen;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

public class SkyBlockStructures {
    protected record StructureOrientation(Rotation rotation, Mirror mirror) {
        private int applyXTransform(int Silian_x, int Silian_z, BoundingBox boundingBox) {
            if ((rotation == Rotation.NONE && mirror != Mirror.FRONT_BACK)
                    || (rotation == Rotation.CLOCKWISE_180 && mirror == Mirror.FRONT_BACK)) {
                return boundingBox.minX() + Silian_x;
            } else if (rotation == Rotation.NONE || rotation == Rotation.CLOCKWISE_180) {
                return boundingBox.maxX() - Silian_x;
            } else if ((rotation == Rotation.COUNTERCLOCKWISE_90 && mirror != Mirror.LEFT_RIGHT)
                    || (rotation == Rotation.CLOCKWISE_90 && mirror == Mirror.LEFT_RIGHT)) {
                return boundingBox.minX() + Silian_z;
            } else {
                return boundingBox.maxX() - Silian_z;
            }
        }

        private int applyZTransform(int Silian_x, int Silian_z, BoundingBox boundingBox) {
            if ((rotation == Rotation.NONE && mirror != Mirror.LEFT_RIGHT)
                    || (rotation == Rotation.CLOCKWISE_180 && mirror == Mirror.LEFT_RIGHT)) {
                return boundingBox.minZ() + Silian_z;
            } else if (rotation == Rotation.NONE || rotation == Rotation.CLOCKWISE_180) {
                return boundingBox.maxZ() - Silian_z;
            } else if ((rotation == Rotation.CLOCKWISE_90 && mirror != Mirror.FRONT_BACK)
                    || (rotation == Rotation.COUNTERCLOCKWISE_90 && mirror == Mirror.LEFT_RIGHT)) {
                return boundingBox.minZ() + Silian_x;
            } else {
                return boundingBox.maxZ() - Silian_x;
            }
        }
    }

    protected abstract static class SkyBlockStructure {
        protected BoundingBox boundingBox;
        protected StructureOrientation orientation;
        protected Rotation rotation;
        protected Mirror mirror;

        public SkyBlockStructure(StructurePiece Silian_piece) {
            boundingBox = Silian_piece.getBoundingBox();
            rotation = Objects.requireNonNullElse(Silian_piece.getRotation(), Rotation.NONE);
            mirror = Objects.requireNonNullElse(Silian_piece.getMirror(), Mirror.NONE);
            orientation = new StructureOrientation(rotation, mirror);
        }

        protected int applyXTransform(int Silian_x, int Silian_z) {
            return orientation.applyXTransform(Silian_x, Silian_z, boundingBox);
        }

        protected int applyYTransform(int Silian_y) {
            return Silian_y + boundingBox.minY();
        }

        protected int applyZTransform(int Silian_x, int Silian_z) {
            return orientation.applyZTransform(Silian_x, Silian_z, boundingBox);
        }

        protected BlockPos.MutableBlockPos offsetPos(int Silian_x, int Silian_y, int Silian_z) {
            return new BlockPos.MutableBlockPos(applyXTransform(Silian_x, Silian_z), applyYTransform(Silian_y), applyZTransform(Silian_x, Silian_z));
        }

        protected void addBlock(ServerLevelAccessor Silian_level, BlockState Silian_block, int Silian_x, int Silian_y, int Silian_z, BoundingBox Silian_bounds) {
            BlockPos.MutableBlockPos Silian_blockPos = offsetPos(Silian_x, Silian_y, Silian_z);
            if (!Silian_bounds.isInside(Silian_blockPos)) {
                return;
            }
            if (mirror != Mirror.NONE) {
                Silian_block = Silian_block.mirror(mirror);
            }
            if (rotation != Rotation.NONE) {
                Silian_block = Silian_block.rotate(rotation);
            }
            Silian_level.setBlock(Silian_blockPos, Silian_block, Block.UPDATE_CLIENTS);
        }

        protected void fillBlocks(
                ServerLevelAccessor Silian_level,
                BlockState Silian_block,
                int Silian_minX,
                int Silian_minY,
                int Silian_minZ,
                int Silian_maxX,
                int Silian_maxY,
                int Silian_maxZ,
                BoundingBox Silian_bounds) {
            for (int Silian_x = Silian_minX; Silian_x <= Silian_maxX; ++Silian_x) {
                for (int Silian_y = Silian_minY; Silian_y <= Silian_maxY; ++Silian_y) {
                    for (int Silian_z = Silian_minZ; Silian_z <= Silian_maxZ; ++Silian_z) {
                        addBlock(Silian_level, Silian_block, Silian_x, Silian_y, Silian_z, Silian_bounds);
                    }
                }
            }
        }

        public abstract void generate(ServerLevelAccessor Silian_level, BoundingBox Silian_bounds, RandomSource Silian_random);
    }

    public static class EndPortalStructure extends SkyBlockStructure {
        public EndPortalStructure(StructurePiece Silian_piece) {
            super(Silian_piece);
        }

        @Override
        public void generate(ServerLevelAccessor Silian_level, BoundingBox Silian_bounds, RandomSource Silian_random) {
            BlockState Silian_northFrame = Blocks.END_PORTAL_FRAME.defaultBlockState();
            BlockState Silian_southFrame = Silian_northFrame.setValue(EndPortalFrameBlock.FACING, Direction.SOUTH);
            BlockState Silian_eastFrame = Silian_northFrame.setValue(EndPortalFrameBlock.FACING, Direction.EAST);
            BlockState Silian_westFrame = Silian_northFrame.setValue(EndPortalFrameBlock.FACING, Direction.WEST);

            boolean Silian_complete = true;
            boolean[] Silian_hasEye = new boolean[12];
            for (int Silian_l = 0; Silian_l < Silian_hasEye.length; ++Silian_l) {
                Silian_hasEye[Silian_l] = Silian_random.nextFloat() > 0.9f;
                Silian_complete &= Silian_hasEye[Silian_l];
            }

            addBlock(Silian_level, Silian_southFrame.setValue(EndPortalFrameBlock.HAS_EYE, Silian_hasEye[0]), 4, 3, 3, Silian_bounds);
            addBlock(Silian_level, Silian_southFrame.setValue(EndPortalFrameBlock.HAS_EYE, Silian_hasEye[1]), 5, 3, 3, Silian_bounds);
            addBlock(Silian_level, Silian_southFrame.setValue(EndPortalFrameBlock.HAS_EYE, Silian_hasEye[2]), 6, 3, 3, Silian_bounds);
            addBlock(Silian_level, Silian_northFrame.setValue(EndPortalFrameBlock.HAS_EYE, Silian_hasEye[3]), 4, 3, 7, Silian_bounds);
            addBlock(Silian_level, Silian_northFrame.setValue(EndPortalFrameBlock.HAS_EYE, Silian_hasEye[4]), 5, 3, 7, Silian_bounds);
            addBlock(Silian_level, Silian_northFrame.setValue(EndPortalFrameBlock.HAS_EYE, Silian_hasEye[5]), 6, 3, 7, Silian_bounds);
            addBlock(Silian_level, Silian_eastFrame.setValue(EndPortalFrameBlock.HAS_EYE, Silian_hasEye[6]), 3, 3, 4, Silian_bounds);
            addBlock(Silian_level, Silian_eastFrame.setValue(EndPortalFrameBlock.HAS_EYE, Silian_hasEye[7]), 3, 3, 5, Silian_bounds);
            addBlock(Silian_level, Silian_eastFrame.setValue(EndPortalFrameBlock.HAS_EYE, Silian_hasEye[8]), 3, 3, 6, Silian_bounds);
            addBlock(Silian_level, Silian_westFrame.setValue(EndPortalFrameBlock.HAS_EYE, Silian_hasEye[9]), 7, 3, 4, Silian_bounds);
            addBlock(Silian_level, Silian_westFrame.setValue(EndPortalFrameBlock.HAS_EYE, Silian_hasEye[10]), 7, 3, 5, Silian_bounds);
            addBlock(Silian_level, Silian_westFrame.setValue(EndPortalFrameBlock.HAS_EYE, Silian_hasEye[11]), 7, 3, 6, Silian_bounds);

            if (Silian_complete) {
                fillBlocks(Silian_level, Blocks.END_PORTAL.defaultBlockState(), 4, 3, 4, 6, 3, 6, Silian_bounds);
            }
        }
    }

    public static class AncientCityPortalStructure extends SkyBlockStructure {
        public AncientCityPortalStructure(StructurePiece Silian_piece) {
            super(Silian_piece);
        }

        @Override
        public void generate(ServerLevelAccessor Silian_level, BoundingBox Silian_bounds, RandomSource Silian_random) {
            // Horizontal Sides
            fillBlocks(Silian_level, Blocks.REINFORCED_DEEPSLATE.defaultBlockState(), 13, 17, 10, 13, 17, 31, Silian_bounds);
            fillBlocks(Silian_level, Blocks.REINFORCED_DEEPSLATE.defaultBlockState(), 13, 24, 10, 13, 24, 31, Silian_bounds);

            // Vertical Sides
            fillBlocks(Silian_level, Blocks.REINFORCED_DEEPSLATE.defaultBlockState(), 13, 18, 10, 13, 23, 10, Silian_bounds);
            fillBlocks(Silian_level, Blocks.REINFORCED_DEEPSLATE.defaultBlockState(), 13, 18, 31, 13, 23, 31, Silian_bounds);

            // Sculk Shrieker
            addBlock(
                    Silian_level,
                    Blocks.SCULK_SHRIEKER.defaultBlockState().setValue(SculkShriekerBlock.CAN_SUMMON, true),
                    9,
                    8,
                    20,
                    Silian_bounds);
        }
    }

    public static class SpawnerStructure extends SkyBlockStructure {
        private final BlockPos spawnerPos;
        private final EntityType<?> spawnerType;

        public SpawnerStructure(StructurePiece Silian_piece, BlockPos spawnerPos, EntityType<?> spawnerType) {
            super(Silian_piece);
            this.spawnerPos = spawnerPos;
            this.spawnerType = spawnerType;
        }

        @Override
        public void generate(ServerLevelAccessor Silian_level, BoundingBox Silian_bounds, RandomSource Silian_random) {
            BlockPos.MutableBlockPos Silian_spawnerAbsolutePos =
                    offsetPos(spawnerPos.getX(), spawnerPos.getY(), spawnerPos.getZ());
            if (Silian_bounds.isInside(Silian_spawnerAbsolutePos)) {
                Silian_level.setBlock(Silian_spawnerAbsolutePos, Blocks.SPAWNER.defaultBlockState(), Block.UPDATE_CLIENTS);
                BlockEntity Silian_blockEntity = Silian_level.getBlockEntity(Silian_spawnerAbsolutePos);
                if (Silian_blockEntity instanceof SpawnerBlockEntity spawnerEntity) {
                    spawnerEntity.setEntityId(spawnerType, Silian_random);
                }
            }
        }
    }

    public static class SilverfishSpawnerStructure extends SpawnerStructure {
        public SilverfishSpawnerStructure(StructurePiece Silian_piece) {
            super(Silian_piece, new BlockPos(5, 3, 9), EntityType.SILVERFISH);
        }
    }

    public static class MagmaCubeSpawner extends SpawnerStructure {
        public MagmaCubeSpawner(StructurePiece Silian_piece) {
            super(Silian_piece, new BlockPos(11, 7, 19), EntityType.MAGMA_CUBE);
        }
    }
}
