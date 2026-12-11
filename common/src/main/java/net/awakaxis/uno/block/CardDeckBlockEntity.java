package net.awakaxis.uno.block;

import net.awakaxis.uno.Constants;
import net.awakaxis.uno.UnoRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;

public class CardDeckBlockEntity extends BlockEntity {

    public static final String CARDS_TAG = "cards";

    private ArrayList<Integer> cards = createPopulatedDeck();

    public CardDeckBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
    }

    public CardDeckBlockEntity(BlockPos blockPos, BlockState blockState) {
        this(UnoRegistry.BlockEntities.CARD_DECK_BLOCK_ENTITY, blockPos, blockState);
    }

    public int getCardCount() {
        return cards.size();
    }

    public int pullCard() {
        int card = -1;
        if (!cards.isEmpty()) {
            card = cards.removeLast();
            this.setChanged();
        }
        return card;
    }

    public void putCard(int i) {
        this.cards.add(i);
        this.setChanged();
    }

    private ArrayList<Integer> createPopulatedDeck() {
        ArrayList<Integer> list = new ArrayList<>();

        // four wild cards
        list.add(9);
        list.add(9);
        list.add(9);
        list.add(9);

        // four draw four cards
        list.add(10);
        list.add(10);
        list.add(10);
        list.add(10);

        // one of each zero card
        list.add(47);
        list.add(48);
        list.add(49);
        list.add(50);

        // add two of each number card to the deck (11 - 46)
        for (int i = 11; i < 47; i++) {
            list.add(i);
            list.add(i);
        }

        // add two of each non-wild special card (51 - 62)
        for (int i = 51; i < 63; i++) {
            list.add(i);
            list.add(i);
        }

        return list;
    }

    public void shuffleDeck() {
        if (this.cards != null) {
            Collections.shuffle(cards);
            this.setChanged();
        }
    }

    public void createAndDropItemStack() {
        ItemStack itemStack = new ItemStack(this.getBlockState().getBlock());
        this.saveToItem(itemStack, this.level.registryAccess());

        ItemEntity itemEntity = new ItemEntity(this.level, (double) this.getBlockPos().getX() + 0.5, (double) this.getBlockPos().getY() + 0.5, (double) this.getBlockPos().getZ() + 0.5, itemStack);
        itemEntity.setDefaultPickUpDelay();
        this.level.addFreshEntity(itemEntity);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void setChanged() {
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        super.setChanged();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag compoundTag = new CompoundTag();
        ListTag listTag = new ListTag();
        this.cards.forEach(card -> listTag.add(IntTag.valueOf(card)));
        compoundTag.put(CARDS_TAG, listTag);
        return compoundTag;
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput componentInput) {
        super.applyImplicitComponents(componentInput);

        this.cards = new ArrayList<>(componentInput.getOrDefault(UnoRegistry.DataComponentTypes.CARDS, createPopulatedDeck()));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);

        components.set(UnoRegistry.DataComponentTypes.CARDS, this.cards);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove(CARDS_TAG);
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider registries) {
        super.saveAdditional(compoundTag, registries);

        if (this.cards != null) {
            ListTag listTag = new ListTag();
            this.cards.forEach(card -> listTag.add(IntTag.valueOf(card)));
            compoundTag.put(CARDS_TAG, listTag);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider registries) {
        Constants.LOGGER.info(compoundTag.toString());
        super.loadAdditional(compoundTag, registries);

        if (compoundTag.contains(CARDS_TAG)) {
            ListTag listTag = compoundTag.getList(CARDS_TAG, Tag.TAG_INT);
            this.cards = new ArrayList<>();
            listTag.forEach(intTag -> this.cards.add(((IntTag) intTag).getAsInt()));
        }
    }
}