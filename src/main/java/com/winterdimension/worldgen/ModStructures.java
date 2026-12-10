package com.winterdimension.worldgen;

import com.winterdimension.WinterDimension;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModStructures {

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

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
    }
}
