package com.winterdimension.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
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
                place(
                        world,
                        Blocks.SNOW_BLOCK.defaultBlockState(),
                        center.getX() + x,
                        center.getY(),
                        center.getZ() + z,
                        null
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
            buildHouse(
                    world,
                    center.getX() + positions[i][0],
                    center.getY(),
                    center.getZ() + positions[i][1],
                    i % 5,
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
        BlockState wall;
        BlockState roof;
        BlockState roofStairs;
        BlockState beam;
        BlockState floor;
        BlockState glass;
        BlockState fence;

        // Пять вариантов оформления домов.
        switch (houseType) {
            case 0:
                wall = Blocks.SPRUCE_PLANKS.defaultBlockState();
                roof = Blocks.PRISMARINE_BRICKS.defaultBlockState();
                roofStairs = Blocks.PRISMARINE_BRICK_STAIRS.defaultBlockState();
                beam = Blocks.DARK_OAK_LOG.defaultBlockState();
                floor = Blocks.SPRUCE_PLANKS.defaultBlockState();
                glass = Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState();
                fence = Blocks.SPRUCE_FENCE.defaultBlockState();
                break;

            case 1:
                wall = Blocks.BIRCH_PLANKS.defaultBlockState();
                roof = Blocks.WARPED_PLANKS.defaultBlockState();
                roofStairs = Blocks.WARPED_STAIRS.defaultBlockState();
                beam = Blocks.SPRUCE_LOG.defaultBlockState();
                floor = Blocks.BIRCH_PLANKS.defaultBlockState();
                glass = Blocks.CYAN_STAINED_GLASS_PANE.defaultBlockState();
                fence = Blocks.BIRCH_FENCE.defaultBlockState();
                break;

            case 2:
                wall = Blocks.OAK_PLANKS.defaultBlockState();
                roof = Blocks.PRISMARINE_BRICKS.defaultBlockState();
                roofStairs = Blocks.PRISMARINE_BRICK_STAIRS.defaultBlockState();
                beam = Blocks.DARK_OAK_LOG.defaultBlockState();
                floor = Blocks.OAK_PLANKS.defaultBlockState();
                glass = Blocks.YELLOW_STAINED_GLASS_PANE.defaultBlockState();
                fence = Blocks.OAK_FENCE.defaultBlockState();
                break;
                case 3:
                wall = Blocks.DARK_OAK_PLANKS.defaultBlockState();
                roof = Blocks.WARPED_PLANKS.defaultBlockState();
                roofStairs = Blocks.WARPED_STAIRS.defaultBlockState();
                beam = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
                floor = Blocks.SPRUCE_PLANKS.defaultBlockState();
                glass = Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState();
                fence = Blocks.DARK_OAK_FENCE.defaultBlockState();
                break;

            default:
                wall = Blocks.SPRUCE_PLANKS.defaultBlockState();
                roof = Blocks.PRISMARINE_BRICKS.defaultBlockState();
                roofStairs = Blocks.PRISMARINE_BRICK_STAIRS.defaultBlockState();
                beam = Blocks.SPRUCE_LOG.defaultBlockState();
                floor = Blocks.SPRUCE_PLANKS.defaultBlockState();
                glass = Blocks.MAGENTA_STAINED_GLASS_PANE.defaultBlockState();
                fence = Blocks.SPRUCE_FENCE.defaultBlockState();
                break;
        }

        // Пол.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                place(world, floor, x + dx, y, z + dz, chunkBox);
            }
        }

        // Стены.
        for (int dy = 1; dy <= 4; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {

                    boolean edge = dx == -4 || dx == 4
                            || dz == -4 || dz == 4;

                    if (!edge) {
                        continue;
                    }

                    // Дверной проём.
                    if (dz == -4 && dx == 0 && dy <= 2) {
                        continue;
                    }

                    // Передние окна.
                    if (dz == -4 && (dx == -2 || dx == 2)
                            && (dy == 2 || dy == 3)) {
                        place(world, glass, x + dx, y + dy, z + dz, chunkBox);
                        continue;
                    }

                    // Боковые окна.
                    if ((dx == -4 || dx == 4) && dz == 0
                            && (dy == 2 || dy == 3)) {
                        place(world, glass, x + dx, y + dy, z + dz, chunkBox);
                        continue;
                    }

                    place(world, wall, x + dx, y + dy, z + dz, chunkBox);
                }
            }
        }

        // Угловые балки.
        int[][] corners = {
                {-4, -4},
                {-4, 4},
                {4, -4},
                {4, 4}
        };

        for (int dy = 1; dy <= 5; dy++) {
            for (int[] corner : corners) {
                place(
                        world,
                        beam,
                        x + corner[0],
                        y + dy,
                        z + corner[1],
                        chunkBox
                );
            }
        }

        // Декоративные балки фасада.
        for (int dx : new int[]{-3, 3}) {
            for (int dy = 1; dy <= 4; dy++) {
                place(world, beam, x + dx, y + dy, z - 4, chunkBox);
            }
        }

        // Дверь.
        BlockState doorLower = Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);

        BlockState doorUpper = Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);

        place(world, doorLower, x, y + 1, z - 4, chunkBox);
        place(world, doorUpper, x, y + 2, z - 4, chunkBox);

        // Подоконники.
        for (int dx : new int[]{-2, 2}) {
            place(
                    world,
                    Blocks.SPRUCE_SLAB.defaultBlockState(),
                    x + dx,
                    y + 1,
                    z - 4,
                    chunkBox
            );
        }
        // Треугольные фронтоны.
        for (int level = 1; level <= 4; level++) {
            int halfWidth = 5 - level;

            for (int dx = -halfWidth; dx <= halfWidth; dx++) {
                place(
                        world,
                        wall,
                        x + dx,
                        y + 4 + level,
                        z - 4,
                        chunkBox
                );

                place(
                        world,
                        wall,
                        x + dx,
                        y + 4 + level,
                        z + 4,
                        chunkBox
                );
            }
        }

        // Декоративные балки фронтонов.
        for (int dz : new int[]{-4, 4}) {
            for (int level = 1; level <= 4; level++) {
                int dx = 5 - level;

                place(world, beam, x - dx, y + 4 + level, z + dz, chunkBox);
                place(world, beam, x + dx, y + 4 + level, z + dz, chunkBox);
            }
        }

        // Высокая двускатная бирюзовая крыша.
        for (int layer = 0; layer < 5; layer++) {
            int leftX = -5 + layer;
            int rightX = 5 - layer;
            int roofY = y + 5 + layer;

            BlockState leftStair = roofStairs
                    .setValue(StairBlock.FACING, Direction.EAST);

            BlockState rightStair = roofStairs
                    .setValue(StairBlock.FACING, Direction.WEST);

            for (int dz = -5; dz <= 5; dz++) {
                place(
                        world,
                        leftStair,
                        x + leftX,
                        roofY,
                        z + dz,
                        chunkBox
                );

                place(
                        world,
                        rightStair,
                        x + rightX,
                        roofY,
                        z + dz,
                        chunkBox
                );
            }
        }

        // Конёк крыши.
        for (int dz = -5; dz <= 5; dz++) {
            place(
                    world,
                    roof,
                    x,
                    y + 10,
                    z + dz,
                    chunkBox
            );
        }

        // Крыльцо.
        for (int dx = -2; dx <= 2; dx++) {
            place(
                    world,
                    floor,
                    x + dx,
                    y,
                    z - 5,
                    chunkBox
            );
        }

        // Ступеньки перед входом.
        for (int dx = -1; dx <= 1; dx++) {
            place(
                    world,
                    Blocks.SPRUCE_STAIRS.defaultBlockState()
                            .setValue(StairBlock.FACING, Direction.NORTH),
                    x + dx,
                    y,
                    z - 6,
                    chunkBox
            );
        }

        // Столбы крыльца.
        for (int dy = 1; dy <= 3; dy++) {
            place(world, beam, x - 2, y + dy, z - 5, chunkBox);
            place(world, beam, x + 2, y + dy, z - 5, chunkBox);
        }

        // Навес над крыльцом.
        for (int dx = -2; dx <= 2; dx++) {
            place(
                    world,
                    roof,
                    x + dx,
                    y + 4,
                    z - 5,
                    chunkBox
            );
        }

        // Фонари у входа.
        place(world, Blocks.LANTERN.defaultBlockState(), x - 2, y + 3, z - 5, chunkBox);
        place(world, Blocks.LANTERN.defaultBlockState(), x + 2, y + 3, z - 5, chunkBox);

        // Дымоход.
        for (int dy = 7; dy <= 10; dy++) {
            place(
                    world,
                    Blocks.STONE_BRICKS.defaultBlockState(),
                    x + 3,
                    y + dy,
                    z + 2,
                    chunkBox
            );
        }
        place(
                world,
                Blocks.CAMPFIRE.defaultBlockState(),
                x + 3,
                y + 11,
                z + 2,
                chunkBox
        );

        // Ковёр.
        BlockState carpet = houseType % 2 == 0
                ? Blocks.CYAN_CARPET.defaultBlockState()
                : Blocks.RED_CARPET.defaultBlockState();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                place(world, carpet, x + dx, y + 1, z + dz, chunkBox);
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
                fence,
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

        // Книжные полки.
        place(world, Blocks.BOOKSHELF.defaultBlockState(), x - 2, y + 1, z + 3, chunkBox);
        place(world, Blocks.BOOKSHELF.defaultBlockState(), x - 1, y + 1, z + 3, chunkBox);

        // Печь и рабочий стол.
        place(world, Blocks.FURNACE.defaultBlockState(), x + 3, y + 1, z - 2, chunkBox);
        place(world, Blocks.CRAFTING_TABLE.defaultBlockState(), x + 3, y + 1, z - 1, chunkBox);

        // Внутреннее освещение.
        place(world, Blocks.LANTERN.defaultBlockState(), x, y + 4, z, chunkBox);
        place(world, Blocks.LANTERN.defaultBlockState(), x - 3, y + 4, z + 2, chunkBox);

        // Дополнительное украшение фасада.
        place(world, Blocks.FLOWER_POT.defaultBlockState(), x - 2, y + 4, z - 4, chunkBox);
        place(world, Blocks.FLOWER_POT.defaultBlockState(), x + 2, y + 4, z - 4, chunkBox);
    }

    // Размещение блока с проверкой границ чанка.
    private static void place(
            WorldGenLevel world,
            BlockState state,
            int x,
            int y,
            int z,
            BoundingBox chunkBox
    ) {
        BlockPos pos = new BlockPos(x, y, z);

        if (chunkBox == null || chunkBox.isInside(pos)) {
            world.setBlock(pos, state, 2);
        }
    }
}
