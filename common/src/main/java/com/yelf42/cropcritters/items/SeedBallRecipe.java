package com.yelf42.cropcritters.items;

import com.yelf42.cropcritters.registry.ModComponents;
import com.yelf42.cropcritters.registry.ModItems;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import com.yelf42.cropcritters.CropCritters;

import java.util.ArrayList;
import java.util.List;

public class SeedBallRecipe extends CustomRecipe {

    public SeedBallRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level world) {
        if (input.ingredientCount() != 9 || input.height() != 3 || input.width() != 3) return false;
        if (!input.getItem(1,1).is(Items.MUD)) return false;

        for (int i = 0; i < 3; i++){
            for (int j = 0; j < 3; j++) {
                if (i == 1 && j == 1) continue;
                ItemStack is = input.getItem(i,j);

                if (!is.is(Items.POISONOUS_POTATO) && validItem(is) == null) return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = new ItemStack(ModItems.SEED_BALL, 8);

        List<ResourceLocation> usedSeeds = new ArrayList<>();
        int poisonousPotatoes = 0;

        for (int i = 0; i < 3; i++){
            for (int j = 0; j < 3; j++) {
                ItemStack is = input.getItem(i,j);
                if (is.is(Items.POISONOUS_POTATO)) {
                    poisonousPotatoes += 1;
                } else {
                    ResourceLocation id = validItem(is);
                    if (id != null) {
                        if (!usedSeeds.contains(id)) usedSeeds.add(id);
                    }
                }
            }
        }

        result.set(ModComponents.POISONOUS_SEED_BALL, new ModComponents.PoisonousComponent(poisonousPotatoes));

        result.set(ModComponents.SEED_TYPES, new ModComponents.SeedTypesComponent(usedSeeds));
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int i, int i1) {
        return i * i1 >= 9;
    }

    private static ResourceLocation validItem(ItemStack stack) {
        if (!stack.is(CropCritters.ILLEGAL_SEED_BALL_PLANTS)
                && stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof BushBlock) {
            return BuiltInRegistries.BLOCK.getKey(blockItem.getBlock());
        }
        return null;
    }

    @Override
    public RecipeSerializer<SeedBallRecipe> getSerializer() {
        return ModItems.SEED_BALL_RECIPE;
    }
}
