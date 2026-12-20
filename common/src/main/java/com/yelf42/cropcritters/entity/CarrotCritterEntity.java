package com.yelf42.cropcritters.entity;

import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class CarrotCritterEntity extends GeneralistCropCritterEntity {

    public CarrotCritterEntity(EntityType<? extends TamableAnimal> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    GeneralistWorkType getDefaultWorkType() {
        return GeneralistWorkType.TILLING;
    }

    @Override
    protected Pair<Item, Integer> getLoot() {
        return new Pair<>(Items.CARROT, 6);
    }

    @Override
    protected boolean isHealingItem(ItemStack itemStack) {
        return itemStack.is(Items.CARROT) || itemStack.is(Items.GOLDEN_CARROT);
    }
}