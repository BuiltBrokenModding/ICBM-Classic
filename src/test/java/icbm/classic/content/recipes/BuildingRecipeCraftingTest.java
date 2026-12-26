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

public class BuildingRecipeCraftingTest {
    private static final List<RecipeCase> RECIPES = Arrays.asList(
        shaped("concrete_normal", "concrete_normal", 8, new String[] {"sgs", "gwg", "sgs"},
            's', "minecraft:sand", 'g', "minecraft:gravel", 'w', "minecraft:water_bucket"),
        shaped("concrete_compact", "concrete_compact", 8, new String[] {"coc", "oco", "coc"},
            'c', "icbm:concrete_normal", 'o', "minecraft:obsidian"),
        shaped("concrete_reinforced", "concrete_reinforced", 8, new String[] {"coc", "oco", "coc"},
            'c', "icbm:concrete_compact", 'o', "minecraft:iron_ingot"),
        shaped("glass_reinforced", "glass_reinforced", 8, new String[] {"igi", "gig", "igi"},
            'g', "minecraft:glass", 'i', "minecraft:iron_ingot"),
        shaped("spikes_normal", "spikes_normal", 6, new String[] {"ccc", "iii"},
            'c', "minecraft:cactus", 'i', "minecraft:iron_ingot"),
        shaped("spikes_poison", "spikes_poison", 1, new String[] {"c", "i"},
            'c', "icbm:dust_poison", 'i', "icbm:spikes_normal"),
        shaped("spikes_fire", "spikes_fire", 1, new String[] {"c", "i"},
            'c', "icbm:dust_sulfur", 'i', "icbm:spikes_normal")
    );

    @BeforeAll
    public static void setUp() throws Exception {
        RecipeCraftingTestHelper.setUp("building-recipes");
    }

    @AfterAll
    public static void tearDown() {
        RecipeCraftingTestHelper.tearDown();
    }

    @TestFactory
    public Stream<DynamicTest> craftsBuildingRecipesFromExpectedInputs() {
        Assertions.assertEquals(7, RECIPES.size());
        return RecipeCraftingTestHelper.tests(RECIPES);
    }

    static List<RecipeCase> cases() {
        return RECIPES;
    }
}