package com.winterdimension;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(WinterDimension.MOD_ID)
public class WinterDimension {

    public static final String MOD_ID = "winter_dimension";

    public WinterDimension() {
        ModFeatures.register(
                FMLJavaModLoadingContext.get().getModEventBus()
        );

        System.out.println("Winter Dimension loaded!");
    }
}
