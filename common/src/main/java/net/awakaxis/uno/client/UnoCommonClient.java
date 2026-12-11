package net.awakaxis.uno.client;

import net.awakaxis.uno.UnoCommon;
import net.awakaxis.uno.UnoRegistry;
import net.awakaxis.uno.client.renderer.blockentity.CardDeckRenderer;
import net.awakaxis.uno.client.renderer.entity.PlayingDeckRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class UnoCommonClient {

    public static void init() {
        BlockEntityRenderers.register(UnoRegistry.BlockEntities.CARD_DECK_BLOCK_ENTITY.get(), CardDeckRenderer::new);
        EntityRenderers.register(UnoRegistry.EntityTypes.PLAYING_DECK.get(), PlayingDeckRenderer::new);

        ItemProperties.register(UnoRegistry.Items.UNO_CARD.get(), UnoCommon.id("card_index"), new ClampedItemPropertyFunction() {
            @Override
            public float call(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
                return unclampedCall(stack, level, entity, seed);
            }

            @Override
            public float unclampedCall(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i) {
                return (livingEntity != null && !livingEntity.equals(Minecraft.getInstance().player)) ?
                        0 : itemStack.getOrDefault(UnoRegistry.DataComponentTypes.CARD_INDEX.get(), 0);
            }
        });
    }
}
