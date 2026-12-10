package com.winterdimension.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class ElfVillageFeature extends Feature<NoneFeatureConfiguration> {

    private static final ResourceKey<Biome> FROZEN_FOREST =
            ResourceKey.create(
                    Registries.BIOME,
                    new ResourceLocation("winter_dimension", "frozen_forest")
            );

    public ElfVillageFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(
            FeaturePlaceContext<NoneFeatureConfiguration> context
    ) {
        WorldGenLevel world = context.level();
        BlockPos origin = context.origin();

        if (!world.getBiome(origin).is(FROZEN_FOREST)) {
            return false;
        }

        // Находим центр текущего чанка.
        int centerX = (origin.getX() & ~15) + 8;
        int centerZ = (origin.getZ() & ~15) + 8;

        BlockPos center = new BlockPos(
                centerX,
                origin.getY(),
                centerZ
        );

        // Проверяем биом в центре.
        if (!world.getBiome(center).is(FROZEN_FOREST)) {
            return false;
        }

        // Находим поверхность.
        int surfaceY = world.getHeight(
                Heightmap.Types.WORLD_SURFACE_WG,
                centerX,
                centerZ
        );

        BlockPos base = new BlockPos(
                centerX,
                surfaceY,
                centerZ
        );

        // Проверяем место для ёлки.
        for (int y = 1; y <= 47; y++) {
            if (!world.isEmptyBlock(base.above(y))) {
                return false;
            }
        }

        ElfVillageBuilder.buildCentralPlaza(world, base);

        return true;
    }
}
