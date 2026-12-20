package com.yelf42.cropcritters.entity;

import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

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