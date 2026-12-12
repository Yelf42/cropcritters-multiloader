package com.yelf42.cropcritters.entity;

import com.mojang.datafixers.util.Pair;
import com.yelf42.cropcritters.entity.goals.*;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import com.yelf42.cropcritters.registry.ModItems;
import com.yelf42.cropcritters.registry.ModSounds;

public class MelonCritterEntity extends AbstractCropCritterEntity implements RangedAttackMob {

    int wateringDuration = -1;

    public MelonCritterEntity(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    protected void registerGoals() {
        net.minecraft.world.entity.ai.goal.TemptGoal temptGoal = new CritterTemptGoal(this, 0.6, (stack) -> stack.is(ModItems.LOST_SOUL), false);
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, temptGoal);
        this.targetWorkGoal = new FindCropToWaterTargetWorkGoal(this);
        this.goalSelector.addGoal(3, this.targetWorkGoal);
        this.goalSelector.addGoal(4, new WateringGoal(this));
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
    public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
        if (this.isInvulnerableTo(world, source)) {
            return false;
        } else {
            this.targetWorkGoal.cancel();
            this.wateringDuration = -1;
            return super.hurtServer(world, source, amount);
        }
    }

    @Override
    protected void handleTicksUntilCanWork() {
        int t = getTicksUntilCanWork();
        if (t > 0 && this.wateringDuration <= 0) setTicksUntilCanWork(t - 1);
    }

    @Override
    protected Pair<Item, Integer> getLoot() {
        return new Pair<>(Items.MELON_SLICE, 8);
    }

    @Override
    protected void dropAllDeathLoot(ServerLevel world, DamageSource damageSource, int baseQuantity) {
        super.dropAllDeathLoot(world, damageSource, 1);
    }

    @Override
    protected boolean isHealingItem(ItemStack itemStack) {
        return itemStack.is(Items.MELON_SLICE) || itemStack.is(Items.MELON) || itemStack.is(Items.MELON_SEEDS);
    }

    @Override
    protected int resetTicksUntilCanWork() {
        return resetTicksUntilCanWork(Mth.nextInt(this.random, 300, 500));
    }

    @Override
    public boolean canWork() {
        return super.canWork() && this.wateringDuration <= 0;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float pullProgress) {
        double d = target.getX() - this.getX();
        double e = target.getEyeY() - 0.4F;
        double f = target.getZ() - this.getZ();
        double g = Math.sqrt(d * d + f * f) * (double)0.2F;
        Level var12 = this.level();
        if (var12 instanceof ServerLevel serverWorld) {
            ItemStack itemStack = new ItemStack(Items.MELON_SEEDS);
            Projectile.spawnProjectile(new SpitSeedProjectileEntity(serverWorld, this, itemStack), serverWorld, itemStack, (entity) -> entity.shoot(d, e + g - entity.getY(), f, 1.2F, 3.0F));
        }
        this.playSound(ModSounds.ENTITY_CRITTER_SPIT, 2.0F, 0.4F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    public int getWateringDuration() {
        return wateringDuration;
    }

    public void setWateringDuration(int wateringDuration) {
        this.wateringDuration = wateringDuration;
    }

    public void decWateringDuration() {
        this.wateringDuration--;
    }
}
