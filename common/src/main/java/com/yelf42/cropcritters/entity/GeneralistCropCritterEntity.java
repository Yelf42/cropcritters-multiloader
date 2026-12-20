package com.yelf42.cropcritters.entity;

import com.yelf42.cropcritters.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.constant.DefaultAnimations;

import java.util.Optional;

public abstract class GeneralistCropCritterEntity extends AbstractCropCritterEntity {

    public static final RawAnimation HOLD = RawAnimation.begin().thenPlayAndHold("holding");

    private static final EntityDataAccessor<String> DATA_WORK_TYPE = SynchedEntityData.defineId(GeneralistCropCritterEntity.class, EntityDataSerializers.STRING);
    abstract GeneralistWorkType getDefaultWorkType();

    public GeneralistCropCritterEntity(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    protected int resetTicksUntilCanWork() {
        return resetTicksUntilCanWork(Mth.nextInt(this.random, 100, 200));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(
                DefaultAnimations.genericWalkIdleController(this),
                new AnimationController<>(this,"Hold", test -> {
                    if ((this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) || getWorkType() == getDefaultWorkType()) {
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
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_WORK_TYPE, getDefaultWorkType().getSerializedName());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("WorkType", this.getWorkType().getSerializedName());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("WorkType")) {
            this.setWorkType(GeneralistWorkType.byName(tag.getString("WorkType"), this.getDefaultWorkType()));
        } else {
            this.setWorkType(this.getDefaultWorkType());
        }
    }

    public GeneralistWorkType getWorkType() {
        return GeneralistWorkType.byName(this.entityData.get(DATA_WORK_TYPE), getDefaultWorkType());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.level().isClientSide() && this.isTrusting() && hand == InteractionHand.MAIN_HAND) {
            if (stack.isEmpty()) {
                if (getWorkType() != getDefaultWorkType()) {
                    tryPutDown(this.getItemBySlot(EquipmentSlot.MAINHAND), true);
                    this.setWorkType(getDefaultWorkType());
                    return InteractionResult.SUCCESS;
                }
                return InteractionResult.PASS;
            }

            Optional<GeneralistWorkType> newWork = GeneralistWorkType.fromItem(stack);
            if (newWork.isPresent() && newWork.get() != getWorkType()) {
                if (newWork.get() == getDefaultWorkType()) {
                    tryPutDown(this.getItemBySlot(EquipmentSlot.MAINHAND), true);
                    this.setWorkType(getDefaultWorkType());
                    return InteractionResult.SUCCESS;
                }
                this.swapItem(player, stack, hand);
                this.setWorkType(newWork.get());
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    public void setWorkType(GeneralistWorkType newType) {
        this.entityData.set(DATA_WORK_TYPE, newType.getSerializedName());
        if (this.targetWorkGoal != null) {
            this.goalSelector.removeGoal(this.targetWorkGoal);
        }
        this.targetWorkGoal = newType.createGoal(this);
        this.goalSelector.addGoal(8, this.targetWorkGoal);
    }

    public void tryPutDown(ItemStack stack, boolean withVelocity) {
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
    }

    private void swapItem(final Player player, final ItemStack playerItemStack, final InteractionHand hand) {
        ItemStack current = this.getItemBySlot(EquipmentSlot.MAINHAND);
        if (player.isCreative() && current.isEmpty()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, playerItemStack.copyWithCount(1));
            return;
        }
        ItemStack toGive = playerItemStack.split(1);
        this.setItemSlot(EquipmentSlot.MAINHAND, toGive);
        if (!current.isEmpty()) {
            if (player.getItemInHand(hand).isEmpty()) {
                player.setItemInHand(hand, current);
            } else if (!player.getInventory().add(current)) {
                tryPutDown(current, true);
            }
        }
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
}
