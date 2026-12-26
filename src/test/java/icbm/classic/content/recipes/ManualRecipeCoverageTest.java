package icbm.classic.content.recipes;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class ManualRecipeCoverageTest {
    @BeforeAll
    public static void setUp() throws Exception {
        RecipeCraftingTestHelper.setUp("manual-recipe-coverage");
    }

    @AfterAll
    public static void tearDown() {
        RecipeCraftingTestHelper.tearDown();
    }

    @Test
    public void hasIndependentExpectationsForEveryStaticRecipe() {
        RecipeCraftingTestHelper.assertCompleteStaticRecipeCoverage(
            ExplosiveRecipeCraftingTest.cases(),
            ProjectileRecipeCraftingTest.cases(),
            CraftingMaterialRecipeTest.cases(),
            BuildingRecipeCraftingTest.cases(),
            MachineRecipeCraftingTest.cases(),
            UtilityRecipeCraftingTest.cases()
        );
    }
}