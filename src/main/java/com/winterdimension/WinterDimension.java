package com.winterdimension;

import com.winterdimension.worldgen.ModStructures;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(WinterDimension.MOD_ID)
public class WinterDimension {

    public static final String MOD_ID = "winter_dimension";

    public WinterDimension() {
        IEventBus modEventBus =
                FMLJavaModLoadingContext.get().getModEventBus();

        ModStructures.register(modEventBus);

        System.out.println("Winter Dimension loaded!");
    }
}
