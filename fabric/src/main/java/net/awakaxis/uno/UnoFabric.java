package net.awakaxis.uno;

import net.awakaxis.uno.item.UnoCardItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

public class UnoFabric implements ModInitializer {
    
    @Override
    public void onInitialize() {
        UnoCommon.init();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
                UnoRegistry.Items.UNO_ITEM_GROUP_KEY,
                FabricItemGroup.builder().icon(UnoRegistry.Items.CARD_DECK.get()::getDefaultInstance)
                        .title(Component.translatable("itemGroup.uno"))
                        .displayItems((itemDisplayParameters, output) -> {
                            output.accept(UnoRegistry.Items.CARD_DECK.get());
                            for (int i = 0; i <= 62; i++) {
                                output.accept(((UnoCardItem)UnoRegistry.Items.UNO_CARD.get()).getWithIndex(i));
                            }
                        }).build());
    }
}
