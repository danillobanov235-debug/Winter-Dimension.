package com.winterdimension.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class ElfVillageBuilder {

    private ElfVillageBuilder() {
    }

    // Центральная снежная площадь.
    public static void buildCentralPlaza(
            WorldGenLevel world,
            BlockPos center
    ) {
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                world.setBlock(
                        center.offset(x, 0, z),
                        Blocks.SNOW_BLOCK.defaultBlockState(),
                        2
                );
            }
        }
    }

    // Строительство всех 16 домов.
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
        int height = 5;
        int depth = 9;

        // Разные материалы для разных домов.
        BlockState wall;

        switch (houseType % 4) {
            case 0:
                wall = Blocks.SPRUCE_PLANKS.defaultBlockState();
                break;
            case 1:
                wall = Blocks.DARK_OAK_PLANKS.defaultBlockState();
                break;
            case 2:
                wall = Blocks.BIRCH_PLANKS.defaultBlockState();
                break;
            default:
                wall = Blocks.OAK_PLANKS.defaultBlockState();
                break;
        }

        // Разные крыши.
        BlockState roof;

        switch (houseType % 4) {
            case 0:
                roof = Blocks.SPRUCE_PLANKS.defaultBlockState();
                break;
            case 1:
                roof = Blocks.DARK_OAK_PLANKS.defaultBlockState();
                break;
            case 2:
                roof = Blocks.BRICKS.defaultBlockState();
                break;
            default:
                roof = Blocks.RED_NETHER_BRICKS.defaultBlockState();
                break;
        }

        BlockState roofStairs;

        switch (houseType % 4) {
            case 0:
                roofStairs = Blocks.SPRUCE_STAIRS.defaultBlockState();
                break;
            case 1:
                roofStairs = Blocks.DARK_OAK_STAIRS.defaultBlockState();
                break;
            case 2:
                roofStairs = Blocks.BRICK_STAIRS.defaultBlockState();
                break;
            default:
                roofStairs = Blocks.RED_NETHER_BRICK_STAIRS.defaultBlockState();
                break;
        }

        // Пол.
        for (int dx = 0; dx < width; dx++) {
            for (int dz = 0; dz < depth; dz++) {
                place(
                        world,
                        Blocks.SPRUCE_PLANKS.defaultBlockState(),
                        x + dx - 4,
                        y,
                        z + dz - 4,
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
                                x + dx - 4,
                                y + dy,
                                z + dz - 4,
                                chunkBox
                        );
                    }
                }
            }
        }

        // Угловые деревянные балки.
        for (int dy = 1; dy <= height; dy++) {
            int[][] corners = {
                    {-4, -4},
                    {-4, 4},
                    {4, -4},
                    {4, 4}
            };

            for (int[] corner : corners) {
                place(
                        world,
                        Blocks.SPRUCE_LOG.defaultBlockState(),
                        x + corner[0],
                        y + dy,
                        z + corner[1],
                        chunkBox
                );
            }
        }

        // Дверной проём.
        place(
                world,
                Blocks.AIR.defaultBlockState(),
                x,
                y + 1,
                z - 4,
                chunkBox
        );

        place(
                world,
                Blocks.AIR.defaultBlockState(),
                x,
                y + 2,
                z - 4,
                chunkBox
        );

        // Настоящая деревянная дверь.
        BlockState doorLower = Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);

        BlockState doorUpper = Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);

        place(world, doorLower, x, y + 1, z - 4, chunkBox);
        place(world, doorUpper, x, y + 2, z - 4, chunkBox);

        // Передние окна.
        place(
                world,
                Blocks.GLASS_PANE.defaultBlockState(),
                x - 2,
                y + 3,
                z - 4,
                chunkBox
        );

        place(
                world,
                Blocks.GLASS_PANE.defaultBlockState(),
                x + 2,
                y + 3,
                z - 4,
                chunkBox
        );

        // Боковые окна.
        place(
                world,
                Blocks.GLASS_PANE.defaultBlockState(),
                x - 4,
                y + 3,
                z,
                chunkBox
        );

        place(
                world,
                Blocks.GLASS_PANE.defaultBlockState(),
                x + 4,
                y + 3,
                z,
                chunkBox
        );

        // Многоуровневая крыша.
        for (int layer = 0; layer < 4; layer++) {

            int min = -4 + layer;
            int max = 4 - layer;

            for (int dx = min; dx <= max; dx++) {
                for (int dz = min; dz <= max; dz++) {

                    int roofY = y + height + 1 + layer;

                    place(
                            world,
                            roof,
                            x + dx,
                            roofY,
                            z + dz,
                            chunkBox
                    );

                    boolean edge = dx == min || dx == max
                            || dz == min || dz == max;

                    if (edge) {
                        Direction facing;
                        if (dz == min) {
                            facing = Direction.NORTH;
                        } else if (dz == max) {
                            facing = Direction.SOUTH;
                        } else if (dx == min) {
                            facing = Direction.WEST;
                        } else {
                            facing = Direction.EAST;
                        }

                        BlockState stair = roofStairs
                                .setValue(StairBlock.FACING, facing);

                        place(
                                world,
                                stair,
                                x + dx,
                                roofY,
                                z + dz,
                                chunkBox
                        );
                    }
                }
            }
        }

        // Дымоход.
        for (int dy = 5; dy <= 8; dy++) {
            place(
                    world,
                    Blocks.STONE_BRICKS.defaultBlockState(),
                    x + 3,
                    y + dy,
                    z + 3,
                    chunkBox
            );
        }

        place(
                world,
                Blocks.CAMPFIRE.defaultBlockState(),
                x + 3,
                y + 9,
                z + 3,
                chunkBox
        );

        // Ковёр внутри дома.
        BlockState carpet = houseType % 2 == 0
                ? Blocks.RED_CARPET.defaultBlockState()
                : Blocks.GREEN_CARPET.defaultBlockState();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                place(
                        world,
                        carpet,
                        x + dx,
                        y + 1,
                        z + dz,
                        chunkBox
                );
            }
        }

        // Кровать.
        BlockState bedFoot = Blocks.RED_BED.defaultBlockState()
                .setValue(BedBlock.FACING, Direction.NORTH)
                .setValue(BedBlock.PART, BedPart.FOOT);

        BlockState bedHead = Blocks.RED_BED.defaultBlockState()
                .setValue(BedBlock.FACING, Direction.NORTH)
                .setValue(BedBlock.PART, BedPart.HEAD);

        place(world, bedFoot, x - 2, y + 1, z + 2, chunkBox);
        place(world, bedHead, x - 2, y + 1, z + 1, chunkBox);

        // Стол.
        place(
                world,
                Blocks.SPRUCE_FENCE.defaultBlockState(),
                x + 2,
                y + 1,
                z + 1,
                chunkBox
        );

        place(
                world,
                Blocks.SPRUCE_PRESSURE_PLATE.defaultBlockState(),
                x + 2,
                y + 2,
                z + 1,
                chunkBox
        );

        // Стулья.
        place(
                world,
                Blocks.SPRUCE_STAIRS.defaultBlockState()
                        .setValue(StairBlock.FACING, Direction.NORTH),
                x + 1,
                y + 1,
                z + 1,
                chunkBox
        );

        place(
                world,
                Blocks.SPRUCE_STAIRS.defaultBlockState()
                        .setValue(StairBlock.FACING, Direction.SOUTH),
                x + 3,
                y + 1,
                z + 1,
                chunkBox
        );

        // Книжная полка.
        place(
                world,
                Blocks.BOOKSHELF.defaultBlockState(),
                x - 2,
                y + 1,
                z + 3,
                chunkBox
        );

        place(
                world,
                Blocks.BOOKSHELF.defaultBlockState(),
                x - 1,
                y + 1,
                z + 3,
                chunkBox
        );

        // Печь.
        place(
                world,
                Blocks.FURNACE.defaultBlockState(),
                x + 3,
                y + 1,
                z - 2,
                chunkBox
        );
        // Рабочий стол.
        place(
                world,
                Blocks.CRAFTING_TABLE.defaultBlockState(),
                x + 3,
                y + 1,
                z - 1,
                chunkBox
        );

        // Освещение.
        place(
                world,
                Blocks.LANTERN.defaultBlockState(),
                x,
                y + 4,
                z,
                chunkBox
        );

        place(
                world,
                Blocks.LANTERN.defaultBlockState(),
                x - 3,
                y + 4,
                z + 2,
                chunkBox
        );
    }

    // Размещение блока только в текущем обрабатываемом чанке.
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
