package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.entity.AbstractCropCritterEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class CritterWanderGoal extends Goal {
    private final AbstractCropCritterEntity abstractCropCritterEntity;

    public CritterWanderGoal(AbstractCropCritterEntity abstractCropCritterEntity) {
        super();
        this.abstractCropCritterEntity = abstractCropCritterEntity;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    public boolean canUse() {
        return abstractCropCritterEntity.getNavigation().isDone() && abstractCropCritterEntity.getRandom().nextInt(10) == 0;
    }

    public boolean canContinueToUse() {
        return abstractCropCritterEntity.getNavigation().isInProgress();
    }

    public void start() {
        Vec3 targetPos = this.findPos();
        if (targetPos != null) {
            abstractCropCritterEntity.getNavigation().moveTo(abstractCropCritterEntity.getNavigation().createPath(BlockPos.containing(targetPos), 1), 0.8F);
        }
    }

    public void stop() {
        abstractCropCritterEntity.getNavigation().stop();
        super.stop();
    }

    // Watch for possible performance hits
    private @Nullable Vec3 findPos() {
        BlockPos nearestRose = abstractCropCritterEntity.nearestSoulRose();

        if (nearestRose == null) {
            return DefaultRandomPos.getPos(abstractCropCritterEntity, 10, 7);
        }

        if (!abstractCropCritterEntity.isInsideSoulRoseArea(abstractCropCritterEntity.blockPosition())) {
            return DefaultRandomPos.getPosTowards(
                    abstractCropCritterEntity,
                    10,
                    7,
                    Vec3.atCenterOf(nearestRose),
                    Math.PI / 16.0
            );
        }

        for (int i = 0; i < 7; i++) {
            Vec3 candidate = DefaultRandomPos.getPos(abstractCropCritterEntity, 10, 7);

            if (candidate != null && abstractCropCritterEntity.isInsideSoulRoseArea(BlockPos.containing(candidate))) {
                return candidate;
            }
        }

        return DefaultRandomPos.getPos(abstractCropCritterEntity, 10, 7);
    }
}
