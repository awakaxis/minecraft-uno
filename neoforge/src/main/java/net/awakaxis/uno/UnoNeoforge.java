package net.awakaxis.uno;


import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class UnoNeoforge {

    public UnoNeoforge(IEventBus eventBus) {
        UnoCommon.init();
    }
}