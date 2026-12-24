package icbm.classic.mods.jei;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.gui.ingredient.IGuiItemStackGroup;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICustomCraftingCategoryExtension;
import net.minecraft.item.ItemStack;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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
        ItemStack base = recipe.getBase();
        List<ItemStack> payloads = recipe.getPayloadOptions();
        List<ItemStack> outputs = recipe.getOutputOptions();

        IFocus<?> focus = recipeLayout.getFocus();
        if (focus != null && focus.getValue() instanceof ItemStack) {
            ItemStack focusedStack = (ItemStack) focus.getValue();
            int option = -1;
            if (focus.getMode() == IFocus.Mode.OUTPUT) {
                option = recipe.findOutputOption(focusedStack);
            } else if (focus.getMode() == IFocus.Mode.INPUT) {
                option = recipe.findPayloadOption(focusedStack);
            }
            if (option >= 0) {
                payloads = Collections.singletonList(payloads.get(option));
                outputs = Collections.singletonList(outputs.get(option));
            }
        }

        itemStacks.set(1, Collections.singletonList(base));
        itemStacks.set(2, payloads);
        itemStacks.set(0, outputs);
        recipeLayout.setShapeless();
    }
}