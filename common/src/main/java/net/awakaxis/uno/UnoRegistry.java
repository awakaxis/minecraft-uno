package net.awakaxis.uno;

import com.mojang.serialization.Codec;
import net.awakaxis.uno.block.CardDeckBlock;
import net.awakaxis.uno.block.CardDeckBlockEntity;
import net.awakaxis.uno.entity.PlayingDeck;
import net.awakaxis.uno.item.UnoCardItem;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.List;

public class UnoRegistry {
    public class Items {
        public static final ResourceKey<CreativeModeTab> UNO_ITEM_GROUP_KEY = ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), UnoCommon.id("uno"));

        public static final Item UNO_CARD = Registry.register(BuiltInRegistries.ITEM, UnoCommon.id("card"),
                new UnoCardItem(new Item.Properties()
                        .stacksTo(1)
                        .food(new FoodProperties.Builder().fast().alwaysEdible().effect(new MobEffectInstance(MobEffects.CONFUSION, 200, 1), 0.25f).effect(new MobEffectInstance(MobEffects.POISON, 100, 1), 0.75f).build())
                        .component(DataComponentTypes.CARD_INDEX, 0)));

        public static final Item CARD_DECK = Registry.register(
                BuiltInRegistries.ITEM, UnoCommon.id("card_deck"), new BlockItem(Blocks.CARD_DECK, new Item.Properties().stacksTo(1)));

        public static void register() {
            Constants.LOGGER.info("Registered Items");
        }

    }

    public class Blocks {
        public static final Block CARD_DECK = Registry.register(
                BuiltInRegistries.BLOCK, UnoCommon.id("card_deck"), new CardDeckBlock(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.BLACK_CARPET)));

        public static void register() {
            Constants.LOGGER.info("Registered Blocks");
        }

    }

    public class BlockEntities {
        public static final BlockEntityType<CardDeckBlockEntity> CARD_DECK_BLOCK_ENTITY = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE, UnoCommon.id("card_deck"), BlockEntityType.Builder.of(CardDeckBlockEntity::new, Blocks.CARD_DECK).build(null));

        public static void register() {
            Constants.LOGGER.info("Registered Block Entities");
        }
    }

    public class EntityTypes {
        public static final EntityType<PlayingDeck> PLAYING_DECK = Registry.register(
                BuiltInRegistries.ENTITY_TYPE, UnoCommon.id("deck"), EntityType.Builder.of(PlayingDeck::new, MobCategory.MISC).sized(0.35f, 0.35f).build("deck"));

        public static void register() {
            Constants.LOGGER.info("Registered Entity Types");
        }
    }

    public class DataComponentTypes {
        public static final DataComponentType<Integer> CARD_INDEX = Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE, UnoCommon.id("card_index"),
                new DataComponentType.Builder<Integer>().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

        public static final DataComponentType<List<Integer>> CARDS = Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE, UnoCommon.id("cards"),
                new DataComponentType.Builder<List<Integer>>().persistent(Codec.INT.listOf()).networkSynchronized(ByteBufCodecs.INT.apply(ByteBufCodecs.list())).build()
        );

        public static void register() {
            Constants.LOGGER.info("Registered Data Components");
        }
    }

    public static void register() {
        Items.register();
        Blocks.register();
        BlockEntities.register();
        EntityTypes.register();
        DataComponentTypes.register();
    }
}
