package com.winterdimension.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.Optional;

public class ElfVillageStructure extends Structure {

    public static final Codec<ElfVillageStructure> CODEC =
            Structure.simpleCodec(ElfVillageStructure::new);

    public ElfVillageStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(
            GenerationContext context
    ) {

        int centerX = context.chunkPos().getMiddleBlockX();
        int centerZ = context.chunkPos().getMiddleBlockZ();

        int surfaceY = context.chunkGenerator().getFirstOccupiedHeight(
                centerX,
                centerZ,
                Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(),
                context.randomState()
        );

        BlockPos center = new BlockPos(
                centerX,
                surfaceY,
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

    @Override
    public StructureType<?> type() {
        return ModStructures.ELF_VILLAGE_TYPE.get();
    }
}
