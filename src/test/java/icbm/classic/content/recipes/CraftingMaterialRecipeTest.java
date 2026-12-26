package icbm.classic.content.recipes;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static icbm.classic.content.recipes.RecipeCraftingTestHelper.RecipeCase;
import static icbm.classic.content.recipes.RecipeCraftingTestHelper.shaped;
import static icbm.classic.content.recipes.RecipeCraftingTestHelper.smelting;

public class CraftingMaterialRecipeTest {
    private static final List<RecipeCase> RECIPES = Arrays.asList(
        shaped("dust_poison", "dust_poison", 3, new String[] {"er"},
            'e', "minecraft:spider_eye", 'r', "minecraft:rotten_flesh"),
        shaped("clump_saltpeter", "clump_saltpeter", 4, new String[] {"DPD", "PWP", "DPD"},
            'D', "minecraft:dirt", 'P', "minecraft:oak_leaves", 'W', "minecraft:water_bucket"),
        shaped("clump_saltpeter", "clump_saltpeter", 4, new String[] {"DPD", "PWP", "DPD"},
            'D', "minecraft:dirt", 'P', "minecraft:birch_sapling", 'W', "minecraft:water_bucket"),
        shaped("antidote_pill", "antidote_pill", 6, new String[] {"sss", "sss", "sss"},
            's', "minecraft:wheat_seeds"),
        shaped("antidote_pill", "antidote_pill", 6, new String[] {"sss", "sss", "sss"},
            's', "minecraft:pumpkin_seeds"),
        shaped("battery", "battery", 1, new String[] {"RCR", "PPP", "SIS"},
            'R', "minecraft:redstone", 'C', "icbm:ingot_copper", 'P', "minecraft:paper",
            'S', "icbm:dust_sulfur", 'I', "minecraft:iron_ingot"),
        shaped("circuit_basic", "circuit_basic", 4, new String[] {"rcr", "iii", "bbb"},
            'r', "minecraft:redstone", 'c', "minecraft:clay_ball", 'i', "icbm:ingot_copper", 'b', "minecraft:oak_planks"),
        shaped("circuit_basic", "circuit_basic", 4, new String[] {"rcr", "iii", "bbb"},
            'r', "minecraft:redstone", 'c', "minecraft:clay_ball", 'i', "icbm:ingot_copper", 'b', "minecraft:birch_planks"),
        shaped("circuit_advanced", "circuit_advanced", 1, new String[] {"wcw", "ibi", "wcw"},
            'w', "icbm:wire_copper", 'c', "icbm:ingot_copper", 'i', "minecraft:redstone_torch", 'b', "icbm:circuit_basic"),
        shaped("circuit_elite", "circuit_elite", 1, new String[] {"wcw", "ibi", "wcw"},
            'w', "icbm:wire_gold", 'c', "minecraft:quartz", 'i', "minecraft:gold_ingot", 'b', "icbm:circuit_basic"),
        shaped("wire_copper", "wire_copper", 18, new String[] {"cwc", "csc", "cwc"},
            'c', "icbm:ingot_copper", 'w', "minecraft:oak_planks", 's', "minecraft:stick"),
        shaped("wire_copper", "wire_copper", 18, new String[] {"cwc", "csc", "cwc"},
            'c', "icbm:ingot_copper", 'w', "minecraft:birch_planks", 's', "minecraft:stick"),
        shaped("wire_gold", "wire_gold", 18, new String[] {"gwg", "gsg", "gwg"},
            'g', "minecraft:gold_ingot", 'w', "minecraft:oak_planks", 's', "minecraft:stick"),
        shaped("clump_steel", "clump_steel", 1, new String[] {"ic", "cc"},
            'i', "minecraft:iron_ingot", 'c', "minecraft:coal"),
        shaped("plate_steel", "plate_steel", 4, new String[] {"ii", "ii"},
            'i', "icbm:ingot_steel"),
        shaped("plate_iron", "plate_iron", 4, new String[] {"ii", "ii"},
            'i', "minecraft:iron_ingot"),
        shaped("missile_module", "missile_module", 1, new String[] {" i ", "ici", "ifi"},
            'i', "icbm:ingot_steel", 'c', "icbm:circuit_basic", 'f', "minecraft:flint_and_steel"),
        shaped("bomblet_empty", "bomblet_empty", 16, new String[] {" i ", "ici", "ipi"},
            'i', "icbm:ingot_steel", 'c', "icbm:circuit_basic", 'p', "minecraft:oak_button"),
        shaped("missile_cluster", "missile_cluster", 1, new String[] {"c", "e", "m"},
            'c', "icbm:circuit_basic", 'e', "minecraft:dispenser", 'm', "icbm:missile_module"),
        shaped("missile_surface_to_air", "missile_surface_to_air", 1, new String[] {"c", "e", "m"},
            'c', "icbm:circuit_basic", 'e', "icbm:explosive_condensed", 'm', "icbm:missile_module"),
        shaped("explosive_emp", "explosive_emp", 1, new String[] {"rer", "sas", "sss"},
            'r', "minecraft:redstone", 'e', "icbm:battery", 'a', "icbm:explosive_repulsive", 's', "icbm:wire_copper"),
        smelting("steel_ingot_from_clump", "ingot_steel", "icbm:clump_steel"),
        smelting("iron_ingot_from_plate", "minecraft:iron_ingot", "icbm:plate_iron"),
        smelting("saltpeter_dust_from_clump", "dust_saltpeter", "icbm:clump_saltpeter")
    );

    @BeforeAll
    public static void setUp() throws Exception {
        RecipeCraftingTestHelper.setUp("crafting-material-recipes");
    }

    @AfterAll
    public static void tearDown() {
        RecipeCraftingTestHelper.tearDown();
    }

    @TestFactory
    public Stream<DynamicTest> craftsMaterialsFromExpectedInputs() {
        Assertions.assertEquals(24, RECIPES.size());
        return RecipeCraftingTestHelper.tests(RECIPES);
    }

    static List<RecipeCase> cases() {
        return RECIPES;
    }
}