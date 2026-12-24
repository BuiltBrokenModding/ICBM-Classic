package icbm.classic.mods.jei;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.function.Function;

final class JeiItemSubtypeKey {

    private JeiItemSubtypeKey() {
    }

    static String create(ItemStack itemStack, Iterable<ItemStack> contents, String state, Function<ItemStack, String> subtypeInfo) {
        StringBuilder key = new StringBuilder(Integer.toString(itemStack.getDamage()));
        if (state != null && !state.isEmpty()) {
            key.append('|').append(state);
        }

        for (ItemStack content : contents) {
            if (content == null || content.isEmpty()) {
                continue;
            }
            ResourceLocation itemId = content.getItem().getRegistryName();
            String itemKey = itemId == null ? content.getItem().toString() : itemId.toString();
            String subtype = subtypeInfo.apply(content);
            if (subtype == null || subtype.isEmpty()) {
                subtype = Integer.toString(content.getDamage());
            }
            key.append('|').append(itemKey).append(':').append(subtype);
        }
        return key.toString();
    }
}