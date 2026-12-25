package icbm.classic.content.reg;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import icbm.classic.content.cargo.ProjectileCargoMode;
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

    @Test
    public void guiLabelsHaveEnglishTranslations() throws Exception {
        JsonObject translations;
        try (InputStream input = getClass().getResourceAsStream("/assets/icbm/lang/en_us.json")) {
            Assertions.assertNotNull(input, "English localization file should be on the test classpath");
            translations = new JsonParser().parse(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }

        for (String key : new String[] {
            "block.icbm.emp_tower_base",
            "block.icbm.emp_tower_base.gui.title",
            "block.icbm.emp_tower_base.gui.range",
            "block.icbm.emp_tower_base.gui.power",
            "block.icbm.emp_tower_base.gui.cooling",
            "block.icbm.emp_tower_base.gui.ready",
            "block.icbm.launcher_screen",
            "gui.icbm.launcherbase",
            "gui.icbm.launcherbase.lock_height",
            "gui.icbm.launcherbase.group_id",
            "gui.icbm.launcherbase.group_index",
            "gui.icbm.launcherbase.firing_delay",
            "gui.launcher.cruise",
            "gui.launcherscreen",
            "gui.launcherscreen.inaccuracy",
            "gui.launcherscreen.inaccuracy.info",
            "gui.icbm.radar",
            "gui.icbm.radar.range",
            "gui.icbm.radar.range.shift",
            "gui.icbm.radar.redstone.off",
            "gui.icbm.radar.redstone.on",
            "gui.icbm.tooltip.radio.channel",
            "gui.icbm.tooltip.target",
            "gui.icbm.button.face.tooltip",
            "gui.icbm.energy",
            "gui.icbm.energy.withAction",
            "gui.icbm.energy.withCost",
            "gui.icbm.energy.withCostAndAction",
            "gui.icbm.error.null",
            "gui.icbm.error.format.number.int",
            "gui.icbm.error.format.vector.3d",
            "info.icbm.launcher.error",
            "info.icbm.launcher.error.power",
            "info.icbm.launcher.error.fuel",
            "info.icbm.launcher.error.network",
            "info.icbm.launcher.error.network.status.missing",
            "info.icbm.launcher.error.network.launchers",
            "info.icbm.launcher.error.missile.none",
            "info.icbm.launcher.error.missile.invalid",
            "info.icbm.launcher.error.missile.queued",
            "info.icbm.launcher.error.missile.multi",
            "info.icbm.launcher.error.missile.space",
            "info.icbm.launcher.error.missile.spawn",
            "info.icbm.launcher.error.group.empty",
            "info.icbm.launcher.error.target.angle",
            "info.icbm.launcher.error.target.max",
            "info.icbm.launcher.error.target.min",
            "info.icbm.launcher.error.target.none",
            "info.icbm.launcher.status",
            "info.icbm.launcher.status.ready",
            "info.icbm.launcher.status.launched",
            "info.icbm.launcher.status.canceled",
            "info.icbm.launcher.status.firing",
            "info.icbm.launcher.status.firing.aiming",
            "info.icbm.launcher.status.firing.delayed",
            "icbm:button.disable.machine"
        }) {
            Assertions.assertTrue(translations.has(key), "Missing GUI translation: " + key);
            Assertions.assertFalse(translations.get(key).getAsString().trim().isEmpty(), "Blank GUI translation: " + key);
        }
    }

    @Test
    public void radarGunGpsMessagesHaveEnglishTranslations() throws Exception {
        JsonObject translations;
        try (InputStream input = getClass().getResourceAsStream("/assets/icbm/lang/en_us.json")) {
            Assertions.assertNotNull(input, "English localization file should be on the test classpath");
            translations = new JsonParser().parse(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }

        for (String key : new String[] {
            "gps.cleared",
            "gps.pos.set",
            "item.icbm.tool_position_laser.data.all",
            "item.icbm.tool_position_laser.data.empty",
            "item.icbm.tool_position_laser.data.pos",
            "item.icbm.tool_position_laser.info",
            "item.icbm.tool_position_laser.laser.missed"
        }) {
            Assertions.assertTrue(translations.has(key), "Missing radar gun translation: " + key);
            Assertions.assertFalse(translations.get(key).getAsString().trim().isEmpty(), "Blank radar gun translation: " + key);
        }
    }

    @Test
    public void otherCurrentTranslationKeysHaveEnglishTranslations() throws Exception {
        JsonObject translations;
        try (InputStream input = getClass().getResourceAsStream("/assets/icbm/lang/en_us.json")) {
            Assertions.assertNotNull(input, "English localization file should be on the test classpath");
            translations = new JsonParser().parse(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }

        for (String key : new String[] {
            "gps.error.pos.invalid.null",
            "block.icbm.explosive_ender.pos",
            "block.icbm.explosive_ender.world",
            "error.icbm.projectile.throwing.interface",
            "error.icbm.projectile.throwing.type",
            "info.icbm.gps.set.all",
            "info.icbm.gps.set.pos",
            "item.icbm.launcher_held_direct.error.distance.min",
            "item.icbm.launcher_held_direct.error.targeting",
            "item.icbm.launcher_held_direct.error.spawning",
            "item.icbm.launcher_held_direct.error.IMissileAiming"
        }) {
            Assertions.assertTrue(translations.has(key), "Missing translation used by a legacy source reference: " + key);
            Assertions.assertFalse(translations.get(key).getAsString().trim().isEmpty(), "Blank translation used by a legacy source reference: " + key);
        }
    }

    @Test
    public void generatedStatusTranslationsHaveEnglishEntries() throws Exception {
        JsonObject translations;
        try (InputStream input = getClass().getResourceAsStream("/assets/icbm/lang/en_us.json")) {
            Assertions.assertNotNull(input, "English localization file should be on the test classpath");
            translations = new JsonParser().parse(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }

        for (String key : new String[] {
            "info.icbm:missing.field",
            "info.icbm:blast.setup.error",
            "info.icbm:blast.threading"
        }) {
            Assertions.assertTrue(translations.has(key), "Missing generated status translation: " + key);
            Assertions.assertFalse(translations.get(key).getAsString().trim().isEmpty(), "Blank generated status translation: " + key);
        }
    }

    @Test
    public void cargoProjectileTooltipsHaveEnglishTranslationsForEveryMode() throws Exception {
        JsonObject translations;
        try (InputStream input = getClass().getResourceAsStream("/assets/icbm/lang/en_us.json")) {
            Assertions.assertNotNull(input, "English localization file should be on the test classpath");
            translations = new JsonParser().parse(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        }

        for (String cargoType : new String[] {"balloon", "parachute"}) {
            for (ProjectileCargoMode mode : ProjectileCargoMode.values()) {
                String key = "projectile.icbm.holder." + cargoType + ".info." + mode.name().toLowerCase();
                Assertions.assertTrue(translations.has(key), "Missing cargo projectile tooltip translation: " + key);
                Assertions.assertFalse(translations.get(key).getAsString().trim().isEmpty(), "Blank cargo projectile tooltip translation: " + key);
            }
        }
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
