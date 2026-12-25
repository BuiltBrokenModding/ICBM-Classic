package icbm.classic.content.cluster.bomblet;

import com.builtbroken.mc.testing.junit.helpers.CraftingGridType;
import com.builtbroken.mc.testing.junit.helpers.CraftingHelper;
import icbm.classic.ICBMConstants;
import icbm.classic.RecipeTestHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RecipeBombletTest {
    @BeforeAll
    public static void setUpTestManager() {
        RecipeTestHelper.setUp("recipe-bomblet");
    }

    @AfterEach
    public void cleanupBetweenTests() {
        RecipeTestHelper.cleanUp();
    }

    @AfterAll
    public static void tearDown() {
        RecipeTestHelper.tearDown();
    }

    @Test
    public void findsLegacyHorizontalPatternAtAnyGridOffset() {
        List<ItemStack> slots = emptyGrid();
        ItemStack emptyBomblet = new ItemStack(Items.CARROT, 4);
        ItemStack explosive = new ItemStack(Items.APPLE, 3);
        slots.set(4, emptyBomblet);
        slots.set(5, explosive);

        RecipeBomblet.RecipeInput input = RecipeBomblet.findInput(slots, 3, 3, Items.CARROT, Items.APPLE);

        Assertions.assertNotNull(input);
        Assertions.assertSame(emptyBomblet, input.emptyBomblet);
        Assertions.assertSame(explosive, input.explosive);
    }

    @Test
    public void rejectsWrongOrderVerticalExtraAndMissingIngredients() {
        List<ItemStack> slots = emptyGrid();
        slots.set(0, new ItemStack(Items.APPLE));
        slots.set(1, new ItemStack(Items.CARROT));
        Assertions.assertNull(RecipeBomblet.findInput(slots, 3, 3, Items.CARROT, Items.APPLE));

        slots = emptyGrid();
        slots.set(0, new ItemStack(Items.CARROT));
        slots.set(3, new ItemStack(Items.APPLE));
        Assertions.assertNull(RecipeBomblet.findInput(slots, 3, 3, Items.CARROT, Items.APPLE));

        slots = emptyGrid();
        slots.set(0, new ItemStack(Items.CARROT));
        slots.set(1, new ItemStack(Items.APPLE));
        slots.set(2, new ItemStack(Items.STICK));
        Assertions.assertNull(RecipeBomblet.findInput(slots, 3, 3, Items.CARROT, Items.APPLE));

        slots = emptyGrid();
        slots.set(0, new ItemStack(Items.CARROT));
        Assertions.assertNull(RecipeBomblet.findInput(slots, 3, 3, Items.CARROT, Items.APPLE));
    }

    @Test
    public void createsFourBombletsPerExplosiveBlock() {
        ItemStack result = RecipeBomblet.createOutputStack(Items.APPLE);

        Assertions.assertSame(Items.APPLE, result.getItem());
        Assertions.assertEquals(4, result.getCount());
    }

    @Test
    public void craftsFourBombletsThroughCraftingTable() {
        RecipeTestHelper.registerRecipe(new RecipeBomblet(new ResourceLocation(ICBMConstants.DOMAIN, RecipeBomblet.RECIPE_ID),
            () -> Items.CARROT, () -> Items.APPLE, () -> Items.GUNPOWDER));
        CraftingHelper.assertCrafts(RecipeTestHelper.getPlayer(), RecipeTestHelper.getWorld(),
            new ItemStack(Items.GUNPOWDER, 4), CraftingGridType.CRAFTING_TABLE,
            ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY,
            ItemStack.EMPTY, new ItemStack(Items.CARROT), new ItemStack(Items.APPLE),
            ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);
    }

    private List<ItemStack> emptyGrid() {
        return new ArrayList<ItemStack>(Collections.nCopies(9, ItemStack.EMPTY));
    }
}