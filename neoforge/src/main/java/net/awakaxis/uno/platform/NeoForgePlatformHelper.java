package net.awakaxis.uno.platform;

import net.awakaxis.uno.Constants;
import net.awakaxis.uno.platform.services.IPlatformHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class NeoForgePlatformHelper implements IPlatformHelper {

    private static <T> DeferredRegister<T> createRegister(Registry<T> registry) {
        return DeferredRegister.create(registry, Constants.MOD_ID);
    }

    @Override
    public String getPlatformName() {

        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return !FMLLoader.isProduction();
    }

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPE_REGISTER = createRegister(BuiltInRegistries.DATA_COMPONENT_TYPE);
    @Override
    public <T> Supplier<DataComponentType<T>> registerDataComponentType(ResourceLocation resourceLocation, DataComponentType<T> dataComponentType) {
        return DATA_COMPONENT_TYPE_REGISTER.register(resourceLocation.getPath(), () -> dataComponentType);
    }

    public static final DeferredRegister<Item> ITEM_REGISTER = createRegister(BuiltInRegistries.ITEM);
    @Override
    public Supplier<Item> registerItem(ResourceLocation resourceLocation, Supplier<Item> itemSupplier) {
        return ITEM_REGISTER.register(resourceLocation.getPath(), itemSupplier);
    }


    public static final DeferredRegister<Block> BLOCK_REGISTER = createRegister(BuiltInRegistries.BLOCK);
    @Override
    public Supplier<Block> registerBlock(ResourceLocation resourceLocation, Supplier<Block> blockSupplier) {
        return BLOCK_REGISTER.register(resourceLocation.getPath(), blockSupplier);
    }

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPE_REGISTER = createRegister(BuiltInRegistries.BLOCK_ENTITY_TYPE);
    @Override
    public <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntityType(ResourceLocation resourceLocation, Supplier<BlockEntityType<T>> blockEntityTypeSupplier) {
        return BLOCK_ENTITY_TYPE_REGISTER.register(resourceLocation.getPath(), blockEntityTypeSupplier);
    }

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPE_REGISTER = createRegister(BuiltInRegistries.ENTITY_TYPE);
    @Override
    public <T extends Entity> Supplier<EntityType<T>> registerEntityType(ResourceLocation resourceLocation, Supplier<EntityType<T>> entityTypeSupplier) {
        return ENTITY_TYPE_REGISTER.register(resourceLocation.getPath(), entityTypeSupplier);
    }
}