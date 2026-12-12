package com.yelf42.cropcritters.entity;

import com.yelf42.cropcritters.CropCritters;
import com.yelf42.cropcritters.mixin.CropBlockAccessor;
import com.yelf42.cropcritters.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import com.yelf42.cropcritters.registry.ModComponents;
import com.yelf42.cropcritters.registry.ModItems;

import java.util.Arrays;
import java.util.List;

public class SeedBallProjectileEntity extends ThrowableItemProjectile {

    private static final List<Identifier> DefaultSeedTypes = Arrays.asList(BuiltInRegistries.BLOCK.getKey(Blocks.WHEAT), BuiltInRegistries.BLOCK.getKey(Blocks.CARROTS), BuiltInRegistries.BLOCK.getKey(Blocks.POTATOES), BuiltInRegistries.BLOCK.getKey(Blocks.BEETROOTS));

    private int range = 2;
    private int intangibleCooldown = 5;

    public SeedBallProjectileEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level world) {
        super(entityType, world);
    }

    public SeedBallProjectileEntity(double x, double y, double z, Level world, ItemStack stack) {
        super(ModEntities.SEED_BALL_PROJECTILE, x, y, z, world, stack);
    }

    public SeedBallProjectileEntity(ServerLevel serverWorld, LivingEntity livingEntity, ItemStack itemStack) {
        super(ModEntities.SEED_BALL_PROJECTILE, livingEntity, serverWorld, itemStack);
    }

    public SeedBallProjectileEntity(ServerLevel serverWorld, LivingEntity livingEntity, ItemStack itemStack, int range) {
        super(ModEntities.SEED_BALL_PROJECTILE, livingEntity, serverWorld, itemStack);
        this.range = range;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        super.addAdditionalSaveData(view);
        view.putInt("Range", this.range);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        super.readAdditionalSaveData(view);
        this.range = view.getIntOr("Range", 2);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SEED_BALL;
    }

    private ParticleOptions getParticleParameters() {
        ItemStack itemStack = this.getItem();
        return (itemStack.isEmpty() ? ParticleTypes.SPLASH : new ItemParticleOption(ParticleTypes.ITEM, itemStack.getItem()));
    }

    public void handleEntityEvent(byte status) {
        if (status == 3) {
            ParticleOptions particleEffect = this.getParticleParameters();
            for(int i = 0; i < 8; ++i) {
                this.level().addParticle(particleEffect, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public void tick() {
        this.intangibleCooldown--;
        super.tick();
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        if (this.intangibleCooldown > 0) return;

        Entity entity = entityHitResult.getEntity();
        boolean discard = false;
        if (entity instanceof LivingEntity livingEntity) {
            int p = this.getItem().getOrDefault(ModComponents.POISONOUS_SEED_BALL, new ModComponents.PoisonousComponent(0)).poisonStacks();
            if (p > 0) {
                livingEntity.addEffect((new MobEffectInstance(MobEffects.POISON, 20 * 6 * p, 0)));
                discard = true;
            }
        }

        if (entity instanceof Player player) {
            player.addEffect((new MobEffectInstance(MobEffects.BLINDNESS, 20 * 4, 0)));
            discard = true;
        }

        if (discard && !this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte)3);
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        if (this.intangibleCooldown > 0) return;

        BlockState state = this.level().getBlockState(hitResult.getBlockPos());
        this.onInsideBlock(state);
    }

    @Override
    protected void onInsideBlock(BlockState state) {
        Level world = this.level();
        if (!world.isClientSide()) {

            if (!state.blocksMotion()) return;

            List<Identifier> crops = this.getItem().getOrDefault(ModComponents.SEED_TYPES, new ModComponents.SeedTypesComponent(DefaultSeedTypes)).seedTypes();
            if (crops.isEmpty()) {
                this.discard();
                return;
            }

            Iterable<BlockPos> iterable = BlockPos.withinManhattan(this.blockPosition(), this.range, 3, this.range);
            for(BlockPos blockPos : iterable) {
                BlockState blockState = BuiltInRegistries.BLOCK.getValue(crops.get(this.random.nextInt(crops.size()))).defaultBlockState();
                BlockState replacing = world.getBlockState(blockPos);
                if ((world.getRandom().nextInt(2) == 0 || blockPos == this.blockPosition())
                        && configCanSurvive(blockState, blockPos, world)
                        && (replacing.isAir() || replacing.getFluidState().isSource())
                        && blockState.getFluidState().getType() == replacing.getFluidState().getType()) {
                    if (blockState.getBlock() instanceof DoublePlantBlock) {
                        DoublePlantBlock.placeAt(world, blockState, blockPos, Block.UPDATE_ALL);
                    } else {
                        world.setBlockAndUpdate(blockPos, blockState);
                    }
                }
            }
            world.broadcastEntityEvent(this, (byte)3);
            this.discard();
        }
    }

    // MAKE SURE strictCropPlacement ALLOWS PLACING ON SOUL_FARMLAND
    private boolean configCanSurvive(BlockState blockState, BlockPos blockPos, Level world) {
        if (CropCritters.CONFIG.strictCropPlacement && blockState.getBlock() instanceof CropBlock cropBlock) {
            return ((CropBlockAccessor) cropBlock).invokeMayPlaceOn(world.getBlockState(blockPos.below()), world, blockPos.below());
        }
        return blockState.canSurvive(world, blockPos);
    }
}
