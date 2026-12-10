package com.winterdimension.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

import com.winterdimension.WinterDimension;

public class ModStructures {

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(
                    ForgeRegistries.FEATURES,
                    WinterDimension.MOD_ID
            );

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> ELF_VILLAGE =
            register(
                    "elf_village",
                    () -> new ElfVillageFeature(NoneFeatureConfiguration.CODEC)
            );

    private static <T extends FeatureConfiguration>
    RegistryObject<Feature<T>> register(
            String name,
            Supplier<Feature<T>> feature
    ) {
        return FEATURES.register(name, feature);
    }

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
    }
}
