package net.awakaxis.uno;


import net.awakaxis.uno.item.UnoCardItem;
import net.awakaxis.uno.platform.NeoForgePlatformHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Constants.MOD_ID)
public class UnoNeoforge {

    public UnoNeoforge(IEventBus eventBus) {
        UnoCommon.init();

        final DeferredRegister<CreativeModeTab> CREATIVE_TABS_REGISTER = DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, Constants.MOD_ID);
        CREATIVE_TABS_REGISTER.register(UnoRegistry.Items.UNO_ITEM_GROUP_KEY.location().getPath(), () -> CreativeModeTab.builder()
                .icon(UnoRegistry.Items.CARD_DECK.get()::getDefaultInstance)
                .title(Component.translatable("itemGroup.uno"))
                .displayItems((itemDisplayParameters, output) -> {
                    output.accept(UnoRegistry.Items.CARD_DECK.get());
                    for (int i = 0; i <= 62; i++) {
                        output.accept(((UnoCardItem)UnoRegistry.Items.UNO_CARD.get()).getWithIndex(i));
                    }
                }).build());

        CREATIVE_TABS_REGISTER.register(eventBus);
        NeoForgePlatformHelper.DATA_COMPONENT_TYPE_REGISTER.register(eventBus);
        NeoForgePlatformHelper.ITEM_REGISTER.register(eventBus);
        NeoForgePlatformHelper.BLOCK_REGISTER.register(eventBus);
        NeoForgePlatformHelper.BLOCK_ENTITY_TYPE_REGISTER.register(eventBus);
        NeoForgePlatformHelper.ENTITY_TYPE_REGISTER.register(eventBus);
    }
}