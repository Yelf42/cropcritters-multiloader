package com.yelf42.cropcritters.entity;

import com.mojang.datafixers.util.Pair;
import com.yelf42.cropcritters.entity.goals.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import com.yelf42.cropcritters.registry.ModItems;
import com.yelf42.cropcritters.registry.ModSounds;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.constant.DefaultAnimations;

import java.util.function.Predicate;

public class CocoaCritterEntity extends AbstractCropCritterEntity {

    public static final Predicate<Entity> NOTICEABLE_PLAYER_FILTER = (entity) -> !entity.isDiscrete() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity);
    public static final Predicate<ItemEntity> PICKABLE_DROP_FILTER = (item) -> !item.hasPickUpDelay() && item.isAlive();
    public static final RawAnimation HOLD = RawAnimation.begin().thenPlayAndHold("holding");

    public static final int MAX_HOPPER_DISTANCE = 32;

    @Nullable
    BlockPos hopperPos;

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        if (this.hopperPos != null) {
            tag.put("hopper_pos", NbtUtils.writeBlockPos(this.hopperPos));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        if (tag.contains("hopper_pos")) {
            this.hopperPos = NbtUtils.readBlockPos(tag.getCompound("hopper_pos"));
        } else {
            this.hopperPos = null;
        }
    }


    public CocoaCritterEntity(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
        this.setCanPickUpLoot(true);
    }

    protected void registerGoals() {
        net.minecraft.world.entity.ai.goal.TemptGoal temptGoal = new CritterTemptGoal(this, 0.6, true);
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, temptGoal);
        this.goalSelector.addGoal(6, new AvoidEntityGoal<>(this, Player.class, 10.0F, 1.6, 1.4, (entity) -> NOTICEABLE_PLAYER_FILTER.test(entity) && !this.isTrusting()));
        this.goalSelector.addGoal(7, new DepositInHopperGoal(this));
        this.targetWorkGoal = new HarvestTargetWorkGoal(this);
        this.goalSelector.addGoal(8, this.targetWorkGoal);
        this.goalSelector.addGoal(9, new PickupItemGoal(this));
        this.goalSelector.addGoal(12, new CritterWanderGoal(this));
        this.goalSelector.addGoal(20, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(20, new RandomLookAroundGoal(this));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(
                DefaultAnimations.genericWalkIdleController(this),
                new AnimationController<>(this, "Hold", test -> {
                    if ((this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty())) {
                        test.getController().forceAnimationReset();
                        return PlayState.STOP;
                    } else {
                        return (test.setAndContinue(HOLD));
                    }
                    //return this.getEquippedStack(EquipmentSlot.MAINHAND).isEmpty() ? PlayState.STOP : (test.setAndContinue(HOLD));
                })
        );
    }

    @Override
    public boolean canWork() {
        return this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
    }

    @Override
    protected Pair<Item, Integer> getLoot() {
        return new Pair<>(Items.COCOA_BEANS, 3);
    }

    @Override
    protected boolean isHealingItem(ItemStack itemStack) {
        return itemStack.is(Items.COCOA_BEANS);
    }

    @Override
    protected int resetTicksUntilCanWork() {
        return resetTicksUntilCanWork(Mth.nextInt(this.random, 500, 600));
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource damageSource, int looting, boolean recentlyHit) {
        ItemStack itemStack = this.getItemBySlot(EquipmentSlot.MAINHAND);
        if (!itemStack.isEmpty()) {
            this.spawnAtLocation(itemStack);
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }

        super.dropCustomDeathLoot(damageSource, looting, recentlyHit);
    }

    // Right click with empty hand makes critter try drop held item
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult actionResult = super.mobInteract(player, hand);
        if (!this.level().isClientSide() && !actionResult.consumesAction() && this.isTrusting() && player.getItemInHand(hand).isEmpty()) {
            if (tryPutDown(this.getItemBySlot(EquipmentSlot.MAINHAND), true)) return InteractionResult.SUCCESS;
        }
        return actionResult;
    }

    // For dropping held item
    public boolean tryPutDown(ItemStack stack, boolean withVelocity) {
        if (!stack.isEmpty()) {
            ItemEntity itemEntity;
            if (withVelocity) {
                itemEntity = new ItemEntity(this.level(), this.getX() + this.getLookAngle().x, this.getY() + (double)0.6F, this.getZ() + this.getLookAngle().z, stack);
            } else {
                itemEntity = new ItemEntity(this.level(), this.getX(), this.getY() + (double)0.6F, this.getZ(), stack, 0F, 0F, 0F);
            }
            itemEntity.setPickUpDelay(40);
            itemEntity.setThrower(this.uuid);
            this.playSound(ModSounds.ENTITY_CRITTER_DROP, 1.0F, 1.0F);
            this.level().addFreshEntity(itemEntity);
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            return true;
        }
        return false;
    }

    @Override
    public boolean canHoldItem(ItemStack stack) {
        ItemStack itemStack = this.getItemBySlot(EquipmentSlot.MAINHAND);
        return itemStack.isEmpty();
    }

    private void dropItem(ItemStack stack) {
        ItemEntity itemEntity = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack);
        this.level().addFreshEntity(itemEntity);
    }

    @Override
    protected void pickUpItem(ItemEntity itemEntity) {
        ItemStack itemStack = itemEntity.getItem();
        if (this.canHoldItem(itemStack)) {
            int i = itemStack.getCount();
            if (i > 5) {
                this.dropItem(itemStack.split(i - 5));
            }
            this.onItemPickup(itemEntity);
            this.setItemSlot(EquipmentSlot.MAINHAND, itemStack.split(5));
            this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
            this.take(itemEntity, itemStack.getCount());
            itemEntity.discard();
        }

    }

    public boolean validHopperPos() {
        return this.hopperPos != null
                && this.level().getBlockState(this.hopperPos).is(Blocks.HOPPER)
                && this.hopperPos.closerToCenterThan(this.position(), MAX_HOPPER_DISTANCE);
    }

    public @Nullable BlockPos getHopperPos() {
        return hopperPos;
    }

    public void setHopperPos(@Nullable BlockPos hopperPos) {
        this.hopperPos = hopperPos;
    }

}