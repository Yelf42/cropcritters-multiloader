package com.yelf42.cropcritters.entity;

import com.mojang.datafixers.util.Pair;
import com.yelf42.cropcritters.entity.goals.CritterTemptGoal;
import com.yelf42.cropcritters.entity.goals.CritterWanderGoal;
import com.yelf42.cropcritters.entity.goals.MelonActiveTargetGoal;
import com.yelf42.cropcritters.entity.goals.PumpkinTargetWorkGoal;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.constant.DefaultAnimations;
import com.yelf42.cropcritters.CropCritters;
import com.yelf42.cropcritters.registry.ModItems;
import com.yelf42.cropcritters.registry.ModSounds;

public class PumpkinCritterEntity extends AbstractCropCritterEntity implements RangedAttackMob {

    public static final RawAnimation LOB_SEEDS = RawAnimation.begin().thenPlay("plant");


    public PumpkinCritterEntity(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    protected void registerGoals() {
        net.minecraft.world.entity.ai.goal.TemptGoal temptGoal = new CritterTemptGoal(this, 0.6, (stack) -> stack.is(ModItems.LOST_SOUL), false);
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, temptGoal);
        this.targetWorkGoal = new PumpkinTargetWorkGoal(this);
        this.goalSelector.addGoal(3, this.targetWorkGoal);
        this.targetSelector.addGoal(7, new MelonActiveTargetGoal(this));
        this.goalSelector.addGoal(7, new RangedAttackGoal(this, 1.25F, 20, 10.0F));
        this.goalSelector.addGoal(12, new CritterWanderGoal(this));
        this.goalSelector.addGoal(20, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(20, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 1)
                .add(Attributes.FOLLOW_RANGE, 10)
                .add(Attributes.TEMPT_RANGE, 10);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(DefaultAnimations.genericWalkIdleController(),
                new AnimationController<>("plant_controller", animTest -> PlayState.STOP)
                        .triggerableAnim("plant", LOB_SEEDS));
    }

    // Right click with empty hand makes critter try drop held item
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult actionResult = super.mobInteract(player, hand);
        ItemStack inHand = player.getItemInHand(hand);
        if (!this.level().isClientSide() && !actionResult.consumesAction() && this.isTrusting()) {
            if (inHand.isEmpty()) {
                if (tryPutDown(this.getItemBySlot(EquipmentSlot.MAINHAND), true)) return InteractionResult.SUCCESS;
                return InteractionResult.PASS;
            } else if (canHoldItem(inHand)) {
                if (!this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) tryPutDown(this.getItemBySlot(EquipmentSlot.MAINHAND), true);
                this.setItemSlot(EquipmentSlot.MAINHAND, inHand.split(1));
                this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
            }
        }
        return actionResult;
    }

    // For dropping held item
    private boolean tryPutDown(ItemStack stack, boolean withVelocity) {
        if (!stack.isEmpty()) {
            ItemEntity itemEntity;
            if (withVelocity) {
                itemEntity = new ItemEntity(this.level(), this.getX() + this.getLookAngle().x, this.getY() + (double)0.6F, this.getZ() + this.getLookAngle().z, stack);
            } else {
                itemEntity = new ItemEntity(this.level(), this.getX(), this.getY() + (double)0.6F, this.getZ(), stack, 0F, 0F, 0F);
            }
            itemEntity.setPickUpDelay(40);
            itemEntity.setThrower(this);
            this.playSound(ModSounds.ENTITY_CRITTER_DROP, 1.0F, 1.0F);
            this.level().addFreshEntity(itemEntity);
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            return true;
        }
        return false;
    }

    @Override
    public boolean canHoldItem(ItemStack stack) {
        return stack.is(ModItems.SEED_BALL);
    }

    @Override
    public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
        if (this.isInvulnerableTo(world, source)) {
            return false;
        } else {
            this.targetWorkGoal.cancel();
            return super.hurtServer(world, source, amount);
        }
    }

    @Override
    protected Pair<Item, Integer> getLoot() {
        return new Pair<>(Items.PUMPKIN, 1);
    }

    @Override
    protected void dropAllDeathLoot(ServerLevel world, DamageSource damageSource, int baseQuantity) {
        super.dropAllDeathLoot(world, damageSource, 1);
    }

    @Override
    protected boolean isHealingItem(ItemStack itemStack) {
        return itemStack.is(Items.PUMPKIN) || itemStack.is(Items.PUMPKIN_SEEDS) || itemStack.is(Items.CARVED_PUMPKIN);
    }

    @Override
    protected int resetTicksUntilCanWork() {
        return resetTicksUntilCanWork(Mth.nextInt(this.random, 500, 800));
    }

    @Override
    public void performRangedAttack(LivingEntity target, float pullProgress) {
        double d = target.getX() - this.getX();
        double e = target.getEyeY() - 0.4F;
        double f = target.getZ() - this.getZ();
        double g = Math.sqrt(d * d + f * f) * (double)0.2F;
        Level var12 = this.level();
        if (var12 instanceof ServerLevel serverWorld) {
            ItemStack itemStack = new ItemStack(Items.PUMPKIN_SEEDS);
            Projectile.spawnProjectile(new SpitSeedProjectileEntity(serverWorld, this, itemStack), serverWorld, itemStack, (entity) -> entity.shoot(d, e + g - entity.getY(), f, 1.2F, 3.0F));
        }
        this.playSound(ModSounds.ENTITY_CRITTER_SPIT, 2.0F, 0.4F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
    }
}
