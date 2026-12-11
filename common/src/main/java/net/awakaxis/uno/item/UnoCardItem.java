package net.awakaxis.uno.item;

import net.awakaxis.uno.Constants;
import net.awakaxis.uno.UnoRegistry;
import net.awakaxis.uno.block.CardDeckBlockEntity;
import net.awakaxis.uno.entity.PlayingDeck;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class UnoCardItem extends Item {

    public ItemStack getWithIndex(int index) {
        ItemStack itemStack = getDefaultInstance();
        itemStack.set(UnoRegistry.DataComponentTypes.CARD_INDEX.get(), index);
        return itemStack;
    }

    @Override
    public @NotNull String getDescriptionId(ItemStack itemStack) {
        int i = itemStack.getOrDefault(UnoRegistry.DataComponentTypes.CARD_INDEX.get(), 0);
        return super.getDescriptionId() + "." + i;
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext useOnContext) {
        Level level = useOnContext.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        } else {
            BlockPos hitPos = useOnContext.getClickedPos();
            BlockState state = serverLevel.getBlockState(hitPos);
            Player player = useOnContext.getPlayer();

            BlockEntity blockEntity = level.getBlockEntity(hitPos);
            if (blockEntity instanceof CardDeckBlockEntity cardDeckBlockEntity) {
                if (player != null && player.isCrouching()) {
                    player.getInventory().items.forEach(itemStack1 -> {
                        if (itemStack1.getItem() instanceof UnoCardItem) {
                            cardDeckBlockEntity.putCard(itemStack1.getOrDefault(UnoRegistry.DataComponentTypes.CARD_INDEX.get(), 0));
                            itemStack1.shrink(1);
                        }
                    });
                    player.displayClientMessage(Component.translatable("uno.deck.deposit_all"), true);
                    return InteractionResult.CONSUME;
                }
            }

            if (useOnContext.getClickedFace() != Direction.UP || state.getCollisionShape(serverLevel, hitPos).isEmpty()) return InteractionResult.PASS;

            ItemStack itemStack = useOnContext.getItemInHand();
            Vec3 hitLocation = useOnContext.getClickLocation();

            EntityType<PlayingDeck> entityType = UnoRegistry.EntityTypes.PLAYING_DECK.get();
            CompoundTag compoundTag = new CompoundTag();
            compoundTag.putString("id", EntityType.getKey(entityType).toString());

            PlayingDeck playingDeck = (PlayingDeck) EntityType.create(compoundTag, serverLevel).orElseThrow();
            playingDeck.moveTo(hitLocation);
            playingDeck.pushCard(useOnContext.getPlayer(), itemStack.getOrDefault(UnoRegistry.DataComponentTypes.CARD_INDEX.get(), 0));
            playingDeck.gameEvent(GameEvent.ENTITY_PLACE, useOnContext.getPlayer());
            serverLevel.addFreshEntity(playingDeck);

            itemStack.shrink(1);

            return InteractionResult.CONSUME;
        }
    }

    public UnoCardItem(Properties properties) {
        super(properties);
    }
}
