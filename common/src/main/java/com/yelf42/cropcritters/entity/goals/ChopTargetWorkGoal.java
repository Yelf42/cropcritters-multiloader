package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.CropCritters;
import com.yelf42.cropcritters.entity.AbstractCropCritterEntity;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class ChopTargetWorkGoal extends TargetWorkGoal {
    public ChopTargetWorkGoal(AbstractCropCritterEntity abstractCropCritterEntity) {
        super(abstractCropCritterEntity);
    }

    @Override
    public double canCompleteGoalDistance() {
        return 2;
    }

    @Override
    public int reachRange() {
        return 2;
    }

    @Override
    public void completeTargetGoal() {
        if (abstractCropCritterEntity.getTargetPos() == null
                || abstractCropCritterEntity.level().isClientSide()) return;

        ServerLevel world = (ServerLevel) abstractCropCritterEntity.level();
        BlockState state = world.getBlockState(abstractCropCritterEntity.getTargetPos());
        if (!getTargetBlockFilter().test(state)) return;

        LootParams.Builder builder = (new LootParams.Builder(world)).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(abstractCropCritterEntity.getTargetPos())).withParameter(LootContextParams.TOOL, ItemStack.EMPTY);
        List<ItemStack> items = state.getDrops(builder);
        if (items.isEmpty()) return;

        items.forEach((stack) -> {
            Block.popResource(world, abstractCropCritterEntity.getTargetPos(), stack);
        });

        world.levelEvent(abstractCropCritterEntity, 2001, abstractCropCritterEntity.getTargetPos(), Block.getId(state));
        world.setBlock(abstractCropCritterEntity.getTargetPos(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected Predicate<BlockState> getTargetBlockFilter() {
        return (blockState -> blockState.is(CropCritters.CHOPPABLE_BLOCKS));
    }

    @Override
    public int getTargetOffset() {
        return 0;
    }

    @Override
    public boolean isAttractive(BlockPos pos) {
        BlockState target = abstractCropCritterEntity.level().getBlockState(pos);
        return this.getTargetBlockFilter().test(target);
    }
}
