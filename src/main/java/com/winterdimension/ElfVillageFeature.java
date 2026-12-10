package com.winterdimension;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class ElfVillageFeature extends Feature<NoneFeatureConfiguration> {

    public ElfVillageFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(
            FeaturePlaceContext<NoneFeatureConfiguration> context) {

        WorldGenLevel world = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        // Проверяем, что генерация происходит в Frozen Forest
        if (!world.getBiome(origin).is(
                net.minecraft.resources.ResourceKey.create(
                        net.minecraft.core.registries.Registries.BIOME,
                        new net.minecraft.resources.ResourceLocation(
                                "winter_dimension",
                                "frozen_forest"
                        )
                ))) {
            return false;
        }

        // Создаём центральную снежную площадь
        for (int x = -12; x <= 12; x++) {
            for (int z = -12; z <= 12; z++) {
                BlockPos pos = origin.offset(x, 0, z);

                if (world.isEmptyBlock(pos)) {
                    world.setBlock(pos.below(), Blocks.SNOW_BLOCK.defaultBlockState(), 2);
                }
            }
        }

        // Создаём огромную новогоднюю ёлку
        int height = 45;

        for (int y = 0; y < height; y++) {
            world.setBlock(
                    origin.above(y),
                    Blocks.SPRUCE_LOG.defaultBlockState(),
                    2
            );
        }

        // Слои ветвей
        for (int y = 5; y < height; y += 3) {

            int radius = (height - y) / 5 + 2;

            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {

                    if (Math.abs(x) + Math.abs(z) <= radius * 2) {

                        BlockPos leafPos = origin.offset(x, y, z);

                        world.setBlock(
                                leafPos,
                                Blocks.SPRUCE_LEAVES.defaultBlockState(),
                                2
                        );
                    }
                }
            }
        }

        // Звезда на вершине
        world.setBlock(
                origin.above(height),
                Blocks.GLOWSTONE.defaultBlockState(),
                2
        );

        return true;
    }
}
