package icbm.classic.mods.jei;

import icbm.classic.RecipeTestHelper;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.gui.ingredient.IGuiItemStackGroup;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IFocus;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class JeiDynamicRecipeFactoryTest {

    @BeforeAll
    public static void setUpTestManager() {
        RecipeTestHelper.setUp("jei-dynamic-recipe-factory");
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
    public void createsOneShapelessRecipeWithOrderedPayloadAndOutputOptions() {
        ItemStack base = new ItemStack(Items.CHEST);
        List<ItemStack> payloads = Arrays.asList(new ItemStack(Items.APPLE), new ItemStack(Items.STICK));
        List<ItemStack> outputs = Arrays.asList(new ItemStack(Items.BARREL), new ItemStack(Items.OAK_BOAT));

        DynamicCraftingRecipe recipe = JeiDynamicRecipeFactory.create(
            new ResourceLocation("icbm", "jei/test"),
            base,
            payloads,
            outputs
        );

        Assertions.assertEquals(2, recipe.getIngredients().size());
        Assertions.assertTrue(recipe.getIngredients().get(0).test(base));
        Assertions.assertTrue(recipe.getIngredients().get(1).test(payloads.get(0)));
        Assertions.assertTrue(recipe.getIngredients().get(1).test(payloads.get(1)));
        Assertions.assertEquals(Items.BARREL, recipe.getRecipeOutput().getItem());
        assertItems(recipe.getPayloadOptions(), Items.APPLE, Items.STICK);
        assertItems(recipe.getOutputOptions(), Items.BARREL, Items.OAK_BOAT);
    }

    @SuppressWarnings("unchecked")
    @Test
    public void categoryExtensionSetsPayloadAndMatchingOutputOptionsOnCraftingSlots() {
        ItemStack base = new ItemStack(Items.CHEST);
        List<ItemStack> payloads = Arrays.asList(new ItemStack(Items.APPLE), new ItemStack(Items.STICK));
        List<ItemStack> outputs = Arrays.asList(new ItemStack(Items.BARREL), new ItemStack(Items.OAK_BOAT));
        DynamicCraftingRecipe recipe = JeiDynamicRecipeFactory.create(
            new ResourceLocation("icbm", "jei/test"),
            base,
            payloads,
            outputs
        );
        DynamicCraftingRecipeExtension extension = new DynamicCraftingRecipeExtension(recipe);
        IRecipeLayout layout = Mockito.mock(IRecipeLayout.class);
        IGuiItemStackGroup slots = Mockito.mock(IGuiItemStackGroup.class);
        Mockito.when(layout.getItemStacks()).thenReturn(slots);
        IIngredients ingredients = Mockito.mock(IIngredients.class);

        extension.setIngredients(ingredients);
        extension.setRecipe(layout, ingredients);

        ArgumentCaptor<List<List<ItemStack>>> inputs = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<List<List<ItemStack>>> results = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<List<ItemStack>> baseSlot = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<List<ItemStack>> payloadSlot = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<List<ItemStack>> outputSlot = ArgumentCaptor.forClass(List.class);
        Mockito.verify(ingredients).setInputLists(Mockito.eq(VanillaTypes.ITEM), inputs.capture());
        Mockito.verify(ingredients).setOutputLists(Mockito.eq(VanillaTypes.ITEM), results.capture());
        Assertions.assertEquals(2, inputs.getValue().size());
        assertItems(inputs.getValue().get(0), Items.CHEST);
        assertItems(inputs.getValue().get(1), Items.APPLE, Items.STICK);
        Assertions.assertEquals(1, results.getValue().size());
        assertItems(results.getValue().get(0), Items.BARREL, Items.OAK_BOAT);
        Mockito.verify(slots).set(Mockito.eq(1), baseSlot.capture());
        Mockito.verify(slots).set(Mockito.eq(2), payloadSlot.capture());
        Mockito.verify(slots).set(Mockito.eq(0), outputSlot.capture());
        assertItems(baseSlot.getValue(), Items.CHEST);
        assertItems(payloadSlot.getValue(), Items.APPLE, Items.STICK);
        assertItems(outputSlot.getValue(), Items.BARREL, Items.OAK_BOAT);
        Mockito.verify(layout).setShapeless();
    }

    @SuppressWarnings("unchecked")
    @Test
    public void focusedOutputShowsOnlyItsMatchingPayloadAndOutput() {
        ItemStack base = new ItemStack(Items.CHEST);
        List<ItemStack> payloads = Arrays.asList(new ItemStack(Items.OAK_PLANKS), new ItemStack(Items.BIRCH_PLANKS));
        List<ItemStack> outputs = Arrays.asList(createLoadedCarrier("oak_planks"), createLoadedCarrier("birch_planks"));
        DynamicCraftingRecipe recipe = JeiDynamicRecipeFactory.create(
            new ResourceLocation("icbm", "jei/focused_output"),
            base,
            payloads,
            outputs,
            JeiDynamicRecipeFactoryTest::getItemKey,
            stack -> stack.getTag().getString("cargo")
        );
        IRecipeLayout layout = Mockito.mock(IRecipeLayout.class);
        IGuiItemStackGroup slots = Mockito.mock(IGuiItemStackGroup.class);
        IFocus focus = Mockito.mock(IFocus.class);
        Mockito.when(layout.getItemStacks()).thenReturn(slots);
        Mockito.when(layout.getFocus()).thenReturn(focus);
        Mockito.when(focus.getValue()).thenReturn(outputs.get(1));
        Mockito.when(focus.getMode()).thenReturn(IFocus.Mode.OUTPUT);

        new DynamicCraftingRecipeExtension(recipe).setRecipe(layout, Mockito.mock(IIngredients.class));

        ArgumentCaptor<List<ItemStack>> payloadSlot = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<List<ItemStack>> outputSlot = ArgumentCaptor.forClass(List.class);
        Mockito.verify(slots).set(Mockito.eq(2), payloadSlot.capture());
        Mockito.verify(slots).set(Mockito.eq(0), outputSlot.capture());
        assertItems(payloadSlot.getValue(), Items.BIRCH_PLANKS);
        assertItems(outputSlot.getValue(), Items.CHEST);
        Assertions.assertEquals("birch_planks", outputSlot.getValue().get(0).getTag().getString("cargo"));
    }

    @Test
    public void rejectsPayloadAndOutputOptionsThatAreNotPaired() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> JeiDynamicRecipeFactory.create(
            new ResourceLocation("icbm", "jei/unpaired"),
            new ItemStack(Items.CHEST),
            Arrays.asList(new ItemStack(Items.APPLE), new ItemStack(Items.STICK)),
            Collections.singletonList(new ItemStack(Items.BARREL))
        ));
    }

    private static void assertItems(List<ItemStack> stacks, Item... expected) {
        Assertions.assertEquals(expected.length, stacks.size());
        for (int index = 0; index < expected.length; index++) {
            Assertions.assertEquals(expected[index], stacks.get(index).getItem());
        }
    }

    private static ItemStack createLoadedCarrier(String cargo) {
        ItemStack stack = new ItemStack(Items.CHEST);
        stack.getOrCreateTag().putString("cargo", cargo);
        return stack;
    }

    private static String getItemKey(ItemStack stack) {
        return stack.getItem().getRegistryName().toString() + "|" + stack.getDamage();
    }
}