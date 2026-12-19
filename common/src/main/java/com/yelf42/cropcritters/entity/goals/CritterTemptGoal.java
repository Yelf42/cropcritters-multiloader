package com.yelf42.cropcritters.entity.goals;

import com.yelf42.cropcritters.entity.AbstractCropCritterEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public class CritterTemptGoal extends net.minecraft.world.entity.ai.goal.TemptGoal {
    @Nullable
    private Player player;
    private final AbstractCropCritterEntity critter;

    public CritterTemptGoal(AbstractCropCritterEntity critter, double speed, Predicate<ItemStack> foodPredicate, boolean canBeScared) {
        super(critter, speed, foodPredicate, canBeScared);
        this.critter = critter;
    }

    protected boolean canScare() {
        return (this.player == null || !this.player.equals(this.player)) && super.canScare();
    }

    public boolean canUse() {
        return super.canUse() && !this.critter.isTrusting();
    }
}
