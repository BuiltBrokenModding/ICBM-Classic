package icbm.classic.mods.jei;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapelessRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class DynamicCraftingRecipe extends ShapelessRecipe {

    private final ItemStack base;
    private final List<ItemStack> payloadOptions;
    private final List<ItemStack> outputOptions;

    DynamicCraftingRecipe(ResourceLocation id, ItemStack base, List<ItemStack> payloadOptions, List<ItemStack> outputOptions) {
        super(id, "", outputOptions.get(0), createIngredients(base, payloadOptions));
        this.base = base.copy();
        this.payloadOptions = copyStacks(payloadOptions);
        this.outputOptions = copyStacks(outputOptions);
    }

    ItemStack getBase() {
        return base.copy();
    }

    List<ItemStack> getPayloadOptions() {
        return copyStacks(payloadOptions);
    }

    List<ItemStack> getOutputOptions() {
        return copyStacks(outputOptions);
    }

    private static NonNullList<Ingredient> createIngredients(ItemStack base, List<ItemStack> payloadOptions) {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(Ingredient.fromStacks(base));
        ingredients.add(Ingredient.fromStacks(payloadOptions.toArray(new ItemStack[payloadOptions.size()])));
        return ingredients;
    }

    private static List<ItemStack> copyStacks(List<ItemStack> stacks) {
        List<ItemStack> copies = new ArrayList<ItemStack>(stacks.size());
        for (ItemStack stack : stacks) {
            copies.add(stack.copy());
        }
        return Collections.unmodifiableList(copies);
    }
}