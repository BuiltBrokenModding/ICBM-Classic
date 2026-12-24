package icbm.classic.content.reg;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Bootstrap;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class LocalizationTest {

    @Test
    public void registeredItemsAndBlocksHaveMatchingEnglishKeys() throws Exception {
        JsonObject translations;
        try (InputStream input = getClass().getResourceAsStream("/assets/icbm/lang/en_us.json")) {
            Assertions.assertNotNull(input, "English localization file should be on the test classpath");
            translations = new JsonParser().parse(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }

        Bootstrap.register();
        Set<ResourceLocation> blockIds = getRegisteredIds(BlockReg.BLOCKS);
        Set<ResourceLocation> itemIds = getRegisteredIds(ItemReg.ITEMS);
        Set<String> expectedItemKeys = new HashSet<>();
        Set<String> expectedBlockKeys = blockIds.stream()
            .map(id -> "block." + id.getNamespace() + "." + id.getPath())
            .collect(Collectors.toSet());

        for (ResourceLocation itemId : itemIds) {
            if (!blockIds.contains(itemId)) {
                expectedItemKeys.add("item." + itemId.getNamespace() + "." + itemId.getPath());
            }
        }

        Set<String> actualItemKeys = getBaseKeys(translations, "item.icbm.");
        Set<String> actualBlockKeys = getBaseKeys(translations, "block.icbm.");

        Assertions.assertEquals(expectedItemKeys, actualItemKeys, "English item keys should match registered item IDs");
        Assertions.assertEquals(expectedBlockKeys, actualBlockKeys, "English block keys should match registered block IDs");

        for (String key : expectedItemKeys) {
            Assertions.assertFalse(translations.get(key).getAsString().trim().isEmpty(), "English item name should not be blank: " + key);
        }
        for (String key : expectedBlockKeys) {
            Assertions.assertFalse(translations.get(key).getAsString().trim().isEmpty(), "English block name should not be blank: " + key);
        }
    }

    @Test
    public void itemTooltipTranslationsUseTheKeysConsumedByTheirItems() throws Exception {
        JsonObject translations;
        try (InputStream input = getClass().getResourceAsStream("/assets/icbm/lang/en_us.json")) {
            Assertions.assertNotNull(input, "English localization file should be on the test classpath");
            translations = new JsonParser().parse(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }

        Assertions.assertTrue(translations.has("item.icbm.tool_detonator_laser.info"));
        Assertions.assertFalse(translations.has("item.icbm.tool_detonator_laser.info.info"));
        Assertions.assertTrue(translations.has("item.icbm.missile_cluster.info"));

        for (String key : new String[] {"item.icbm.balloon.info", "item.icbm.parachute.info"}) {
            String description = translations.get(key).getAsString();
            Assertions.assertTrue(description.contains("%1$s"), "Tooltip should include air resistance: " + key);
            Assertions.assertTrue(description.contains("%2$s"), "Tooltip should include gravity: " + key);
        }

        for (String key : new String[] {
            "item.icbm.missile_held_item.info",
            "item.icbm.missile_held_item.sword",
            "item.icbm.missile_held_item.held_item.primary",
            "item.icbm.missile_held_item.held_item.secondary",
            "item.icbm.missile_held_item.held_item.primary_first",
            "item.icbm.missile_held_item.held_item.secondary_first",
            "projectile.icbmclassic:holder.held",
            "projectile.icbmclassic:holder.empty",
            "projectile.icbmclassic:holder.held.multiple",
            "projectile.icbmclassic:holder.disabled.config",
            "projectile.icbmclassic:holder.disabled.prefix"
        }) {
            Assertions.assertTrue(translations.has(key), "Missing item tooltip translation: " + key);
        }
    }

    @Test
    public void empTowerRangeTooltipHasAnEnglishTranslation() throws Exception {
        JsonObject translations;
        try (InputStream input = getClass().getResourceAsStream("/assets/icbm/lang/en_us.json")) {
            Assertions.assertNotNull(input, "English localization file should be on the test classpath");
            translations = new JsonParser().parse(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }

        Assertions.assertTrue(translations.has("block.icbm.emp_tower_base.gui.range"));
    }

    private static Set<String> getBaseKeys(JsonObject translations, String prefix) {
        return translations.entrySet().stream()
            .map(Map.Entry::getKey)
            .filter(key -> key.startsWith(prefix))
            .filter(key -> !key.substring(prefix.length()).contains("."))
            .collect(Collectors.toSet());
    }

    @SuppressWarnings("unchecked")
    private static Set<ResourceLocation> getRegisteredIds(DeferredRegister<?> register) throws Exception {
        Field entriesField = DeferredRegister.class.getDeclaredField("entries");
        entriesField.setAccessible(true);
        Map<RegistryObject<?>, Supplier<?>> entries = (Map<RegistryObject<?>, Supplier<?>>) entriesField.get(register);
        return entries.keySet().stream()
            .map(RegistryObject::getId)
            .collect(Collectors.toSet());
    }
}
