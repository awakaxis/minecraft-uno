package net.awakaxis.uno.client;

import net.awakaxis.uno.Constants;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class UnoNeoforgeClient {

    public UnoNeoforgeClient(IEventBus eventBus) {
        eventBus.addListener(FMLClientSetupEvent.class, fmlClientSetupEvent -> fmlClientSetupEvent.enqueueWork(UnoCommonClient::init));
    }
}
