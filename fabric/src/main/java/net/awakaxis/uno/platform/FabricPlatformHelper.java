package net.awakaxis.uno.platform;

import net.awakaxis.uno.platform.services.IPlatformHelper;
import net.fabricmc.loader.api.FabricLoader;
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

import java.util.function.Supplier;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public <T> Supplier<DataComponentType<T>> registerDataComponentType(ResourceLocation resourceLocation, DataComponentType<T> dataComponentType) {
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, resourceLocation, dataComponentType);
        return () -> dataComponentType;
    }

    @Override
    public Supplier<Item> registerItem(ResourceLocation resourceLocation, Supplier<Item> itemSupplier) {
        Item item = itemSupplier.get();
        Registry.register(BuiltInRegistries.ITEM, resourceLocation, item);
        return () -> item;
    }

    @Override
    public Supplier<Block> registerBlock(ResourceLocation resourceLocation, Supplier<Block> blockSupplier) {
        Block block = blockSupplier.get();
        Registry.register(BuiltInRegistries.BLOCK, resourceLocation, block);
        return () -> block;
    }

    @Override
    public <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntityType(ResourceLocation resourceLocation, Supplier<BlockEntityType<T>> blockEntityTypeSupplier) {
        BlockEntityType<T> blockEntityType = blockEntityTypeSupplier.get();
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, resourceLocation, blockEntityType);
        return () -> blockEntityType;
    }

    @Override
    public <T extends Entity> Supplier<EntityType<T>> registerEntityType(ResourceLocation resourceLocation, Supplier<EntityType<T>> entityTypeSupplier) {
        EntityType<T> entityType = entityTypeSupplier.get();
        Registry.register(BuiltInRegistries.ENTITY_TYPE, resourceLocation, entityType);
        return () -> entityType;
    }
}
