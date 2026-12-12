package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.entity.AbstractCropCritterEntity;
import com.yelf42.cropcritters.entity.NetherWartCritterEntity;
import com.yelf42.cropcritters.registry.ModBlocks;
import com.yelf42.cropcritters.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

public class NetherWartTargetWorkGoal extends TargetWorkGoal{
    public NetherWartTargetWorkGoal(NetherWartCritterEntity netherWartCritterEntity) {
        super(netherWartCritterEntity);
    }

    @Override
    protected Predicate<BlockState> getTargetBlockFilter() {
        return (blockState -> blockState.is(Blocks.SOUL_SOIL)
                || blockState.is((Blocks.SOUL_SAND))
                || blockState.is(ModBlocks.SOUL_FARMLAND)
                || blockState.is(Blocks.BLACKSTONE));
    }

    @Override
    public boolean isAttractive(BlockPos pos) {
        BlockState target = abstractCropCritterEntity.level().getBlockState(pos);
        BlockState above = abstractCropCritterEntity.level().getBlockState(pos.above());
        return this.getTargetBlockFilter().test(target) && (above.isAir() || (above.getBlock() instanceof VegetationBlock && !above.hasProperty(DoublePlantBlock.HALF) && !(above.getBlock() instanceof NetherWartBlock)));
    }

    @Override
    public int getTargetOffset() {return 1;}

    @Override
    public void completeTargetGoal() {
        if (abstractCropCritterEntity.getTargetPos() == null) return;
        BlockState target = abstractCropCritterEntity.level().getBlockState(abstractCropCritterEntity.getTargetPos());
        if (target.is(Blocks.SOUL_SAND) || target.is(Blocks.SOUL_SOIL) || target.is(ModBlocks.SOUL_FARMLAND)) {
            abstractCropCritterEntity.playSound(SoundEvents.SOUL_SAND_PLACE, 1.0F, 1.0F);
            abstractCropCritterEntity.level().setBlock(abstractCropCritterEntity.getTargetPos().above(), Blocks.NETHER_WART.defaultBlockState(), Block.UPDATE_ALL_IMMEDIATE);
            ((ServerLevel)abstractCropCritterEntity.level()).sendParticles(ModParticles.SOUL_GLINT, abstractCropCritterEntity.getTargetPos().getX() + 0.5, abstractCropCritterEntity.getTargetPos().getY() + 1.0, abstractCropCritterEntity.getTargetPos().getZ() + 0.5, 10, 0.5, 0.5, 0.5, 0.0);
            abstractCropCritterEntity.discard();
        } else {
            ((NetherWartCritterEntity) abstractCropCritterEntity).explode();
        }
    }
}
