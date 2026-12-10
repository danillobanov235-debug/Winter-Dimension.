package com.winterdimension;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class ElfVillageFeature extends Feature<NoneFeatureConfiguration> {

    private static final ResourceKey<net.minecraft.world.level.biome.Biome> FROZEN_FOREST =
            ResourceKey.create(
                    Registries.BIOME,
                    new ResourceLocation("winter_dimension", "frozen_forest")
            );

    public ElfVillageFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {

        WorldGenLevel world = context.level();
        BlockPos origin = context.origin();

        if (!world.getBiome(origin).is(FROZEN_FOREST)) {
            return false;
        }

        // Ограничиваем частоту: один возможный участок на 32x32 чанка.
        int chunkX = origin.getX() >> 4;
        int chunkZ = origin.getZ() >> 4;

        if (Math.floorMod(chunkX, 32) != 0 ||
            Math.floorMod(chunkZ, 32) != 0) {
            return false;
        }

        // Проверяем пространство для дерева.
        for (int y = 1; y <= 46; y++) {
            if (!world.isEmptyBlock(origin.above(y))) {
                return false;
            }
        }

        // Центральная снежная площадь.
        for (int x = -12; x <= 12; x++) {
            for (int z = -12; z <= 12; z++) {
                BlockPos pos = origin.offset(x, 0, z);

                if (world.isEmptyBlock(pos)) {
                    world.setBlock(
                            pos.below(),
                            Blocks.SNOW_BLOCK.defaultBlockState(),
                            2
                    );
                }
            }
        }

        // Ствол ёлки.
        for (int y = 0; y < 45; y++) {
            world.setBlock(
                    origin.above(y),
                    Blocks.SPRUCE_LOG.defaultBlockState(),
                    2
            );
        }

        // Ветви.
        for (int y = 5; y < 45; y += 3) {
            int radius = (45 - y) / 5 + 2;

            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {

                    if (Math.abs(x) + Math.abs(z) <= radius * 2) {
                        BlockPos leafPos = origin.offset(x, y, z);

                        BlockState leaves = Blocks.SPRUCE_LEAVES
                                .defaultBlockState()
                                .setValue(
                                        net.minecraft.world.level.block.LeavesBlock.PERSISTENT,
                                        true
                                );

                        world.setBlock(leafPos, leaves, 2);
                    }
                }
            }
        }

        // Звезда.
        world.setBlock(
                origin.above(45),
                Blocks.GLOWSTONE.defaultBlockState(),
                2
        );

        return true;
    }
}
