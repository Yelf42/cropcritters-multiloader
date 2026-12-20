package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.entity.CocoaCritterEntity;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Optional;

public class DepositInHopperGoal extends Goal {
    private final CocoaCritterEntity cocoaCritterEntity;
    protected Long2LongOpenHashMap unreachableTargetsPosCache = new Long2LongOpenHashMap();
    protected int ticks;
    protected Vec3 nextTarget;

    public DepositInHopperGoal(CocoaCritterEntity cocoaCritterEntity) {
        this.cocoaCritterEntity = cocoaCritterEntity;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!cocoaCritterEntity.isTrusting() || cocoaCritterEntity.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty())
            return false;
        if (cocoaCritterEntity.validHopperPos()) return true;
        Optional<BlockPos> optional = this.getTargetBlock();
        if (optional.isPresent()) {
            cocoaCritterEntity.setHopperPos(optional.get());
            return true;
        }
        return false;
    }

    @Override
    public void start() {
        this.ticks = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return cocoaCritterEntity.validHopperPos() && !cocoaCritterEntity.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
    }

    @Override
    public void tick() {
        ++this.ticks;
        if (this.ticks > 300 || !cocoaCritterEntity.validHopperPos()) {
            cocoaCritterEntity.setHopperPos(null);
        } else {
            // validHopperPos() checks for null, ignore warning
            Vec3 vec3d = Vec3.atBottomCenterOf(cocoaCritterEntity.getHopperPos()).add(0.0F, 1, 0.0F);
            if (vec3d.distanceToSqr(cocoaCritterEntity.position()) > (double) 1.0F) {
                this.nextTarget = vec3d;
                this.moveToNextTarget();
            } else {
                if (this.nextTarget == null) {
                    this.nextTarget = vec3d;
                }

                boolean bl = cocoaCritterEntity.position().distanceTo(this.nextTarget) <= 0.5;
                if (!bl && this.ticks > 300) {
                    cocoaCritterEntity.setHopperPos(null);
                } else if (bl) {
                    ItemStack stack = cocoaCritterEntity.getItemBySlot(EquipmentSlot.MAINHAND);
                    cocoaCritterEntity.tryPutDown(stack, false);
                } else {
                    cocoaCritterEntity.getMoveControl().setWantedPosition(this.nextTarget.x(), this.nextTarget.y(), this.nextTarget.z(), 0.8F);
                }
            }
        }
    }

    protected void moveToNextTarget() {
        cocoaCritterEntity.getNavigation().moveTo(cocoaCritterEntity.getNavigation().createPath(this.nextTarget.x(), this.nextTarget.y(), this.nextTarget.z(), 0), 1.2F);
    }

    protected boolean checkHopper(BlockPos blockPos) {
        Level level = cocoaCritterEntity.level();
        return level.getBlockState(blockPos).is(Blocks.HOPPER)
                && level.getBlockState(blockPos.above()).isPathfindable(level, blockPos.above(), PathComputationType.LAND);
    }

    protected Optional<BlockPos> getTargetBlock() {
        Iterable<BlockPos> iterable = BlockPos.withinManhattan(cocoaCritterEntity.blockPosition(), 12, 2, 12);
        Long2LongOpenHashMap long2LongOpenHashMap = new Long2LongOpenHashMap();

        for (BlockPos blockPos : iterable) {
            long l = this.unreachableTargetsPosCache.getOrDefault(blockPos.asLong(), Long.MIN_VALUE);
            if (cocoaCritterEntity.level().getGameTime() < l) {
                long2LongOpenHashMap.put(blockPos.asLong(), l);
            } else if (checkHopper(blockPos)) {
                Path path = cocoaCritterEntity.getNavigation().createPath(blockPos, 0);
                if (path != null && path.canReach()) {
                    return Optional.of(blockPos);
                }
                long2LongOpenHashMap.put(blockPos.asLong(), cocoaCritterEntity.level().getGameTime() + 600L);
            }
        }
        this.unreachableTargetsPosCache = long2LongOpenHashMap;
        return Optional.empty();
    }

}
