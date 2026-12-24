package icbm.classic.mods.jei;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

final class JeiDynamicRecipeFactory {

    private JeiDynamicRecipeFactory() {
    }

    static DynamicCraftingRecipe create(ResourceLocation id, ItemStack base, List<ItemStack> payloads, List<ItemStack> outputs) {
        return create(id, base, payloads, outputs, JeiDynamicRecipeFactory::getDefaultKey, JeiDynamicRecipeFactory::getDefaultKey);
    }

    static DynamicCraftingRecipe create(
        ResourceLocation id,
        ItemStack base,
        List<ItemStack> payloads,
        List<ItemStack> outputs,
        Function<ItemStack, String> payloadKey,
        Function<ItemStack, String> outputKey
    ) {
        if (base == null || base.isEmpty() || payloads == null || outputs == null || payloads.isEmpty() || payloads.size() != outputs.size()) {
            throw new IllegalArgumentException("Dynamic crafting options must have a base and matching payload/output lists");
        }
        if (payloadKey == null || outputKey == null) {
            throw new IllegalArgumentException("Dynamic crafting options must have payload and output keys");
        }

        List<ItemStack> payloadCopies = copyNonEmpty(payloads);
        List<ItemStack> outputCopies = copyNonEmpty(outputs);
        if (payloadCopies.size() != payloads.size() || outputCopies.size() != outputs.size()) {
            throw new IllegalArgumentException("Dynamic crafting options cannot contain empty stacks");
        }
        return new DynamicCraftingRecipe(id, base.copy(), payloadCopies, outputCopies, payloadKey, outputKey);
    }

    private static String getDefaultKey(ItemStack stack) {
        ResourceLocation itemId = stack.getItem().getRegistryName();
        String itemKey = itemId == null ? stack.getItem().toString() : itemId.toString();
        return itemKey + "|" + stack.getDamage();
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