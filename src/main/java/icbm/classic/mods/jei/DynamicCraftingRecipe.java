package icbm.classic.mods.jei;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapelessRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

final class DynamicCraftingRecipe extends ShapelessRecipe {

    private final ItemStack base;
    private final List<ItemStack> payloadOptions;
    private final List<ItemStack> outputOptions;
    private final Function<ItemStack, String> payloadKey;
    private final Function<ItemStack, String> outputKey;

    DynamicCraftingRecipe(
        ResourceLocation id,
        ItemStack base,
        List<ItemStack> payloadOptions,
        List<ItemStack> outputOptions,
        Function<ItemStack, String> payloadKey,
        Function<ItemStack, String> outputKey
    ) {
        super(id, "", outputOptions.get(0), createIngredients(base, payloadOptions));
        this.base = base.copy();
        this.payloadOptions = copyStacks(payloadOptions);
        this.outputOptions = copyStacks(outputOptions);
        this.payloadKey = payloadKey;
        this.outputKey = outputKey;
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

    int findPayloadOption(ItemStack stack) {
        return findOption(stack, payloadOptions, payloadKey);
    }

    int findOutputOption(ItemStack stack) {
        return findOption(stack, outputOptions, outputKey);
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

    private static int findOption(ItemStack target, List<ItemStack> options, Function<ItemStack, String> key) {
        if (target == null || target.isEmpty()) {
            return -1;
        }
        String targetKey = key.apply(target);
        if (targetKey == null) {
            return -1;
        }
        for (int index = 0; index < options.size(); index++) {
            if (targetKey.equals(key.apply(options.get(index)))) {
                return index;
            }
        }
        return -1;
    }
}