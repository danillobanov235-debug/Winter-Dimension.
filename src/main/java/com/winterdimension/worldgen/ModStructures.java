package com.winterdimension.worldgen;

import com.winterdimension.WinterDimension;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModStructures {

    // Старая регистрация Feature.
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(
                    ForgeRegistries.FEATURES,
                    WinterDimension.MOD_ID
            );

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> ELF_VILLAGE =
            FEATURES.register(
                    "elf_village",
                    () -> new ElfVillageFeature(NoneFeatureConfiguration.CODEC)
            );

    // Регистрация типов структур.
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(
                    Registries.STRUCTURE_TYPE,
                    WinterDimension.MOD_ID
            );

    public static final RegistryObject<StructureType<ElfVillageStructure>> ELF_VILLAGE_TYPE =
            STRUCTURE_TYPES.register(
                    "elf_village",
                    () -> () -> ElfVillageStructure.CODEC
            );

    // Регистрация частей структур.
    public static final DeferredRegister<StructurePieceType> PIECE_TYPES =
            DeferredRegister.create(
                    Registries.STRUCTURE_PIECE,
                    WinterDimension.MOD_ID
            );

    public static final RegistryObject<StructurePieceType> ELF_VILLAGE_PIECE =
            PIECE_TYPES.register(
                    "elf_village_piece",
                    () -> (context, tag) -> new ElfVillagePiece(tag)
            );

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
        STRUCTURE_TYPES.register(eventBus);
        PIECE_TYPES.register(eventBus);
    }
}
