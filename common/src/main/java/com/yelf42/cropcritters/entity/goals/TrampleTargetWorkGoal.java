package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.entity.PoisonousPotatoCritterEntity;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

public class TrampleTargetWorkGoal extends TargetWorkGoal {


    public TrampleTargetWorkGoal(PoisonousPotatoCritterEntity poisonousPotatoCritterEntity) {
        super(poisonousPotatoCritterEntity);
    }

    @Override
    protected Predicate<BlockState> getTargetBlockFilter() {
        return (blockState -> (blockState.getBlock() instanceof CropBlock));
    }

    @Override
    public int getTargetOffset() {
        return 0;
    }

    @Override
    public void completeTargetGoal() {
        if (abstractCropCritterEntity.level().isClientSide() || abstractCropCritterEntity.getTargetPos() == null) return;
        BlockState target = abstractCropCritterEntity.level().getBlockState(abstractCropCritterEntity.getTargetPos());
        abstractCropCritterEntity.jumpFromGround();
        ((PoisonousPotatoCritterEntity) abstractCropCritterEntity).setDestroyFarmland(17);
        ((PoisonousPotatoCritterEntity) abstractCropCritterEntity).setDestroyFarmlandPos(abstractCropCritterEntity.getTargetPos().below());
        ((PoisonousPotatoCritterEntity) abstractCropCritterEntity).setLastTargetMature((target.getBlock() instanceof CropBlock cropBlock && cropBlock.isMaxAge(target)));
    }

}
