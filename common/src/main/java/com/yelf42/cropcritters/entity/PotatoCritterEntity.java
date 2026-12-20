package com.yelf42.cropcritters.entity;

import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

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