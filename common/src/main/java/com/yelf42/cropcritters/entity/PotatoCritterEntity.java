package com.yelf42.cropcritters.entity;

import com.mojang.datafixers.util.Pair;
import com.yelf42.cropcritters.config.TillingBlockMapping;
import com.yelf42.cropcritters.entity.goals.HarrowTargetWorkGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import com.yelf42.cropcritters.registry.ModSounds;

import java.util.function.Predicate;

public class PotatoCritterEntity extends GeneralistCropCritterEntity {
    public PotatoCritterEntity(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    GeneralistWorkType getDefaultWorkType() {
        return GeneralistWorkType.HARROWING;
    }

    @Override
    protected Pair<Item, Integer> getLoot() {
        return new Pair<>(Items.POTATO, 6);
    }

    @Override
    protected boolean isHealingItem(ItemStack itemStack) {
        return itemStack.is(Items.POTATO) || itemStack.is(Items.BAKED_POTATO);
    }
}
