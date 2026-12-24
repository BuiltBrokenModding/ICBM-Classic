package icbm.classic.mods.jei;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.gui.ingredient.IGuiItemStackGroup;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICustomCraftingCategoryExtension;

import java.util.Arrays;
import java.util.Collections;

final class DynamicCraftingRecipeExtension implements ICustomCraftingCategoryExtension {

    private final DynamicCraftingRecipe recipe;

    DynamicCraftingRecipeExtension(DynamicCraftingRecipe recipe) {
        this.recipe = recipe;
    }

    @Override
    public void setIngredients(IIngredients ingredients) {
        ingredients.setInputLists(VanillaTypes.ITEM, Arrays.asList(
            Collections.singletonList(recipe.getBase()),
            recipe.getPayloadOptions()
        ));
        ingredients.setOutputLists(VanillaTypes.ITEM, Collections.singletonList(recipe.getOutputOptions()));
    }

    @Override
    public void setRecipe(IRecipeLayout recipeLayout, IIngredients ingredients) {
        IGuiItemStackGroup itemStacks = recipeLayout.getItemStacks();
        itemStacks.set(1, Collections.singletonList(recipe.getBase()));
        itemStacks.set(2, recipe.getPayloadOptions());
        itemStacks.set(0, recipe.getOutputOptions());
        recipeLayout.setShapeless();
    }
}