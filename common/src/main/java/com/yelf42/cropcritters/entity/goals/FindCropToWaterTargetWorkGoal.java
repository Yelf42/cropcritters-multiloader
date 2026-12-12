package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.entity.MelonCritterEntity;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

public class FindCropToWaterTargetWorkGoal extends TargetWorkGoal {
    public FindCropToWaterTargetWorkGoal(MelonCritterEntity melonCritterEntity) {
        super(melonCritterEntity);
    }

    @Override
    protected Predicate<BlockState> getTargetBlockFilter() {
        return (blockState -> blockState.getBlock() instanceof CropBlock);
    }

    @Override
    public int getTargetOffset() {
        return 0;
    }

    @Override
    public void completeTargetGoal() {
        ((MelonCritterEntity) abstractCropCritterEntity).setWateringDuration(80);
    }
}
