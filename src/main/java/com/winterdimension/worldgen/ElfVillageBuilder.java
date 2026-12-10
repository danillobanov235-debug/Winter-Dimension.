package com.winterdimension.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class ElfVillageBuilder {

    private ElfVillageBuilder() {
    }
    public static void buildCentralPlaza(
        WorldGenLevel world,
        BlockPos center
) {
    for (int x = -6; x <= 6; x++) {
        for (int z = -6; z <= 6; z++) {
            BlockPos pos = center.offset(x, 0, z);
            world.setBlock(
                    pos,
                    Blocks.SNOW_BLOCK.defaultBlockState(),
                    2
            );
        }
    }
}

    public static void buildHouses(
            WorldGenLevel world,
            BlockPos center,
            BoundingBox chunkBox
    ) {

        int[][] positions = ElfVillageLayout.HOUSE_POSITIONS;

        for (int i = 0; i < positions.length; i++) {

            int x = center.getX() + positions[i][0];
            int z = center.getZ() + positions[i][1];

            buildHouse(
                    world,
                    x,
                    center.getY(),
                    z,
                    i,
                    chunkBox
            );
        }
    }

    private static void buildHouse(
            WorldGenLevel world,
            int x,
            int y,
            int z,
            int houseType,
            BoundingBox chunkBox
    ) {

        int width = 9;
        int height = 6;
        int depth = 9;

        BlockState wall = houseType % 3 == 0
                ? Blocks.SPRUCE_PLANKS.defaultBlockState()
                : Blocks.DARK_OAK_PLANKS.defaultBlockState();

        BlockState roof = houseType % 2 == 0
                ? Blocks.RED_WOOL.defaultBlockState()
                : Blocks.SPRUCE_PLANKS.defaultBlockState();

        // Пол.
        for (int dx = 0; dx < width; dx++) {
            for (int dz = 0; dz < depth; dz++) {
                place(
                        world,
                        Blocks.SPRUCE_PLANKS.defaultBlockState(),
                        x + dx - width / 2,
                        y,
                        z + dz - depth / 2,
                        chunkBox
                );
            }
        }

 // Стены.
for (int dy = 1; dy <= height; dy++) {
    for (int dx = 0; dx < width; dx++) {
        for (int dz = 0; dz < depth; dz++) {

            boolean edge = dx == 0 || dx == width - 1
                    || dz == 0 || dz == depth - 1;

            if (edge) {
                        place(
                                world,
                                wall,
                                x + dx - width / 2,
                                y + dy,
                                z + dz - depth / 2,
                                chunkBox
                        );
                    }
                }
            }
        }

        // Крыша.
        for (int layer = 0; layer < 4; layer++) {

            int min = layer;
            int max = width - 1 - layer;

            for (int dx = min; dx <= max; dx++) {
                for (int dz = min; dz <= max; dz++) {

                    if (dx == min || dx == max
                            || dz == min || dz == max) {

                        place(
                                world,
                                roof,
                                x + dx - width / 2,
                                y + height + 1 + layer,
                                z + dz - depth / 2,
                                chunkBox
                        );
                    }
                }
            }
        }
        
        // Дверной проём.
        place(
                world,
                Blocks.AIR.defaultBlockState(),
                x,
                y + 1,
                z - depth / 2,
                chunkBox
        );

        place(
                world,
                Blocks.AIR.defaultBlockState(),
                x,
                y + 2,
                z - depth / 2,
                chunkBox
        );

        // Окна.
        place(
                world,
                Blocks.GLASS_PANE.defaultBlockState(),
                x - 2,
                y + 3,
                z - depth / 2,
                chunkBox
        );
        place(
                world,
                Blocks.GLASS_PANE.defaultBlockState(),
                x + 2,
                y + 3,
                z - depth / 2,
                chunkBox
        );

        // Освещение внутри.
        place(
                world,
                Blocks.LANTERN.defaultBlockState(),
                x,
                y + 4,
                z,
                chunkBox
        );
    }

    private static void place(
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
