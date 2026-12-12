package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.entity.AbstractCropCritterEntity;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Optional;
import java.util.function.Predicate;

public abstract class TargetWorkGoal extends Goal {
    protected final AbstractCropCritterEntity abstractCropCritterEntity;
    protected Long2LongOpenHashMap unreachableTargetsPosCache = new Long2LongOpenHashMap();
    protected boolean running;
    protected int ticks;
    protected Vec3 nextTarget;

    public TargetWorkGoal(AbstractCropCritterEntity abstractCropCritterEntity) {
        this.abstractCropCritterEntity = abstractCropCritterEntity;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    public void start() {
        this.running = true;
        this.ticks = 0;
    }

    public void stop() {
        this.running = false;
        abstractCropCritterEntity.getNavigation().stop();
        abstractCropCritterEntity.clearTargetPos();
    }

    @Override
    public boolean canUse() {
        if (abstractCropCritterEntity.getTicksUntilCanWork() > 0) return false;
        if (!abstractCropCritterEntity.canWork()) return false;
        Optional<BlockPos> optional = this.getTargetBlock();
        if (optional.isPresent()) {
            abstractCropCritterEntity.setTargetPos(optional.get());
            return true;
        } else {
            abstractCropCritterEntity.setTicksUntilCanWork(80);
            return false;
        }
    }

    @Override
    public boolean canContinueToUse() {
        return this.running && (abstractCropCritterEntity.getTargetPos() != null);
    }

    public void tick() {
        if (abstractCropCritterEntity.getTargetPos() != null) {
            ++this.ticks;
            if (this.ticks > 600 || !(isAttractive(abstractCropCritterEntity.getTargetPos()))) {
                abstractCropCritterEntity.clearTargetPos();
            } else {
                Vec3 vec3d = Vec3.atBottomCenterOf(abstractCropCritterEntity.getTargetPos()).add(0.0F, getTargetOffset(), 0.0F);
                if (vec3d.distanceToSqr(abstractCropCritterEntity.position()) > canCompleteGoalDistance() * canCompleteGoalDistance()) {
                    this.nextTarget = vec3d;
                    this.moveToNextTarget();
                } else {
                    completeTargetGoal();
                    abstractCropCritterEntity.clearTargetPos();
                }
            }
        }
    }

    protected void moveToNextTarget() {
        abstractCropCritterEntity.getNavigation().moveTo(abstractCropCritterEntity.getNavigation().createPath(this.nextTarget.x(), this.nextTarget.y(), this.nextTarget.z(), 0), 1F);
    }

    public void cancel() {
        this.running = false;
    }

    protected Optional<BlockPos> getTargetBlock() {
        Iterable<BlockPos> iterable = BlockPos.withinManhattan(abstractCropCritterEntity.blockPosition(), 6, 3, 6);
        Long2LongOpenHashMap long2LongOpenHashMap = new Long2LongOpenHashMap();

        for (BlockPos blockPos : iterable) {
            long l = this.unreachableTargetsPosCache.getOrDefault(blockPos.asLong(), Long.MIN_VALUE);
            if (abstractCropCritterEntity.level().getGameTime() < l) {
                long2LongOpenHashMap.put(blockPos.asLong(), l);
            } else if (isAttractive(blockPos)) {
                Path path = abstractCropCritterEntity.getNavigation().createPath(blockPos, reachRange());
                if (path != null && path.canReach()) {
                    return Optional.of(blockPos);
                }

                long2LongOpenHashMap.put(blockPos.asLong(), abstractCropCritterEntity.level().getGameTime() + 600L);
            }
        }

        this.unreachableTargetsPosCache = long2LongOpenHashMap;
        return Optional.empty();
    }

    public abstract void completeTargetGoal();
    protected abstract Predicate<BlockState> getTargetBlockFilter();
    public abstract int getTargetOffset();

    public int reachRange() {
        return 1;
    }

    public double canCompleteGoalDistance() {
        return 1.5;
    }

    public boolean isAttractive(BlockPos pos) {
        BlockState target = abstractCropCritterEntity.level().getBlockState(pos);
        BlockState above = abstractCropCritterEntity.level().getBlockState(pos.above());
        return this.getTargetBlockFilter().test(target) && (!target.blocksMotion() || above.is(Blocks.AIR));
    }
}
