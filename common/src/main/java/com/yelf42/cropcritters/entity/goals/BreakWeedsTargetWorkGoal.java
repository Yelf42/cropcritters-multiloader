package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.CropCritters;
import com.yelf42.cropcritters.blocks.StrangleFern;
import com.yelf42.cropcritters.entity.AbstractCropCritterEntity;
import com.yelf42.cropcritters.registry.ModBlocks;
import com.yelf42.cropcritters.registry.ModSounds;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

public class BreakWeedsTargetWorkGoal extends TargetWorkGoal {

    public BreakWeedsTargetWorkGoal(AbstractCropCritterEntity abstractCropCritterEntity) {
        super(abstractCropCritterEntity);
    }

    @Override
    protected Predicate<BlockState> getTargetBlockFilter() {
        return (blockState -> (blockState.is(CropCritters.WEEDS) && !blockState.is(ModBlocks.STRANGLE_FERN))
                || (blockState.is(ModBlocks.STRANGLE_FERN) && blockState.getOptionalValue(StrangleFern.AGE).orElse(5) >= 2)
                || blockState.is(Blocks.DEAD_BUSH));
    }

    @Override
    public int getTargetOffset() {return 0;}

    @Override
    public void completeTargetGoal() {
        if (abstractCropCritterEntity.getTargetPos() == null) return;
        abstractCropCritterEntity.playSound(ModSounds.ENTITY_CRITTER_SHEAR, 1.0F, 1.0F);
        abstractCropCritterEntity.level().levelEvent(abstractCropCritterEntity, 2001, abstractCropCritterEntity.getTargetPos(), Block.getId(abstractCropCritterEntity.level().getBlockState(abstractCropCritterEntity.getTargetPos())));
        abstractCropCritterEntity.level().setBlock(abstractCropCritterEntity.getTargetPos(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL_IMMEDIATE);
    }

}
