package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.entity.CocoaCritterEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;
import java.util.List;

public class PickupItemGoal extends Goal {
    private final CocoaCritterEntity cocoaCritterEntity;

    public PickupItemGoal(CocoaCritterEntity cocoaCritterEntity) {
        this.cocoaCritterEntity = cocoaCritterEntity;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    public boolean canUse() {
        if (!cocoaCritterEntity.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) return false;
        if (cocoaCritterEntity.getRandom().nextInt(reducedTickDelay(10)) != 0) {
            return false;
        } else {
            List<ItemEntity> list = cocoaCritterEntity.level().getEntitiesOfClass(ItemEntity.class, cocoaCritterEntity.getBoundingBox().inflate(8.0F, 8.0F, 8.0F), CocoaCritterEntity.PICKABLE_DROP_FILTER);
            return !list.isEmpty();
        }
    }

    public void tick() {
        List<ItemEntity> list = cocoaCritterEntity.level().getEntitiesOfClass(ItemEntity.class, cocoaCritterEntity.getBoundingBox().inflate(8.0F, 8.0F, 8.0F), CocoaCritterEntity.PICKABLE_DROP_FILTER);
        ItemStack itemStack = cocoaCritterEntity.getItemBySlot(EquipmentSlot.MAINHAND);
        if (itemStack.isEmpty() && !list.isEmpty()) {
            moveTowardsItem(list);
        }
    }

    public void start() {
        List<ItemEntity> list = cocoaCritterEntity.level().getEntitiesOfClass(ItemEntity.class, cocoaCritterEntity.getBoundingBox().inflate(8.0F, 8.0F, 8.0F), CocoaCritterEntity.PICKABLE_DROP_FILTER);
        if (!list.isEmpty()) {
            moveTowardsItem(list);
        }
    }

    private void moveTowardsItem(List<ItemEntity> list) {
        cocoaCritterEntity.getNavigation().moveTo(list.get(cocoaCritterEntity.getRandom().nextInt(list.size())), 1.2F);

    }
}
