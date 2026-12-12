package com.yelf42.cropcritters.entity;

import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.constant.DefaultAnimations;
import com.mojang.datafixers.util.Pair;
import com.yelf42.cropcritters.entity.goals.*;
import com.yelf42.cropcritters.registry.ModItems;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class GlowBerryCritterEntity extends AbstractCropCritterEntity {

    public static final RawAnimation DANCE = RawAnimation.begin().thenPlay("dance");
    private DanceGoal danceGoal;

    private static final EntityDataAccessor<Boolean> DATA_DANCING =
            SynchedEntityData.defineId(GlowBerryCritterEntity.class, EntityDataSerializers.BOOLEAN);

    public GlowBerryCritterEntity(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("Movement", 0, state -> {
            RawAnimation nextAnimation = this.isDancing()
                    ? DANCE
                    : state.isMoving()
                    ? DefaultAnimations.WALK
                    : DefaultAnimations.IDLE;

            RawAnimation currentAnimation = state.controller().getCurrentRawAnimation();

            boolean involvesDance = currentAnimation == DANCE || nextAnimation == DANCE;

            state.controller().setTransitionTicks(involvesDance ? 3 : 0);

            return state.setAndContinue(nextAnimation);
        }));
    }

    @Override
    protected void registerGoals() {
        net.minecraft.world.entity.ai.goal.TemptGoal temptGoal = new CritterTemptGoal(this, 0.6, (stack) -> stack.is(ModItems.LOST_SOUL), false);
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, temptGoal);
        this.danceGoal = new DanceGoal(this);
        this.goalSelector.addGoal(8, this.danceGoal);
        this.goalSelector.addGoal(12, new CritterWanderGoal(this));
        this.goalSelector.addGoal(20, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(20, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.5)
                .add(Attributes.ATTACK_DAMAGE, 1)
                .add(Attributes.FOLLOW_RANGE, 10)
                .add(Attributes.TEMPT_RANGE, 10);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DANCING, false);
    }

    public boolean isDancing() {
        return this.entityData.get(DATA_DANCING);
    }

    public void setDancing(boolean dancing) {
        this.entityData.set(DATA_DANCING, dancing);
    }

    @Override
    protected boolean isHealingItem(ItemStack itemStack) {
        return itemStack.is(Items.GLOW_BERRIES);
    }

    @Override
    protected int resetTicksUntilCanWork() {
        return resetTicksUntilCanWork(Mth.nextInt(this.random, 500, 700));
    }

    public void resetTicksUntilCanDance(int leftoverTicks) {
        this.setTicksUntilCanWork(resetTicksUntilCanWork() - leftoverTicks);
    }

    @Override
    protected Pair<Item, Integer> getLoot() {
        return new Pair<>(Items.GLOW_BERRIES, 5);
    }

    @Override
    public boolean hurtServer(ServerLevel world, DamageSource source, float amount) {
        if (this.isInvulnerableTo(world, source)) {
            return false;
        } else {
            this.danceGoal.cancel();
            return super.hurtServer(world, source, amount);
        }
    }
}
