package net.awakaxis.uno;

import net.minecraft.resources.ResourceLocation;

public class UnoCommon {

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, path);
    }

    public static void init() {
        UnoRegistry.register();

        Constants.LOGGER.info("Hello Queers!");
    }
}