package com.winterdimension.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class ElfVillagePiece extends StructurePiece {

    private static final int RADIUS = 50;

    public ElfVillagePiece(BlockPos center) {
        super(
                ModStructures.ELF_VILLAGE_PIECE.get(),
                0,
                new BoundingBox(
                        center.getX() - RADIUS,
                        center.getY(),
                        center.getZ() - RADIUS,
                        center.getX() + RADIUS,
                        center.getY() + 47,
                        center.getZ() + RADIUS
                )
        );
    }

    public ElfVillagePiece(CompoundTag tag) {
        super(ModStructures.ELF_VILLAGE_PIECE.get(), tag);
    }

    @Override
    protected void addAdditionalSaveData(
            StructurePieceSerializationContext context,
            CompoundTag tag
    ) {
        // Дополнительные данные пока не нужны.
    }

    @Override
    public void postProcess(
            WorldGenLevel world,
            StructureManager structureManager,
            ChunkGenerator generator,
            RandomSource random,
            BoundingBox chunkBox,
            ChunkPos chunkPos,
            BlockPos referencePos
    ) {

        int centerX = this.boundingBox.minX() + RADIUS;
        int centerY = this.boundingBox.minY();
        int centerZ = this.boundingBox.minZ() + RADIUS;

        // Центральная снежная площадь.
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                place(
                        world,
                        Blocks.SNOW_BLOCK.defaultBlockState(),
                        centerX + x,
                        centerY,
                        centerZ + z,
                        chunkBox
                );
            }
        }

        // Ствол ёлки.
        for (int y = 1; y <= 45; y++) {
            place(
                    world,
                    Blocks.SPRUCE_LOG.defaultBlockState(),
                    centerX,
                    centerY + y,
                    centerZ,
                    chunkBox
            );
        }

        // Листва.
        BlockState leaves = Blocks.SPRUCE_LEAVES
                .defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, true);

        for (int y = 4; y <= 43; y += 2) {
            int radius = Math.max(1, (45 - y) / 6 + 1);

            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (Math.abs(x) + Math.abs(z) <= radius * 2) {
                        place(
                                world,
                                leaves,
                                centerX + x,
                                centerY + y,
                                centerZ + z,
                                chunkBox
                        );
                    }
                }
            }
        }

        // Светящаяся верхушка.
        place(
                world,
                Blocks.GLOWSTONE.defaultBlockState(),
                centerX,
                centerY + 46,
                centerZ,
                chunkBox
        );

        // Четыре фонаря.
        int[][] lanternPositions = {
                {-5, -5},
                {-5, 5},
                {5, -5},
                {5, 5}
        };
        for (int[] position : lanternPositions) {
            place(
                    world,
                    Blocks.LANTERN.defaultBlockState(),
                    centerX + position[0],
                    centerY + 1,
                    centerZ + position[1],
                    chunkBox
            );
        }

        // Строительство 16 домов эльфийской деревни.
        ElfVillageBuilder.buildHouses(
                world,
                new BlockPos(centerX, centerY, centerZ),
                chunkBox
        );
    }

    private void place(
            WorldGenLevel world,
            BlockState state,
            int x,
            int y,
            int z,
            BoundingBox chunkBox
    ) {
        BlockPos pos = new BlockPos(x, y, z);

        if (chunkBox.isInside(pos)) {
            world.setBlock(pos, state, 2);
        }
    }
}
