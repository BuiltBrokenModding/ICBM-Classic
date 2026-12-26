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

public class MachineRecipeCraftingTest {
    private static final List<RecipeCase> RECIPES = Arrays.asList(
        shaped("launcher_frame", "launcher_frame", 1, new String[] {"ibi", "ibi"},
            'i', "minecraft:iron_ingot", 'b', "minecraft:iron_bars"),
        shaped("launcher_base", "launcher_base", 1, new String[] {"ici", "ppp"},
            'i', "icbm:ingot_steel", 'c', "icbm:circuit_basic", 'p', "icbm:plate_steel"),
        shaped("launcher_connector", "launcher_connector", 4, new String[] {"iwi", "whw", "iwi"},
            'i', "icbm:ingot_steel", 'w', "icbm:wire_copper", 'h', "minecraft:hopper"),
        shaped("launcher_screen", "launcher_screen", 1, new String[] {"cg", "sw"},
            'c', "icbm:circuit_basic", 'g', "minecraft:glass", 's', "icbm:ingot_steel", 'w', "icbm:wire_copper"),
        shaped("launcher_cruise", "launcher_cruise", 1, new String[] {"CLP", "SBS"},
            'C', "icbm:circuit_advanced", 'L', "icbm:launcher_base", 'P', "icbm:plate_steel",
            'S', "icbm:ingot_steel", 'B', "icbm:launcher_screen"),
        shaped("emp_tower_base", "emp_tower_base", 1, new String[] {"pwp", "ece", "prp"},
            'p', "icbm:plate_steel", 'w', "icbm:wire_gold", 'e', "icbm:battery",
            'c', "icbm:circuit_elite", 'r', "minecraft:redstone"),
        shaped("emp_tower_coil", "emp_tower_coil", 1, new String[] {"prp", "ewe", "prp"},
            'p', "icbm:plate_steel", 'r', "minecraft:redstone", 'e', "icbm:battery", 'w', "icbm:wire_gold"),
        shaped("radar_screen", "radar_screen", 1, new String[] {"gcs", "pcp"},
            'g', "minecraft:gold_ingot", 'c', "icbm:circuit_advanced", 's', "icbm:launcher_screen", 'p', "icbm:plate_steel")
    );

    @BeforeAll
    public static void setUp() throws Exception {
        RecipeCraftingTestHelper.setUp("machine-recipes");
    }

    @AfterAll
    public static void tearDown() {
        RecipeCraftingTestHelper.tearDown();
    }

    @TestFactory
    public Stream<DynamicTest> craftsMachineRecipesFromExpectedInputs() {
        Assertions.assertEquals(8, RECIPES.size());
        return RecipeCraftingTestHelper.tests(RECIPES);
    }

    static List<RecipeCase> cases() {
        return RECIPES;
    }
}