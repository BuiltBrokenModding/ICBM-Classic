package icbm.classic.mods.jei;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class JeiDynamicRecipeFactory {

    private JeiDynamicRecipeFactory() {
    }

    static DynamicCraftingRecipe create(ResourceLocation id, ItemStack base, List<ItemStack> payloads, List<ItemStack> outputs) {
        if (base == null || base.isEmpty() || payloads == null || outputs == null || payloads.isEmpty() || payloads.size() != outputs.size()) {
            throw new IllegalArgumentException("Dynamic crafting options must have a base and matching payload/output lists");
        }

        List<ItemStack> payloadCopies = copyNonEmpty(payloads);
        List<ItemStack> outputCopies = copyNonEmpty(outputs);
        if (payloadCopies.size() != payloads.size() || outputCopies.size() != outputs.size()) {
            throw new IllegalArgumentException("Dynamic crafting options cannot contain empty stacks");
        }
        return new DynamicCraftingRecipe(id, base.copy(), payloadCopies, outputCopies);
    }

    private static List<ItemStack> copyNonEmpty(List<ItemStack> stacks) {
        List<ItemStack> copies = new ArrayList<ItemStack>(stacks.size());
        for (ItemStack stack : stacks) {
            if (stack != null && !stack.isEmpty()) {
                copies.add(stack.copy());
            }
        }
        return Collections.unmodifiableList(copies);
    }
}