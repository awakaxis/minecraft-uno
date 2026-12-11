package net.awakaxis.uno.client;

import net.fabricmc.api.ClientModInitializer;

public class UnoFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        UnoCommonClient.init();
    }
}
