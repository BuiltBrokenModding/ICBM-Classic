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
import static icbm.classic.content.recipes.RecipeCraftingTestHelper.shapeless;

public class UtilityRecipeCraftingTest {
    private static final List<RecipeCase> RECIPES = Arrays.asList(
        shaped("parachute", "parachute", 4, new String[] {" C ", "CGC", "SSS"},
            'C', "minecraft:white_carpet", 'G', "minecraft:slime_ball", 'S', "minecraft:string"),
        shaped("balloon", "balloon", 4, new String[] {"SCS", "CGC", "SCS"},
            'S', "minecraft:string", 'C', "minecraft:white_carpet", 'G', "minecraft:blaze_powder"),
        shaped("tool_deactivation_kit", "tool_deactivation_kit", 1, new String[] {"w w", "rar", "ici"},
            'w', "minecraft:oak_planks", 'r', "minecraft:redstone", 'a', "minecraft:shears",
            'i', "icbm:ingot_copper", 'c', "icbm:circuit_basic"),
        shaped("tool_deactivation_kit", "tool_deactivation_kit", 1, new String[] {"w w", "rar", "ici"},
            'w', "minecraft:birch_planks", 'r', "minecraft:redstone", 'a', "minecraft:shears",
            'i', "icbm:ingot_copper", 'c', "icbm:circuit_basic"),
        shaped("tool_position_laser", "tool_position_laser", 1, new String[] {"gci", " bw"},
            'g', "minecraft:glass", 'c', "icbm:circuit_basic", 'i', "icbm:ingot_steel",
            'b', "minecraft:stone_button", 'w', "minecraft:oak_planks"),
        shaped("launcher_held_direct", "launcher_held_direct", 1, new String[] {"sss", "rcg", "w w"},
            's', "icbm:ingot_steel", 'r', "icbm:tool_position_laser", 'c', "icbm:circuit_basic",
            'g', "icbm:wire_copper", 'w', "minecraft:oak_planks"),
        shapeless("launcher_held_ballistic", "launcher_held_ballistic", 1,
            "icbm:launcher_held_direct", "icbm:launcher_screen"),
        shaped("tool_detonator_remote", "tool_detonator_remote", 1, new String[] {"iri", "ici", "ibi"},
            'r', "minecraft:redstone_torch", 'b', "minecraft:oak_button", 'i', "icbm:ingot_steel", 'c', "icbm:circuit_advanced"),
        shaped("tool_detonator_laser", "tool_detonator_laser", 1, new String[] {"r  ", " c ", "  h"},
            'r', "icbm:tool_position_laser", 'c', "icbm:circuit_elite", 'h', "icbm:tool_detonator_remote")
    );

    @BeforeAll
    public static void setUp() throws Exception {
        RecipeCraftingTestHelper.setUp("utility-recipes");
    }

    @AfterAll
    public static void tearDown() {
        RecipeCraftingTestHelper.tearDown();
    }

    @TestFactory
    public Stream<DynamicTest> craftsUtilityRecipesFromExpectedInputs() {
        Assertions.assertEquals(9, RECIPES.size());
        return RecipeCraftingTestHelper.tests(RECIPES);
    }

    static List<RecipeCase> cases() {
        return RECIPES;
    }
}
