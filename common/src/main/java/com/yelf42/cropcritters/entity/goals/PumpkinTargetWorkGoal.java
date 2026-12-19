package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.blocks.SoulFarmland;
import com.yelf42.cropcritters.entity.PumpkinCritterEntity;
import com.yelf42.cropcritters.entity.SeedBallProjectileEntity;
import com.yelf42.cropcritters.registry.ModItems;
import com.yelf42.cropcritters.registry.ModSounds;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Optional;
import java.util.function.Predicate;

public class PumpkinTargetWorkGoal extends TargetWorkGoal {
    public PumpkinTargetWorkGoal(PumpkinCritterEntity pumpkinCritterEntity) {
        super(pumpkinCritterEntity);
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public void start() {
        super.start();
        this.nextTarget = Vec3.atBottomCenterOf(abstractCropCritterEntity.getTargetPos()).add(0.0F, getTargetOffset(), 0.0F);
    }

    @Override
    public void tick() {
        if (abstractCropCritterEntity.getTargetPos() != null) {
            ++this.ticks;
            if (this.ticks > 600 || !(isAttractive(abstractCropCritterEntity.getTargetPos()))) {
                abstractCropCritterEntity.clearTargetPos();
            } else {
                if (this.nextTarget.distanceToSqr(abstractCropCritterEntity.position()) > (double) 16.0F) {
                    this.moveToNextTarget();
                } else {
                    abstractCropCritterEntity.getNavigation().stop();
                    abstractCropCritterEntity.setYBodyRot((float) Mth.rotLerp(0.3, abstractCropCritterEntity.getVisualRotationYInDegrees(), targetYaw(this.nextTarget)));
                    boolean bl2 = Mth.abs(Mth.wrapDegrees(abstractCropCritterEntity.getVisualRotationYInDegrees() - targetYaw(this.nextTarget))) < 5F;
                    if (bl2) {
                        abstractCropCritterEntity.getLookControl().setLookAt(this.nextTarget);
                        completeTargetGoal();
                        abstractCropCritterEntity.clearTargetPos();
                    }
                }
            }
        }
    }

    protected float targetYaw(Vec3 target) {
        Vec3 d = target.subtract(abstractCropCritterEntity.position());
        return (float) (Mth.atan2(d.z, d.x) * (180.0 / Math.PI)) - 90.0F;
    }

    @Override
    protected Optional<BlockPos> getTargetBlock() {
        Iterable<BlockPos> iterable = BlockPos.withinManhattan(abstractCropCritterEntity.blockPosition(), 12, 2, 12);
        Long2LongOpenHashMap long2LongOpenHashMap = new Long2LongOpenHashMap();

        for (BlockPos blockPos : iterable) {
            long l = this.unreachableTargetsPosCache.getOrDefault(blockPos.asLong(), Long.MIN_VALUE);
            if (abstractCropCritterEntity.level().getGameTime() < l) {
                long2LongOpenHashMap.put(blockPos.asLong(), l);
            } else if (isAttractive(blockPos)) {
                if (blockPos.closerToCenterThan(abstractCropCritterEntity.position(), 1.3)) {
                    return Optional.of(blockPos);
                }
                Path path = abstractCropCritterEntity.getNavigation().createPath(blockPos, reachRange());
                if (path != null && path.canReach() && !blockPos.closerToCenterThan(abstractCropCritterEntity.position(), 3)) {
                    return Optional.of(blockPos);
                }

                long2LongOpenHashMap.put(blockPos.asLong(), abstractCropCritterEntity.level().getGameTime() + 600L);
            }
        }

        this.unreachableTargetsPosCache = long2LongOpenHashMap;
        return Optional.empty();
    }

    @Override
    public int reachRange() {
        return 0;
    }

    @Override
    protected Predicate<BlockState> getTargetBlockFilter() {
        return (blockState -> blockState.getBlock() instanceof FarmBlock || blockState.getBlock() instanceof SoulFarmland);
    }

    @Override
    public int getTargetOffset() {return 1;}

    @Override
    public void completeTargetGoal() {
        if (abstractCropCritterEntity.getTargetPos() == null) return;
        abstractCropCritterEntity.triggerAnim("plant_controller", "plant");
        Vec3 dir = abstractCropCritterEntity.getLookAngle();
        Level world = abstractCropCritterEntity.level();
        if (world instanceof ServerLevel serverWorld) {
            ItemStack held = abstractCropCritterEntity.getItemBySlot(EquipmentSlot.MAINHAND);
            ItemStack itemStack = held.isEmpty() ? new ItemStack(ModItems.SEED_BALL) : held;
            float dist = (float) abstractCropCritterEntity.position().distanceTo(Vec3.atCenterOf(abstractCropCritterEntity.getTargetPos()));
            SeedBallProjectileEntity spitSeed = new SeedBallProjectileEntity(serverWorld, abstractCropCritterEntity, itemStack, 1);
            spitSeed.shoot(dir.x, 1.8F, dir.z, 0.4F * (dist / 5.0F), 0.0F);
            abstractCropCritterEntity.level().addFreshEntity(spitSeed);
        }
        abstractCropCritterEntity.playSound(ModSounds.ENTITY_CRITTER_SPIT, 2.0F, 0.4F / (abstractCropCritterEntity.getRandom().nextFloat() * 0.4F + 0.8F));
    }
}
