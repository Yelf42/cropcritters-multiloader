package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.CropCritters;
import com.yelf42.cropcritters.entity.AbstractCropCritterEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Monster;

public class MelonActiveTargetGoal extends NearestAttackableTargetGoal<LivingEntity> {

    private final AbstractCropCritterEntity abstractCropCritterEntity;

    public MelonActiveTargetGoal(AbstractCropCritterEntity abstractCropCritterEntity) {
        super(abstractCropCritterEntity, LivingEntity.class, 10, true, false, (entity) -> (!(entity.getType().is(CropCritters.CROP_CRITTERS))));
        this.abstractCropCritterEntity = abstractCropCritterEntity;
    }

    @Override
    protected void findTarget() {
        if (this.mob.level() instanceof ServerLevel serverLevel) {
            this.target = serverLevel.getNearestEntity(this.mob.level().getEntitiesOfClass(this.targetType, this.getTargetSearchArea(this.getFollowDistance()), (livingEntity) -> true), this.getAndUpdateTargetPredicate(), this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
        }
    }

    private TargetingConditions getAndUpdateTargetPredicate() {
        return this.targetConditions.range(this.getFollowDistance());
    }

    @Override
    public boolean canUse() {
        return super.canUse() && (!abstractCropCritterEntity.isTrusting() || this.target instanceof Monster);
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && (!abstractCropCritterEntity.isTrusting() || this.target instanceof Monster);
    }
}
