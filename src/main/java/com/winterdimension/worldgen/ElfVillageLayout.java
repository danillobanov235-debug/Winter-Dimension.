package com.winterdimension.worldgen;

public class ElfVillageLayout {

    private ElfVillageLayout() {
    }

    // Координаты домов относительно центральной ёлки.
    public static final int[][] HOUSE_POSITIONS = {
            {-24, -24},
            {-8, -28},
            {8, -28},
            {24, -24},

            {-28, -8},
            {28, -8},

            {-28, 8},
            {28, 8},

            {-24, 24},
            {-8, 28},
            {8, 28},
            {24, 24},

            {-44, -16},
            {44, -16},
            {-44, 16},
            {44, 16}
    };

    public static final int VILLAGE_RADIUS = 50;
}
