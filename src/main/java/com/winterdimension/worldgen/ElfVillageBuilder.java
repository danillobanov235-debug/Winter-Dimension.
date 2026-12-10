package com.winterdimension.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class ElfVillageBuilder {

    private ElfVillageBuilder() {
    }

    public static void buildCentralPlaza(WorldGenLevel world, BlockPos center) {
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                place(world, Blocks.SNOW_BLOCK.defaultBlockState(),
                        center.getX() + x, center.getY(),
                        center.getZ() + z, null);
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
            int x = positions[i][0];
            int z = positions[i][1];

            int houseX = center.getX() + x;
            int houseY = center.getY();
            int houseZ = center.getZ() + z;

            Rotation rotation = getHouseRotation(x, z);

            int houseType = i % 5;

            buildHouse(
                    world,
                    houseX,
                    houseY,
                    houseZ,
                    houseType,
                    rotation,
                    chunkBox
            );

            if (houseType == 1) {
                buildTowerHouse(
                        world,
                        houseX,
                        houseY,
                        houseZ,
                        rotation,
                        chunkBox
                );
            }
        }
    }

    // Поворачиваем фасад к центральной площади.
    private static Rotation getHouseRotation(int x, int z) {
        if (Math.abs(x) > Math.abs(z)) {
            return x > 0
                    ? Rotation.COUNTERCLOCKWISE_90
                    : Rotation.CLOCKWISE_90;
        }

        return z > 0
                ? Rotation.CLOCKWISE_180
                : Rotation.NONE;
    }

    private static void buildHouse(
            WorldGenLevel world,
            int x,
            int y,
            int z,
            int type,
            Rotation rotation,
            BoundingBox chunkBox
    ) {
        BlockState wall;
        BlockState roof;
        BlockState roofStairs;
        BlockState beam;
        BlockState floor;
        BlockState glass;

        switch (type) {
            case 0:
                wall = Blocks.SPRUCE_PLANKS.defaultBlockState();
                roof = Blocks.PRISMARINE_BRICKS.defaultBlockState();
                roofStairs = Blocks.PRISMARINE_BRICK_STAIRS.defaultBlockState();
                beam = Blocks.DARK_OAK_LOG.defaultBlockState();
                floor = Blocks.SPRUCE_PLANKS.defaultBlockState();
                glass = Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState();
                break;

            case 1:
                wall = Blocks.BIRCH_PLANKS.defaultBlockState();
                roof = Blocks.WARPED_PLANKS.defaultBlockState();
                roofStairs = Blocks.WARPED_STAIRS.defaultBlockState();
                beam = Blocks.SPRUCE_LOG.defaultBlockState();
                floor = Blocks.BIRCH_PLANKS.defaultBlockState();
                glass = Blocks.CYAN_STAINED_GLASS_PANE.defaultBlockState();
                break;
                case 2:
                wall = Blocks.OAK_PLANKS.defaultBlockState();
                roof = Blocks.PRISMARINE_BRICKS.defaultBlockState();
                roofStairs = Blocks.PRISMARINE_BRICK_STAIRS.defaultBlockState();
                beam = Blocks.DARK_OAK_LOG.defaultBlockState();
                floor = Blocks.OAK_PLANKS.defaultBlockState();
                glass = Blocks.YELLOW_STAINED_GLASS_PANE.defaultBlockState();
                break;

            case 3:
                wall = Blocks.DARK_OAK_PLANKS.defaultBlockState();
                roof = Blocks.WARPED_PLANKS.defaultBlockState();
                roofStairs = Blocks.WARPED_STAIRS.defaultBlockState();
                beam = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
                floor = Blocks.SPRUCE_PLANKS.defaultBlockState();
                glass = Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState();
                break;

            default:
                wall = Blocks.SPRUCE_PLANKS.defaultBlockState();
                roof = Blocks.PRISMARINE_BRICKS.defaultBlockState();
                roofStairs = Blocks.PRISMARINE_BRICK_STAIRS.defaultBlockState();
                beam = Blocks.SPRUCE_LOG.defaultBlockState();
                floor = Blocks.SPRUCE_PLANKS.defaultBlockState();
                glass = Blocks.MAGENTA_STAINED_GLASS_PANE.defaultBlockState();
                break;
        }

        // Пол.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                put(world, floor, x, y, z, dx, 0, dz, rotation, chunkBox);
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

                    // Дверь спереди.
                    if (dz == -4 && dx == 0 && dy <= 2) {
                        continue;
                    }

                    // Проход в башню.
                    if (type == 1 && dx == 4 && dz == 1 && dy <= 2) {
                        continue;
                    }

                    // Передние окна.
                    if (dz == -4
                            && (dx == -2 || dx == 2)
                            && (dy == 2 || dy == 3)) {
                        put(world, glass, x, y, z,
                                dx, dy, dz, rotation, chunkBox);
                        continue;
                    }

                    // Боковые окна.
                    if ((dx == -4 || dx == 4)
                            && dz == 0
                            && (dy == 2 || dy == 3)) {
                        put(world, glass, x, y, z,
                                dx, dy, dz, rotation, chunkBox);
                        continue;
                    }

                    put(world, wall, x, y, z,
                            dx, dy, dz, rotation, chunkBox);
                }
            }
        }

        // Угловые балки.
        int[][] corners = {
                {-4, -4}, {-4, 4}, {4, -4}, {4, 4}
        };

        for (int dy = 1; dy <= 5; dy++) {
            for (int[] corner : corners) {
                put(world, beam, x, y, z,
                        corner[0], dy, corner[1], rotation, chunkBox);
            }
        }

        // Фасадные балки.
        for (int dx : new int[]{-3, 3}) {
            for (int dy = 1; dy <= 4; dy++) {
                put(world, beam, x, y, z,
                        dx, dy, -4, rotation, chunkBox);
            }
        }

        // Дверь.
        BlockState doorLower = Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
        BlockState doorUpper = Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);

        put(world, doorLower, x, y, z,
                0, 1, -4, rotation, chunkBox);
        put(world, doorUpper, x, y, z,
                0, 2, -4, rotation, chunkBox);

        // Подоконники.
        for (int dx : new int[]{-2, 2}) {
            put(world, Blocks.SPRUCE_SLAB.defaultBlockState(),
                    x, y, z, dx, 1, -4, rotation, chunkBox);
        }

        // Фронтоны.
        for (int level = 1; level <= 4; level++) {
            int halfWidth = 5 - level;

            for (int dx = -halfWidth; dx <= halfWidth; dx++) {
                put(world, wall, x, y, z,
                        dx, 4 + level, -4, rotation, chunkBox);

                put(world, wall, x, y, z,
                        dx, 4 + level, 4, rotation, chunkBox);
            }
        }

        // Балки фронтонов.
        for (int dz : new int[]{-4, 4}) {
            for (int level = 1; level <= 4; level++) {
                int dx = 5 - level;

                put(world, beam, x, y, z,
                        -dx, 4 + level, dz, rotation, chunkBox);

                put(world, beam, x, y, z,
                        dx, 4 + level, dz, rotation, chunkBox);
            }
        }

        // Разные варианты крыш.
        if (type == 2) {
            // Высокая ступенчатая крыша.
            for (int layer = 0; layer < 5; layer++) {
                int radius = 5 - layer;

                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        put(world, roof, x, y, z,
                                dx, 5 + layer, dz, rotation, chunkBox);
                    }
                }
            }
        } else {
            // Двускатная крыша.
            for (int layer = 0; layer < 5; layer++) {
                int leftX = -5 + layer;
                int rightX = 5 - layer;
                int roofY = 5 + layer;

                BlockState leftStair = roofStairs
                        .setValue(StairBlock.FACING, Direction.EAST);

                BlockState rightStair = roofStairs
                        .setValue(StairBlock.FACING, Direction.WEST);

                for (int dz = -5; dz <= 5; dz++) {
                    put(world, leftStair, x, y, z,
                            leftX, roofY, dz, rotation, chunkBox);

                    put(world, rightStair, x, y, z,
                            rightX, roofY, dz, rotation, chunkBox);
                }
            }

            for (int dz = -5; dz <= 5; dz++) {
                put(world, roof, x, y, z,
                        0, 10, dz, rotation, chunkBox);
            }
        }

        // Дополнительная мансарда у четвёртого типа.
        if (type == 3) {
            for (int dx = -2; dx <= 2; dx++) {
                put(world, wall, x, y, z,
                        dx, 6, 0, rotation, chunkBox);
                put(world, wall, x, y, z,
                        dx, 7, 0, rotation, chunkBox);
            }

            for (int dx = -2; dx <= 2; dx++) {
                put(world, roof, x, y, z,
                        dx, 8, 0, rotation, chunkBox);
            }
        }

        // Крыльцо.
        for (int dx = -2; dx <= 2; dx++) {
            put(world, floor, x, y, z,
                    dx, 0, -5, rotation, chunkBox);
        }

        // Ступеньки.
        BlockState stairs = Blocks.SPRUCE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.NORTH);

        for (int dx = -1; dx <= 1; dx++) {
            put(world, stairs, x, y, z,
                    dx, 0, -6, rotation, chunkBox);
        }

        // Столбы крыльца.
        for (int dy = 1; dy <= 3; dy++) {
            put(world, beam, x, y, z,
                    -2, dy, -5, rotation, chunkBox);
            put(world, beam, x, y, z,
                    2, dy, -5, rotation, chunkBox);
        }
        // Навес.
        for (int dx = -2; dx <= 2; dx++) {
            put(world, roof, x, y, z,
                    dx, 4, -5, rotation, chunkBox);
        }

        // Фонари.
        put(world, Blocks.LANTERN.defaultBlockState(),
                x, y, z, -2, 3, -5, rotation, chunkBox);
        put(world, Blocks.LANTERN.defaultBlockState(),
                x, y, z, 2, 3, -5, rotation, chunkBox);

        // Дымоход.
        for (int dy = 7; dy <= 10; dy++) {
            put(world, Blocks.STONE_BRICKS.defaultBlockState(),
                    x, y, z, 3, dy, 2, rotation, chunkBox);
        }

        put(world, Blocks.CAMPFIRE.defaultBlockState(),
                x, y, z, 3, 11, 2, rotation, chunkBox);

        // Интерьер. Центральный проход оставляем свободным.
        BlockState carpet = type % 2 == 0
                ? Blocks.CYAN_CARPET.defaultBlockState()
                : Blocks.RED_CARPET.defaultBlockState();

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = 2; dz <= 3; dz++) {
                put(world, carpet, x, y, z,
                        dx, 1, dz, rotation, chunkBox);
            }
        }

        // Кровать.
        BlockState bedFoot = Blocks.RED_BED.defaultBlockState()
                .setValue(BedBlock.FACING, Direction.NORTH)
                .setValue(BedBlock.PART, BedPart.FOOT);

        BlockState bedHead = Blocks.RED_BED.defaultBlockState()
                .setValue(BedBlock.FACING, Direction.NORTH)
                .setValue(BedBlock.PART, BedPart.HEAD);

        put(world, bedFoot, x, y, z,
                -2, 1, 2, rotation, chunkBox);

        put(world, bedHead, x, y, z,
                -2, 1, 1, rotation, chunkBox);

        // Стол и стулья.
        put(world, Blocks.SPRUCE_FENCE.defaultBlockState(),
                x, y, z, 2, 1, 2, rotation, chunkBox);

        put(world, Blocks.SPRUCE_PRESSURE_PLATE.defaultBlockState(),
                x, y, z, 2, 2, 2, rotation, chunkBox);

        put(world, stairs, x, y, z,
                1, 1, 2, rotation, chunkBox);

        put(world, stairs.setValue(StairBlock.FACING, Direction.SOUTH),
                x, y, z, 3, 1, 2, rotation, chunkBox);

        // Полки.
        put(world, Blocks.BOOKSHELF.defaultBlockState(),
                x, y, z, -2, 1, 3, rotation, chunkBox);

        put(world, Blocks.BOOKSHELF.defaultBlockState(),
                x, y, z, -1, 1, 3, rotation, chunkBox);

        // Печь и верстак.
        put(world, Blocks.FURNACE.defaultBlockState(),
                x, y, z, 3, 1, -2, rotation, chunkBox);

        put(world, Blocks.CRAFTING_TABLE.defaultBlockState(),
                x, y, z, 3, 1, -1, rotation, chunkBox);

        // Освещение.
        put(world, Blocks.LANTERN.defaultBlockState(),
                x, y, z, 0, 4, 0, rotation, chunkBox);

        put(world, Blocks.LANTERN.defaultBlockState(),
                x, y, z, -3, 4, 2, rotation, chunkBox);

        // Украшения.
        put(world, Blocks.FLOWER_POT.defaultBlockState(),
                x, y, z, -2, 4, -4, rotation, chunkBox);

        put(world, Blocks.FLOWER_POT.defaultBlockState(),
                x, y, z, 2, 4, -4, rotation, chunkBox);
    }

    // Башенный дом.
    private static void buildTowerHouse(
            WorldGenLevel world,
            int x,
            int y,
            int z,
            Rotation rotation,
            BoundingBox chunkBox
    ) {
        // Башня соединена с правой стеной дома.
        int tx = 6;
        int tz = 1;

        BlockState towerWall = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState towerBeam = Blocks.DARK_OAK_LOG.defaultBlockState();

        // Основание.
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                    continue;
                }

                put(world, Blocks.STONE_BRICKS.defaultBlockState(),
                        x, y, z, tx + dx, 0, tz + dz, rotation, chunkBox);
            }
        }
      // Стены восьмиугольной башни.
        for (int dy = 1; dy <= 7; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {

                    boolean edge = Math.abs(dx) == 2
                            || Math.abs(dz) == 2;

                    boolean corner = Math.abs(dx) == 2
                            && Math.abs(dz) == 2;

                    if (!edge || corner) {
                        continue;
                    }

                    // Дверной проход в дом.
                    if (dx == -2 && dz == 0 && dy <= 2) {
                        continue;
                    }

                    // Окно башни.
                    if (dx == 0 && dz == -2
                            && (dy == 3 || dy == 4)) {
                        put(world,
                                Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState(),
                                x, y, z,
                                tx + dx, dy, tz + dz,
                                rotation, chunkBox);
                        continue;
                    }

                    put(world, towerBeam,
                            x, y, z,
                            tx + dx, dy, tz + dz,
                            rotation, chunkBox);
                }
            }
        }

        // Второе окно.
        for (int dy = 3; dy <= 4; dy++) {
            put(world,
                    Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState(),
                    x, y, z, tx, dy, tz + 2, rotation, chunkBox);
        }

        // Остроконечная ступенчатая крыша.
        for (int layer = 0; layer < 3; layer++) {
            int radius = 2 - layer;

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    put(world, Blocks.PRISMARINE_BRICKS.defaultBlockState(),
                            x, y, z,
                            tx + dx, 8 + layer, tz + dz,
                            rotation, chunkBox);
                }
            }
        }

        put(world, Blocks.PRISMARINE_BRICKS.defaultBlockState(),
                x, y, z, tx, 11, tz, rotation, chunkBox);

        put(world, Blocks.PRISMARINE_BRICKS.defaultBlockState(),
                x, y, z, tx, 12, tz, rotation, chunkBox);

        // Балкон перед башней.
        for (int dx = -2; dx <= 2; dx++) {
            put(world, Blocks.SPRUCE_SLAB.defaultBlockState(),
                    x, y, z,
                    tx + dx, 1, tz - 3, rotation, chunkBox);
        }

        put(world, Blocks.SPRUCE_FENCE.defaultBlockState(),
                x, y, z, tx - 2, 2, tz - 3, rotation, chunkBox);

        put(world, Blocks.SPRUCE_FENCE.defaultBlockState(),
                x, y, z, tx + 2, 2, tz - 3, rotation, chunkBox);

        // Фонарь.
        put(world, Blocks.LANTERN.defaultBlockState(),
                x, y, z, tx, 6, tz, rotation, chunkBox);
    }

    // Преобразование локальных координат и поворот блоков.
    private static void put(
            WorldGenLevel world,
            BlockState state,
            int centerX,
            int centerY,
            int centerZ,
            int dx,
            int dy,
            int dz,
            Rotation rotation,
            BoundingBox chunkBox
    ) {
        int rotatedX = dx;
        int rotatedZ = dz;

        switch (rotation) {
            case CLOCKWISE_90:
                rotatedX = -dz;
                rotatedZ = dx;
                break;

            case CLOCKWISE_180:
                rotatedX = -dx;
                rotatedZ = -dz;
                break;

            case COUNTERCLOCKWISE_90:
                rotatedX = dz;
                rotatedZ = -dx;
                break;

            default:
                break;
        }

        BlockState rotatedState = state.rotate(rotation);

        place(world, rotatedState,
                centerX + rotatedX,
                centerY + dy,
                centerZ + rotatedZ,
                chunkBox);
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
