package net.awakaxis.uno;

import com.mojang.serialization.Codec;
import net.awakaxis.uno.block.CardDeckBlock;
import net.awakaxis.uno.block.CardDeckBlockEntity;
import net.awakaxis.uno.entity.PlayingDeck;
import net.awakaxis.uno.item.UnoCardItem;
import net.awakaxis.uno.platform.Services;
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
import java.util.function.Supplier;

public class UnoRegistry {
    public class Items {
        public static final ResourceKey<CreativeModeTab> UNO_ITEM_GROUP_KEY = ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), UnoCommon.id("uno"));

        public static final Supplier<Item> UNO_CARD = Services.PLATFORM.registerItem(
                UnoCommon.id("card"),
                () -> new UnoCardItem(new Item.Properties()
                        .stacksTo(1)
                        .food(new FoodProperties.Builder().fast().alwaysEdible().effect(new MobEffectInstance(MobEffects.CONFUSION, 200, 1), 0.25f).effect(new MobEffectInstance(MobEffects.POISON, 100, 1), 0.75f).build())
                        .component(DataComponentTypes.CARD_INDEX.get(), 0))
        );

        public static final Supplier<Item> CARD_DECK = Services.PLATFORM.registerItem(
                UnoCommon.id("card_deck"),
                () -> new BlockItem(Blocks.CARD_DECK.get(), new Item.Properties().stacksTo(1))
        );

        public static void register() {
            Constants.LOGGER.info("Registered Items");
        }

    }

    public class Blocks {
        public static final Supplier<Block> CARD_DECK = Services.PLATFORM.registerBlock(
                UnoCommon.id("card_deck"),
                () -> new CardDeckBlock(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.BLACK_CARPET))
        );

        public static void register() {
            Constants.LOGGER.info("Registered Blocks");
        }

    }

    public class BlockEntities {
        public static final Supplier<BlockEntityType<CardDeckBlockEntity>> CARD_DECK_BLOCK_ENTITY = Services.PLATFORM.registerBlockEntityType(
                UnoCommon.id("card_deck"),
                () -> BlockEntityType.Builder.of(CardDeckBlockEntity::new, Blocks.CARD_DECK.get()).build(null)
        );

        public static void register() {
            Constants.LOGGER.info("Registered Block Entities");
        }
    }

    public class EntityTypes {
        public static final Supplier<EntityType<PlayingDeck>> PLAYING_DECK = Services.PLATFORM.registerEntityType(
                UnoCommon.id("deck"),
                () -> EntityType.Builder.of(PlayingDeck::new, MobCategory.MISC).sized(0.35f, 0.35f).build("deck")
        );

        public static void register() {
            Constants.LOGGER.info("Registered Entity Types");
        }
    }

    public class DataComponentTypes {
        public static final Supplier<DataComponentType<Integer>> CARD_INDEX = Services.PLATFORM.registerDataComponentType(
                UnoCommon.id("card_index"),
                new DataComponentType.Builder<Integer>().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build()
        );

        public static final Supplier<DataComponentType<List<Integer>>> CARDS = Services.PLATFORM.registerDataComponentType(
                UnoCommon.id("cards"),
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
