package icbm.classic.lib;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;

public class ForgeRegistryHelpers {

    /**
     * Checks if a forge registry contains the value.
     *
     * @param registry to check
     * @param targetKey to look for
     * @return true if at least one entry matches
     */
    public static <V extends IForgeRegistryEntry<V>> boolean contains(IForgeRegistry<V> registry, ResourceLocation targetKey) {
        return registry.containsKey(targetKey) && registry.getValue(targetKey) != null;
    }

    public static <V extends IForgeRegistryEntry<V>> boolean contains(IForgeRegistry<V> registry, ResourceLocationPattern targetPattern) {
        if (!targetPattern.isFuzzy()) {
            return contains(registry, targetPattern.getExactKey());
        }
        return registry.getKeys()
            .stream()
            .anyMatch(contentKey -> targetPattern.matches(contentKey) && registry.getValue(contentKey) != null);
    }
}
