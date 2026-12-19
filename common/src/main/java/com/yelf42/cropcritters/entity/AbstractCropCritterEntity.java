package com.yelf42.cropcritters.entity;

import com.mojang.datafixers.util.Pair;
import com.yelf42.cropcritters.area_affectors.AffectorPositions;
import com.yelf42.cropcritters.area_affectors.TypedBlockArea;
import com.yelf42.cropcritters.blocks.SoulRoseBlock;
import com.yelf42.cropcritters.blocks.SoulRoseBlockEntity;
import com.yelf42.cropcritters.entity.goals.CritterTemptGoal;
import com.yelf42.cropcritters.entity.goals.CritterWanderGoal;
import com.yelf42.cropcritters.entity.goals.TargetWorkGoal;
import com.yelf42.cropcritters.registry.ModBlocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import com.yelf42.cropcritters.CropCritters;
import com.yelf42.cropcritters.registry.ModItems;
import com.yelf42.cropcritters.registry.ModParticles;
import com.yelf42.cropcritters.registry.ModSounds;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Predicate;

public abstract class AbstractCropCritterEntity extends TamableAnimal implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final EntityDataAccessor<Boolean> TRUSTING = SynchedEntityData.defineId(AbstractCropCritterEntity.class, EntityDataSerializers.BOOLEAN);
    private static final Predicate<Entity> NOTICEABLE_PLAYER_FILTER = (entity) -> !entity.isDiscrete() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity);
    private static final Predicate<Entity> FARM_ANIMALS_FILTER = (entity -> entity.getType().is(CropCritters.SCARE_CRITTERS));
    public static final RawAnimation SIT = RawAnimation.begin().thenLoop("animated.sit");
    private static final long DESPAWN_DELAY_TICKS = 12000;
    private static final EntityDataAccessor<Integer> TICKS_UNTIL_CAN_WORK = SynchedEntityData.defineId(AbstractCropCritterEntity.class, EntityDataSerializers.INT);


    // Override these methods
    protected abstract boolean isHealingItem(ItemStack itemStack);
    protected abstract int resetTicksUntilCanWork();
    protected abstract Pair<Item, Integer> getLoot();

    protected  int resetTicksUntilCanWork(int work) {
        return (int) ((double)work * CropCritters.CONFIG.critterWorkSpeedMultiplier);
    }

    // Override for more complex behaviours
    public boolean canWork() {return this.isTrusting();}
    public boolean isShaking() {return false;}

    @Nullable
    BlockPos targetPos;
    TargetWorkGoal targetWorkGoal;
    BlockPos nearestSoulRose;
    long ticksAlive = 0;

    public AbstractCropCritterEntity(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
        setPathfindingMalus(PathType.DAMAGE_OTHER, 0.0f);

        // Treat these as impassible
        setPathfindingMalus(PathType.TRAPDOOR, -1.0f);
        setPathfindingMalus(PathType.DOOR_WOOD_CLOSED, -1.0f);
        setPathfindingMalus(PathType.DOOR_OPEN, -1.0f);
        setPathfindingMalus(PathType.DOOR_IRON_CLOSED, -1.0f);
        setPathfindingMalus(PathType.WALKABLE_DOOR, -1.0f);
    }

    public void setTrusting(boolean trusting) {
        this.entityData.set(TRUSTING, trusting);
    }
    public boolean isTrusting() {
        return this.entityData.get(TRUSTING);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Trusting", this.isTrusting());
        tag.putInt("TicksUntilCanWork", this.getTicksUntilCanWork());
        tag.putLong("TicksAlive", this.ticksAlive);

        if (this.nearestSoulRose != null) tag.put("NearestSoulRose", NbtUtils.writeBlockPos(this.nearestSoulRose));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        this.setTrusting(tag.getBoolean("Trusting"));

        if (tag.contains("TicksUntilCanWork", Tag.TAG_INT)) {
            this.setTicksUntilCanWork(tag.getInt("TicksUntilCanWork"));
        } else {
            this.setTicksUntilCanWork(resetTicksUntilCanWork());
        }

        if (tag.contains("NearestSoulRose")) {
            this.nearestSoulRose = NbtUtils.readBlockPos(tag, "NearestSoulRose").orElse(null);
        } else {
            this.nearestSoulRose = null;
        }

        this.ticksAlive = tag.contains("TicksAlive") ? tag.getLong("TicksAlive") : 0L;

        this.targetPos = null;
    }

    @Override
    public boolean removeWhenFarAway(double distSqr) {
        return (!this.isTrusting()) && this.ticksAlive >= DESPAWN_DELAY_TICKS;
    }

    @Override
    public void checkDespawn() {
        if (this.tickCount < DESPAWN_DELAY_TICKS) {
            return;
        }
        super.checkDespawn();
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel world, AgeableMob entity) {return null;}

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        controllerRegistrar.add(
                new AnimationController<>(this, "Sit", test -> {
                    if ((this.entityData.get(DATA_FLAGS_ID) & 0x01) != 0) {
                        return (test.setAndContinue(SIT));
                    }
                    //test.controller().reset();
                    return PlayState.STOP;
                }),
                DefaultAnimations.genericWalkIdleController(this)
        );
    }

    protected void registerGoals() {
        net.minecraft.world.entity.ai.goal.TemptGoal temptGoal = new CritterTemptGoal(this, 0.6, (stack) -> stack.is(ModItems.LOST_SOUL), true);
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, temptGoal);
        this.goalSelector.addGoal(4, new AvoidEntityGoal<>(this, Animal.class, 10.0F, 1.2, 1.4, FARM_ANIMALS_FILTER::test));
        this.goalSelector.addGoal(6, new AvoidEntityGoal<>(this, Player.class, 10.0F, 1.2, 1.4, (entity) -> NOTICEABLE_PLAYER_FILTER.test(entity) && !this.isTrusting()));
        this.goalSelector.addGoal(12, new CritterWanderGoal(this));
        this.goalSelector.addGoal(20, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(20, new RandomLookAroundGoal(this));
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TRUSTING, false);
        builder.define(TICKS_UNTIL_CAN_WORK, 20 * 10);
    }

    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 1)
                .add(Attributes.FOLLOW_RANGE, 10);
    }

    @Override
    public void playAmbientSound() {
        if (this.getBoundingBox().getXsize() > 0.51) {
            // Big
            playSound(ModSounds.ENTITY_CRITTER_AMBIENT, 1F, 0.6F);
        } else {
            // Smol
            makeSound(ModSounds.ENTITY_CRITTER_AMBIENT);
        }
    }

    @Override
    protected void playHurtSound(DamageSource damageSource) {
        if (this.getBoundingBox().getXsize() > 0.51) {
            // Big
            playSound(ModSounds.ENTITY_CRITTER_LARGE, 1F, 1.1F);
            playSound(ModSounds.ENTITY_CRITTER_HURT, 1F, 0.6F);
        } else {
            // Smol
            makeSound(ModSounds.ENTITY_CRITTER_HURT);
        }
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        if (this.getBoundingBox().getXsize() > 0.51) {
            // Big
            playSound(ModSounds.ENTITY_CRITTER_LARGE, 1F, 1.1F);
            return ModSounds.ENTITY_CRITTER_DEATH;
        } else {
            // Smol
            return ModSounds.ENTITY_CRITTER_DEATH;
        }
    }

    @Override
    protected void spawnTamingParticles(boolean positive) {
        ParticleOptions particleEffect = ModParticles.SOUL_HEART;
        if (!positive) {
            particleEffect = ParticleTypes.SMOKE;
        }

        for(int i = 0; i < 3; ++i) {
            double d = this.random.nextGaussian() * 0.02;
            double e = this.random.nextGaussian() * 0.02;
            double f = this.random.nextGaussian() * 0.02;
            this.level().addParticle(particleEffect, this.getRandomX(1.0F), this.getRandomY() + (double)0.5F, this.getRandomZ(1.0F), d, e, f);
        }

    }

    @Override
    protected PathNavigation createNavigation(Level world) {
        GroundPathNavigation mobNavigation = new GroundPathNavigation(this, world);
        mobNavigation.setCanFloat(true);
        return mobNavigation;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    public @Nullable BlockPos getTargetPos() {
        return targetPos;
    }

    public void setTargetPos(@Nullable BlockPos targetPos) {
        this.targetPos = targetPos;
    }

    public int getTicksUntilCanWork() {
        return this.entityData.get(TICKS_UNTIL_CAN_WORK);
    }

    public void setTicksUntilCanWork(int ticksUntilCanWork) {
        this.entityData.set(TICKS_UNTIL_CAN_WORK, ticksUntilCanWork);
    }

    @Override
    public boolean shouldTryTeleportToOwner() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || source.is(DamageTypes.CACTUS) || source.is(DamageTypes.SWEET_BERRY_BUSH)) {
            return false;
        } else {
            if (this.targetWorkGoal != null) this.targetWorkGoal.cancel();
            if (source.getEntity() instanceof Player && source.getWeaponItem() != null && source.getWeaponItem().is(ItemTags.HOES)) amount *= 3;
            return super.hurt(source, amount);
        }
    }

    @Override
    protected void dropAllDeathLoot(ServerLevel world, DamageSource damageSource) {
        dropAllDeathLoot(world, damageSource, 1);
    }

    protected void dropAllDeathLoot(ServerLevel world, DamageSource damageSource, int baseQuantity) {
        Pair<Item, Integer> loot = getLoot();
        int quantity = baseQuantity;
        if (loot.getSecond() > 1 && damageSource.getEntity() instanceof Player) {
            boolean withHoe = damageSource.getWeaponItem() != null && damageSource.getWeaponItem().is(ItemTags.HOES);
            if (withHoe) quantity = world.getRandom().nextInt(loot.getSecond()) + 1;
        }
        ItemStack toDrop = new ItemStack(loot.getFirst(), quantity);
        this.spawnAtLocation(toDrop);
        this.dropExperience(damageSource.getEntity());
    }

    @Override
    protected int getBaseExperienceReward() {
        return super.getBaseExperienceReward() + (this.isTrusting() ? 3 : 0);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide() && !this.isTame()) {
            this.ticksAlive++;
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        handleTicksUntilCanWork();
    }

    protected void handleTicksUntilCanWork() {
        int t = getTicksUntilCanWork();
        if (t > 0) setTicksUntilCanWork(t - 1);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide()) {
            ItemStack itemStack = player.getItemInHand(hand);
            if (itemStack.is(ModItems.LOST_SOUL) && !this.isTrusting()) {
                this.usePlayerItem(player, hand, itemStack);
                this.tryTame(player);
                this.setPersistenceRequired();
                return InteractionResult.SUCCESS;
            } else if (this.isHealingItem(itemStack) && (this.getHealth() < this.getMaxHealth())) {
                this.usePlayerItem(player, hand, itemStack);
                this.heal(4.f);
                this.level().broadcastEntityEvent(this, (byte)7);
                this.setPersistenceRequired();
                return InteractionResult.SUCCESS;
            } else if (itemStack.is(ModItems.SEED_BAR) && this.isTrusting()) {
                boolean didSomething = false;
                if (this.getHealth() < this.getMaxHealth()) {
                    this.heal(4.f);
                    didSomething = true;
                }
                if (this.getTicksUntilCanWork() > 20) {
                    this.setTicksUntilCanWork(10);
                    didSomething = true;
                }
                if (didSomething) {
                    this.usePlayerItem(player, hand, itemStack);
                    this.level().broadcastEntityEvent(this, (byte)7);
                    return InteractionResult.SUCCESS;
                }
                return InteractionResult.PASS;
            }
        }

        return InteractionResult.PASS;
    }

    protected void tryTame(Player player) {
        if (this.random.nextInt(2) == 0) {
            this.setTrusting(true);
            this.tame(player);
            this.level().broadcastEntityEvent(this, (byte)7);
            float newHealth = this.getMaxHealth() * 2F;
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(newHealth);
            this.setHealth(newHealth);
        } else {
            this.level().broadcastEntityEvent(this, (byte)6);
        }
    }

    public void clearTargetPos() {
        this.targetPos = null;
        this.setTicksUntilCanWork(resetTicksUntilCanWork());
    }

    public boolean isInsideSoulRoseArea(BlockPos pos) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return false;
        }

        AffectorPositions affectors = CropCritters.getAffectorPositions(serverLevel);

        for (TypedBlockArea area : affectors.getAffectorsInSection(pos)) {
            BlockPos rosePos = area.position();

            BlockState state = serverLevel.getBlockState(rosePos);
            if (!state.is(ModBlocks.SOUL_ROSE)) continue;

            int radius = 4 + (int) SoulRoseBlockEntity.levelToRadius(state.getOptionalValue(SoulRoseBlock.LEVEL).orElse(28));

            if (rosePos.distSqr(pos) < radius * radius) {
                return true;
            }
        }

        return false;
    }

    public @Nullable BlockPos nearestSoulRose() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }

        if (this.nearestSoulRose != null) {
            double distance = this.nearestSoulRose.distSqr(this.blockPosition());

            if (distance <= 4096 && serverLevel.getBlockState(this.nearestSoulRose).is(ModBlocks.SOUL_ROSE)) {
                return this.nearestSoulRose;
            }

            this.nearestSoulRose = null;
        }

        AffectorPositions affectors = CropCritters.getAffectorPositions(serverLevel);

        BlockPos closest = null;
        double closestDistance = 4096;

        for (TypedBlockArea area : affectors.getAffectorsInSection(this.blockPosition())) {
            double distance = area.position().distSqr(this.blockPosition());

            if (distance < closestDistance) {
                closest = area.position();
                closestDistance = distance;
            }
        }

        this.nearestSoulRose = closest;
        return closest;
    }

}