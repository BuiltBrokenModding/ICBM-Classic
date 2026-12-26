package icbm.classic.content.recipes;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static icbm.classic.content.recipes.RecipeCraftingTestHelper.RecipeCase;
import static icbm.classic.content.recipes.RecipeCraftingTestHelper.shaped;
import static icbm.classic.content.recipes.RecipeCraftingTestHelper.shapeless;

public class ProjectileRecipeCraftingTest {
    private static final String[] GRENADE_SUFFIXES = {
        "condensed", "shrapnel", "incendiary", "debilitation", "chemical", "anvil", "repulsive", "attractive", "color", "smoke"
    };
    private static final String[] EXPLOSIVE_SUFFIXES = {
        "condensed", "shrapnel", "incendiary", "debilitation", "chemical", "anvil", "repulsive", "attractive", "color", "smoke",
        "fragmentation", "contagious", "sonic", "breaching", "thermobaric", "nuclear", "emp", "exothermic", "endothermic",
        "gravity", "ender", "antimatter", "redmatter"
    };
    private static final List<RecipeCase> RECIPES = makeCases();

    @BeforeAll
    public static void setUp() throws Exception {
        RecipeCraftingTestHelper.setUp("projectile-recipes");
    }

    @AfterAll
    public static void tearDown() {
        RecipeCraftingTestHelper.tearDown();
    }

    @TestFactory
    public Stream<DynamicTest> craftsProjectileRecipesFromExpectedInputs() {
        Assertions.assertEquals(56, RECIPES.size());
        return RecipeCraftingTestHelper.tests(RECIPES);
    }

    static List<RecipeCase> cases() {
        return RECIPES;
    }

    private static List<RecipeCase> makeCases() {
        List<RecipeCase> cases = new ArrayList<RecipeCase>();
        for (String suffix : GRENADE_SUFFIXES) {
            cases.add(shaped("grenade_" + suffix, "grenade_" + suffix, 1, new String[] {"s", "x"},
                's', "minecraft:string", 'x', "icbm:explosive_" + suffix));
        }
        for (String suffix : EXPLOSIVE_SUFFIXES) {
            cases.add(shaped("minecart_explosive_" + suffix, "minecart_explosive_" + suffix, 1, new String[] {"x", "c"},
                'x', "icbm:explosive_" + suffix, 'c', "minecraft:minecart"));
        }
        for (String suffix : EXPLOSIVE_SUFFIXES) {
            cases.add(shapeless("missile_explosive_" + suffix, "missile_explosive_" + suffix, 1,
                "icbm:missile_module", "icbm:explosive_" + suffix));
        }
        return cases;
    }
}