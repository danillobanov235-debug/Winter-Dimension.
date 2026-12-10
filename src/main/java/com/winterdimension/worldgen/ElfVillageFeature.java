package com.winterdimension.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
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
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {

        WorldGenLevel world = context.level();
        BlockPos origin = context.origin();

        // Проверяем биом.
        if (!world.getBiome(origin).is(FROZEN_FOREST)) {
            return false;
        }

        int chunkX = origin.getX() >> 4;
        int chunkZ = origin.getZ() >> 4;

        // Редкая генерация: одна возможная точка на сетке 32x32 чанка.
        if (Math.floorMod(chunkX, 32) != 0 ||
            Math.floorMod(chunkZ, 32) != 0) {
            return false;
        }

        // Центр деревни.
        int centerX = (chunkX << 4) + 8;
        int centerZ = (chunkZ << 4) + 8;

        BlockPos centerCheck = new BlockPos(
                centerX,
                origin.getY(),
                centerZ
        );

        if (!world.getBiome(centerCheck).is(FROZEN_FOREST)) {
            return false;
        }

        // Определяем высоту поверхности.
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

        // Проверяем землю.
        BlockPos ground = base.below();

        if (world.getBlockState(ground).is(Blocks.SNOW)) {
            ground = ground.below();
        }

        boolean suitableGround =
                world.getBlockState(ground).is(Blocks.GRASS_BLOCK) ||
                world.getBlockState(ground).is(Blocks.DIRT) ||
                world.getBlockState(ground).is(Blocks.PODZOL) ||
                world.getBlockState(ground).is(Blocks.COARSE_DIRT);

        if (!suitableGround) {
            return false;
        }

        // Проверяем свободное пространство над ёлкой.
        for (int y = 1; y <= 47; y++) {
            if (!world.isEmptyBlock(base.above(y))) {
                return false;
            }
        }

        // Пока создаём центральную площадь и главную ёлку.
        ElfVillageBuilder.buildCentralPlaza(world, base);

        return true;
    }
}
