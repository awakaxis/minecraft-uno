package net.awakaxis.uno.entity;

import net.awakaxis.uno.Constants;
import net.awakaxis.uno.UnoRegistry;
import net.awakaxis.uno.item.UnoCardItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayingDeck extends Entity {

    public static final EntityDataAccessor<CompoundTag> DECK_CONTENTS_ID = SynchedEntityData.defineId(PlayingDeck.class, EntityDataSerializers.COMPOUND_TAG);
    public static final EntityDataAccessor<Long> CARD_PLACEMENT_SEED = SynchedEntityData.defineId(PlayingDeck.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Float> HEIGHT_ID = SynchedEntityData.defineId(PlayingDeck.class, EntityDataSerializers.FLOAT);

    public static final String CARD_ROTS_TAG = "cardRotations";
    public static final String CARD_STACK_TAG = "cardStack";
    private static final float CARD_HEIGHT_FACTOR = 0.003f;

    private long lastHit;
    private int checkInterval = 0;

    public PlayingDeck(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public void pushCard(Player player, int cardIndex) {
        if (this.level().isClientSide) {
            Constants.LOGGER.warn("Pushing card from client");
            return;
        }

        CompoundTag deckContents = this.entityData.get(DECK_CONTENTS_ID);
        ListTag cardStack = deckContents.getList(CARD_STACK_TAG, Tag.TAG_INT);
        ListTag cardRots = deckContents.getList(CARD_ROTS_TAG, Tag.TAG_INT);

        cardStack.add(IntTag.valueOf(cardIndex));
        cardRots.add(IntTag.valueOf((int) player.getYRot()));

        this.entityData.set(DECK_CONTENTS_ID, deckContents, true);
        setHeight(cardStack.size() * CARD_HEIGHT_FACTOR);
    }

    public int popCard() {
        if (this.level().isClientSide) return -1;

        CompoundTag deckContents = this.entityData.get(DECK_CONTENTS_ID);
        ListTag cardStack = deckContents.getList(CARD_STACK_TAG, Tag.TAG_INT);
        ListTag cardRots = deckContents.getList(CARD_ROTS_TAG, Tag.TAG_INT);
        if (cardStack.isEmpty() || cardRots.isEmpty()) {
            if (!(cardStack.isEmpty() && cardRots.isEmpty())) {
                Constants.LOGGER.warn("Desync in cardStack and cardRots");
            }
            return -1;
        }

        int i = ((IntTag)cardStack.removeLast()).getAsInt();
        cardRots.removeLast();

        this.entityData.set(DECK_CONTENTS_ID, deckContents, true);
        setHeight(cardStack.size() * CARD_HEIGHT_FACTOR);
        return i;
    }

    private void setHeight(float height) {
        this.entityData.set(HEIGHT_ID, height);
    }

    private float getHeight() {
        return this.entityData.get(HEIGHT_ID);
    }

    private EntityDimensions getDimensions() {
        return EntityDimensions.scalable(0.30f, this.getHeight());
    }

    @Override
    public @NotNull EntityDimensions getDimensions(@NotNull Pose pose) {
        return getDimensions();
    }

    @Override
    protected @NotNull AABB makeBoundingBox() {
        return this.getDimensions().makeBoundingBox(this.position());
    }

    @Override
    public @NotNull InteractionResult interact(Player player, InteractionHand interactionHand) {
        if (this.level().isClientSide) {
            return InteractionResult.sidedSuccess(!player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty());
        } else {
            ItemStack itemStack = player.getItemInHand(InteractionHand.MAIN_HAND);

            if (!itemStack.is(UnoRegistry.Items.UNO_CARD.get())) {
                if (itemStack.isEmpty()) {
                    int i = popCard();
                    ItemStack itemStack2 = ((UnoCardItem)UnoRegistry.Items.UNO_CARD.get()).getWithIndex(i);
                    if (!player.getInventory().add(player.getInventory().selected, itemStack2)) {
                        player.drop(itemStack2, false);
                    }
                    gameEvent(GameEvent.ENTITY_INTERACT, player);
                    return InteractionResult.CONSUME;
                }
                return InteractionResult.SUCCESS;
            }

            this.pushCard(player, itemStack.getOrDefault(UnoRegistry.DataComponentTypes.CARD_INDEX.get(), 0));
            itemStack.shrink(1);
            gameEvent(GameEvent.ENTITY_INTERACT, player);

            return InteractionResult.CONSUME;
        }
    }

    @Override
    public boolean hurt(DamageSource damageSource, float f) {
        boolean bl = damageSource.getDirectEntity() instanceof AbstractArrow;
        if (damageSource.getEntity() instanceof Player player && !player.getAbilities().mayBuild) {
            return false;
        }
        if (damageSource.isCreativePlayer()) {
            this.kill();
            return true;
        } else {
            long l = this.level().getGameTime();
            if (l - this.lastHit > 5L && !bl) {
                this.gameEvent(GameEvent.ENTITY_DAMAGE, damageSource.getEntity());
                this.lastHit = l;
            } else {
                this.kill();
            }
            return true;
        }

    }

    @Override
    public void kill() {
        if (this.level() instanceof ServerLevel serverLevel) {
            CompoundTag deckContents = this.entityData.get(DECK_CONTENTS_ID);
            ListTag cardStack = deckContents.getList(CARD_STACK_TAG, Tag.TAG_INT);
            cardStack.forEach(tag -> {
                IntTag intTag = (IntTag) tag;
                ItemEntity itemEntity = new ItemEntity(serverLevel, (double) this.blockPosition().getX() + 0.5, (double) this.blockPosition().getY() + 0.5, (double) this.blockPosition().getZ() + 0.5, ((UnoCardItem)UnoRegistry.Items.UNO_CARD.get()).getWithIndex(intTag.getAsInt()));
                itemEntity.setDefaultPickUpDelay();
                serverLevel.addFreshEntity(itemEntity);
            });
        }
        super.kill();
    }

    @Override
    public void tick() {
        super.tick();

        CompoundTag deckContents = this.entityData.get(DECK_CONTENTS_ID);
        ListTag cardStack = deckContents.getList(CARD_STACK_TAG, Tag.TAG_INT);
        if (cardStack.isEmpty()) {
            this.discard();
            return;
        }

        if (this.checkInterval++ == 100) {
            this.checkInterval = 0;
            AABB box = this.getBoundingBox();
            AABB queryBox = new AABB(box.minX, box.minY - 1.0E-6, box.minZ, box.maxX, box.minY, box.maxZ);
            if (this.level().findSupportingBlock(this, queryBox).isEmpty()) {
                this.kill(); // drop cards
            }
        }
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public @Nullable ItemStack getPickResult() {
        CompoundTag deckContents = this.entityData.get(DECK_CONTENTS_ID);
        ListTag cardStack = deckContents.getList(CARD_STACK_TAG, Tag.TAG_INT);
        return ((UnoCardItem)UnoRegistry.Items.UNO_CARD.get()).getWithIndex(((IntTag)cardStack.getLast()).getAsInt());
    }


    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DECK_CONTENTS_ID, new CompoundTag());
        builder.define(CARD_PLACEMENT_SEED, RandomSource.create().nextLong());
        builder.define(HEIGHT_ID, CARD_HEIGHT_FACTOR);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(HEIGHT_ID)) {
            setBoundingBox(makeBoundingBox());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compoundTag) {
        CompoundTag compoundTag2 = new CompoundTag();
        ListTag cardStack = compoundTag.getList(CARD_STACK_TAG, Tag.TAG_INT);
        compoundTag2.put(CARD_STACK_TAG, cardStack);
        compoundTag2.put(CARD_ROTS_TAG, compoundTag.getList(CARD_ROTS_TAG, Tag.TAG_INT));
        this.entityData.set(DECK_CONTENTS_ID, compoundTag2);
        setHeight(cardStack.size() * CARD_HEIGHT_FACTOR);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compoundTag) {
        CompoundTag deckData = this.entityData.get(DECK_CONTENTS_ID);
        compoundTag.put(CARD_STACK_TAG, deckData.getList(CARD_STACK_TAG, Tag.TAG_INT));
        compoundTag.put(CARD_ROTS_TAG, deckData.getList(CARD_ROTS_TAG, Tag.TAG_INT));
    }
}
