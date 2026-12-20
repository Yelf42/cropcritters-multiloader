package com.yelf42.cropcritters.entity;

import com.yelf42.cropcritters.entity.goals.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public enum GeneralistWorkType implements StringRepresentable {
    HARROWING("harrowing", tagMatch(ItemTags.SHOVELS), HarrowTargetWorkGoal::new),
    TILLING("tilling", tagMatch(ItemTags.HOES), TillTargetWorkGoal::new),
    CHOPPING("chopping", tagMatch(ItemTags.AXES), ChopTargetWorkGoal::new),
    WEED_BREAKING("weed_breaking", itemMatch(() -> Items.SHEARS), BreakWeedsTargetWorkGoal::new);

    private final String id;
    private final Predicate<ItemStack> toolMatcher;
    private final Function<GeneralistCropCritterEntity, TargetWorkGoal> goalFactory;

    public static final StringRepresentable.EnumCodec<GeneralistWorkType> CODEC = StringRepresentable.fromEnum(GeneralistWorkType::values);

    GeneralistWorkType(String id, Predicate<ItemStack> toolMatcher, Function<GeneralistCropCritterEntity, TargetWorkGoal> goalFactory) {
        this.id = id;
        this.toolMatcher = toolMatcher;
        this.goalFactory = goalFactory;
    }

    @Contract("_,!null->!null;_,null->_")
    public static @Nullable GeneralistWorkType byName(String name, @Nullable GeneralistWorkType def) {
        GeneralistWorkType result = CODEC.byName(name);
        return result != null ? result : def;
    }

    public TargetWorkGoal createGoal(GeneralistCropCritterEntity entity) {
        return goalFactory.apply(entity);
    }

    public boolean matchesItem(ItemStack stack) {
        return toolMatcher.test(stack);
    }

    public static Optional<GeneralistWorkType> fromItem(ItemStack stack) {
        return Arrays.stream(values())
                .filter(w -> w.matchesItem(stack))
                .findFirst();
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    private static Predicate<ItemStack> itemMatch(Supplier<Item> item) {
        return stack -> stack.is(item.get());
    }

    private static Predicate<ItemStack> tagMatch(TagKey<Item> tag) {
        return stack -> stack.is(tag);
    }
}
