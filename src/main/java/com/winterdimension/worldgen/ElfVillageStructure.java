package com.winterdimension.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

public class ElfVillageStructure extends Structure {

    public static final Codec<ElfVillageStructure> CODEC =
            Structure.simpleCodec(ElfVillageStructure::new);

    private static final int TERRAIN_RADIUS = 40;
    private static final int MAX_HEIGHT_DIFFERENCE = 8;

    public ElfVillageStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(
            GenerationContext context
    ) {

        int centerX = context.chunkPos().getMiddleBlockX();
        int centerZ = context.chunkPos().getMiddleBlockZ();

        // Определяем высоту центральной точки.
        int centerY = getSurfaceHeight(
                context,
                centerX,
                centerZ
        );

        // Проверяем высоту местности вокруг деревни.
        int[][] checkPositions = {
                {-TERRAIN_RADIUS, -TERRAIN_RADIUS},
                {-TERRAIN_RADIUS, TERRAIN_RADIUS},
                {TERRAIN_RADIUS, -TERRAIN_RADIUS},
                {TERRAIN_RADIUS, TERRAIN_RADIUS}
        };

        for (int[] offset : checkPositions) {

            int checkY = getSurfaceHeight(
                    context,
                    centerX + offset[0],
                    centerZ + offset[1]
            );

            if (Math.abs(checkY - centerY) > MAX_HEIGHT_DIFFERENCE) {
                return Optional.empty();
            }
        }

        // Создаём центр деревни.
        BlockPos center = new BlockPos(
                centerX,
                centerY,
                centerZ
        );

        return Optional.of(
                new GenerationStub(
                        center,
                        builder -> builder.addPiece(
                                new ElfVillagePiece(center)
                        )
                )
        );
    }

    private int getSurfaceHeight(
            GenerationContext context,
            int x,
            int z
    ) {

        return context.chunkGenerator().getFirstOccupiedHeight(
                x,
                z,
                Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(),
                context.randomState()
        );
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.ELF_VILLAGE_TYPE.get();
    }
}
