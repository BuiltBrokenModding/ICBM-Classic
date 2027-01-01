package icbm.classic.content.reg;

import icbm.classic.ICBMClassic;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("unit")
@DisplayName("Item registration creative-tab membership")
class ItemRegCreativeTabTest {
    @BeforeAll
    static void initializeVanillaRegistries() {
        Bootstrap.register();
    }

    @Test
    @DisplayName("launcher frame base and top are excluded from the ICBM creative tab")
    void launcherFrameComponentsAreExcludedFromCreativeTab() {
        final BlockItem baseItem = ItemReg.launcherFrameItem(new Block(Block.Properties.create(Material.IRON)));
        final BlockItem topItem = ItemReg.launcherFrameItem(new Block(Block.Properties.create(Material.IRON)));

        assertFalse(baseItem.getCreativeTabs().contains(ICBMClassic.CREATIVE_TAB), "launcher frame base should not be in the ICBM tab");
        assertFalse(topItem.getCreativeTabs().contains(ICBMClassic.CREATIVE_TAB), "launcher frame top should not be in the ICBM tab");
    }

    @Test
    @DisplayName("items explicitly assigned to the ICBM tab remain visible")
    void explicitlyGroupedItemsBelongToCreativeTab() {
        final BlockItem radarScreen = ItemReg.tabbedBlockItem(new Block(Block.Properties.create(Material.IRON)));
        final BlockItem launcherFrame = ItemReg.tabbedBlockItem(new Block(Block.Properties.create(Material.IRON)));

        assertTrue(radarScreen.getCreativeTabs().contains(ICBMClassic.CREATIVE_TAB), "radar screen should be in the ICBM tab");
        assertTrue(launcherFrame.getCreativeTabs().contains(ICBMClassic.CREATIVE_TAB), "complete launcher frame should be in the ICBM tab");
    }

    @Test
    @DisplayName("all item registrations match the creative-tab contents and order")
    void itemRegistrationsMatchCreativeTabItemsInOrder() {
        final List<String> expectedTabItems = Arrays.asList(
            "dust_poison", "dust_sulfur", "dust_saltpeter", "clump_saltpeter",
            "ingot_steel", "ingot_copper", "clump_steel", "plate_steel", "plate_iron",
            "circuit_basic", "circuit_advanced", "circuit_elite", "wire_copper", "wire_gold", "battery",
            "grenade_condensed", "grenade_shrapnel", "grenade_incendiary", "grenade_debilitation",
            "grenade_chemical", "grenade_anvil", "grenade_repulsive", "grenade_attractive", "grenade_color", "grenade_smoke",
            "minecart_explosive_condensed", "minecart_explosive_shrapnel", "minecart_explosive_incendiary",
            "minecart_explosive_debilitation", "minecart_explosive_chemical", "minecart_explosive_anvil",
            "minecart_explosive_repulsive", "minecart_explosive_attractive", "minecart_explosive_color",
            "minecart_explosive_smoke", "minecart_explosive_fragmentation", "minecart_explosive_contagious",
            "minecart_explosive_sonic", "minecart_explosive_breaching", "minecart_explosive_thermobaric",
            "minecart_explosive_nuclear", "minecart_explosive_emp", "minecart_explosive_exothermic",
            "minecart_explosive_endothermic", "minecart_explosive_gravity", "minecart_explosive_ender",
            "minecart_explosive_antimatter", "minecart_explosive_redmatter",
            "bomblet_empty", "bomblet_explosive_condensed",
            "missile_module", "missile_surface_to_air", "missile_cluster", "missile_held_item",
            "missile_explosive_condensed", "missile_explosive_shrapnel", "missile_explosive_incendiary",
            "missile_explosive_debilitation", "missile_explosive_chemical", "missile_explosive_anvil",
            "missile_explosive_repulsive", "missile_explosive_attractive", "missile_explosive_color",
            "missile_explosive_smoke", "missile_explosive_fragmentation", "missile_explosive_contagious",
            "missile_explosive_sonic", "missile_explosive_breaching", "missile_explosive_thermobaric",
            "missile_explosive_nuclear", "missile_explosive_emp", "missile_explosive_exothermic",
            "missile_explosive_endothermic", "missile_explosive_gravity", "missile_explosive_ender",
            "missile_explosive_antimatter", "missile_explosive_redmatter",
            "parachute", "balloon",
            "antidote_pill", "tool_deactivation_kit", "tool_position_laser", "tool_detonator_remote",
            "tool_detonator_laser", "launcher_held_direct", "launcher_held_ballistic",
            "explosive_condensed", "explosive_shrapnel", "explosive_incendiary", "explosive_debilitation",
            "explosive_chemical", "explosive_anvil", "explosive_repulsive", "explosive_attractive",
            "explosive_color", "explosive_smoke", "explosive_fragmentation", "explosive_contagious",
            "explosive_sonic", "explosive_breaching", "explosive_thermobaric", "explosive_nuclear",
            "explosive_emp", "explosive_exothermic", "explosive_endothermic", "explosive_gravity",
            "explosive_ender", "explosive_antimatter", "explosive_redmatter",
            "glass_reinforced", "spikes_normal", "spikes_fire", "spikes_poison",
            "concrete_normal", "concrete_compact", "concrete_reinforced",
            "emp_tower_base", "emp_tower_coil", "radar_screen", "launcher_frame",
            "launcher_base", "launcher_connector", "launcher_screen", "launcher_cruise", "generator",
            "radioactive_dirt", "radioactive_stone"
        );
        final List<String> expectedRegisteredItems = new ArrayList<>(expectedTabItems);
        final int launcherFrameIndex = expectedRegisteredItems.indexOf("launcher_frame");
        expectedRegisteredItems.add(launcherFrameIndex, "launcher_frame_base");
        expectedRegisteredItems.add(launcherFrameIndex + 1, "launcher_frame_top");

        final List<String> registeredItemIds = ItemReg.ITEMS.getEntries().stream()
            .map(item -> item.getId().getPath())
            .collect(Collectors.toList());
        final List<String> registeredTabItems = registeredItemIds.stream()
            .filter(id -> !id.equals(ItemReg.LAUNCHER_FRAME_BASE.getId().getPath()))
            .filter(id -> !id.equals(ItemReg.LAUNCHER_FRAME_TOP.getId().getPath()))
            .collect(Collectors.toList());

        assertEquals(expectedRegisteredItems, registeredItemIds, "ItemReg entries should contain every expected item in registration order");
        assertEquals(expectedTabItems, registeredTabItems, "All registered items except the launcher frame base and top should match the ICBM tab order");
    }
}