package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.config.TillingBlockMapping;
import com.yelf42.cropcritters.entity.AbstractCropCritterEntity;
import com.yelf42.cropcritters.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

public class TillTargetWorkGoal extends TargetWorkGoal{
    public TillTargetWorkGoal(AbstractCropCritterEntity abstractCropCritterEntity) {
        super(abstractCropCritterEntity);
    }

    @Override
    public void completeTargetGoal() {
        if (abstractCropCritterEntity.getTargetPos() == null) return;
        abstractCropCritterEntity.playSound(ModSounds.ENTITY_CRITTER_TILL, 1.0F, 1.0F);
        BlockState target = abstractCropCritterEntity.level().getBlockState(abstractCropCritterEntity.getTargetPos());
        BlockState farmland = TillingBlockMapping.CARROT_INSTANCE.getTillingMapping(target).orElse(null);
        if (farmland == null) return;
        Block.pushEntitiesUp(target, farmland, abstractCropCritterEntity.level(), abstractCropCritterEntity.getTargetPos());
        abstractCropCritterEntity.level().setBlock(abstractCropCritterEntity.getTargetPos(), farmland, Block.UPDATE_ALL_IMMEDIATE);
        abstractCropCritterEntity.level().levelEvent(abstractCropCritterEntity, 2001, abstractCropCritterEntity.getTargetPos(), Block.getId(abstractCropCritterEntity.level().getBlockState(abstractCropCritterEntity.getTargetPos())));
    }

    @Override
    protected Predicate<BlockState> getTargetBlockFilter() {
        return (TillingBlockMapping.CARROT_INSTANCE::canTill);
    }

    @Override
    public int getTargetOffset() {
        return 1;
    }

    @Override
    public boolean isAttractive(BlockPos pos) {
        BlockState target = abstractCropCritterEntity.level().getBlockState(pos);
        BlockState above = abstractCropCritterEntity.level().getBlockState(pos.above());
        return this.getTargetBlockFilter().test(target) && (above.isAir() || above.getBlock() instanceof VegetationBlock);
    }
}
