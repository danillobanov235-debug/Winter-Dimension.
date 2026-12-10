package com.winterdimension.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

public class ElfVillageBuilder {

    private ElfVillageBuilder() {
    }

    public static void buildCentralPlaza(
            WorldGenLevel world,
            BlockPos base
    ) {

        // Центральная снежная площадь 13x13 блоков.
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {

                BlockPos pos = base.offset(x, 0, z);

                world.setBlock(
                        pos,
                        Blocks.SNOW_BLOCK.defaultBlockState(),
                        2
                );
            }
        }

        // Создаём ствол огромной ёлки.
        for (int y = 1; y <= 45; y++) {

            world.setBlock(
                    base.above(y),
                    Blocks.SPRUCE_LOG.defaultBlockState(),
                    2
            );
        }

        // Создаём пушистые ветви.
        BlockState leaves = Blocks.SPRUCE_LEAVES
                .defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, true);

        for (int y = 4; y <= 43; y += 2) {

            int radius = Math.max(1, (45 - y) / 6 + 1);

            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {

                    if (Math.abs(x) + Math.abs(z) <= radius * 2) {

                        BlockPos leafPos = base.offset(x, y, z);

                        world.setBlock(
                                leafPos,
                                leaves,
                                2
                        );
                    }
                }
            }
        }

        // Украшаем вершину ёлки.
        world.setBlock(
                base.above(46),
                Blocks.GLOWSTONE.defaultBlockState(),
                2
        );

        // Четыре фонаря по углам площади.
        int[][] lanternPositions = {
                {-5, -5},
                {-5, 5},
                {5, -5},
                {5, 5}
        };

        for (int[] position : lanternPositions) {

            BlockPos lanternPos = base.offset(
                    position[0],
                    1,
                    position[1]
            );

            world.setBlock(
                    lanternPos,
                    Blocks.LANTERN.defaultBlockState(),
                    2
            );
        }
    }
}
