package net.awakaxis.uno.platform.services;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public interface IPlatformHelper {

    /**
     * Gets the name of the current platform
     *
     * @return The name of the current platform.
     */
    String getPlatformName();

    /**
     * Checks if a mod with the given id is loaded.
     *
     * @param modId The mod to check if it is loaded.
     * @return True if the mod is loaded, false otherwise.
     */
    boolean isModLoaded(String modId);

    /**
     * Check if the game is currently in a development environment.
     *
     * @return True if in a development environment, false otherwise.
     */
    boolean isDevelopmentEnvironment();

    /**
     * Gets the name of the environment type as a string.
     *
     * @return The name of the environment type.
     */
    default String getEnvironmentName() {

        return isDevelopmentEnvironment() ? "development" : "production";
    }

    <T> Supplier<DataComponentType<T>> registerDataComponentType(ResourceLocation resourceLocation, DataComponentType<T> dataComponentType);

    Supplier<Item> registerItem(ResourceLocation resourceLocation, Supplier<Item> itemSupplier);

    Supplier<Block> registerBlock(ResourceLocation resourceLocation, Supplier<Block> blockSupplier);

    <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntityType(ResourceLocation resourceLocation, Supplier<BlockEntityType<T>> blockEntityTypeSupplier);

    <T extends Entity> Supplier<EntityType<T>> registerEntityType(ResourceLocation resourceLocation, Supplier<EntityType<T>> entityTypeSupplier);
}