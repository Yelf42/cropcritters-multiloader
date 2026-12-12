package com.yelf42.cropcritters.entity;

import com.mojang.datafixers.util.Pair;
import com.yelf42.cropcritters.entity.goals.BreakWeedsTargetWorkGoal;
import com.yelf42.cropcritters.entity.goals.TrampleTargetWorkGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import com.yelf42.cropcritters.CropCritters;
import com.yelf42.cropcritters.registry.ModBlocks;
import com.yelf42.cropcritters.blocks.StrangleFern;
import com.yelf42.cropcritters.registry.ModSounds;

import java.util.function.Predicate;

public class WheatCritterEntity extends GeneralistCropCritterEntity {
    public WheatCritterEntity(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    GeneralistWorkType getDefaultWorkType() {
        return GeneralistWorkType.WEED_BREAKING;
    }

    @Override
    protected Pair<Item, Integer> getLoot() {
        return new Pair<>(Items.WHEAT, 4);
    }

    @Override
    protected boolean isHealingItem(ItemStack itemStack) {
        return itemStack.is(Items.WHEAT) || itemStack.is(Items.WHEAT_SEEDS);
    }
}
