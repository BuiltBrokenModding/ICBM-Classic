package icbm.classic.content.recipes;

import com.builtbroken.mc.testing.junit.helpers.CraftingGridType;
import com.builtbroken.mc.testing.junit.helpers.CraftingHelper;
import com.builtbroken.mc.testing.junit.helpers.FurnaceHelper;
import com.builtbroken.mc.testing.junit.helpers.RecipeLoadingHelper;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import icbm.classic.RecipeTestHelper;
import icbm.classic.content.cargo.RecipeCargoData;
import icbm.classic.content.cluster.bomblet.RecipeBomblet;
import icbm.classic.content.cluster.missile.RecipeCluster;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// TODO migrate this to TestKit for reuse
public class GeneratedRecipeCraftingTest {
    private static final String RECIPE_RESOURCE_ROOT = "data/icbm/recipes";
    private static final String TAG_RESOURCE_ROOT = "data/icbm/tags/items";
    private static final Set<String> DYNAMIC_RECIPE_IDS = new HashSet<String>(Arrays.asList(
        RecipeCargoData.PARACHUTE_RECIPE_ID,
        RecipeCargoData.BALLOON_RECIPE_ID,
        RecipeCluster.RECIPE_ID,
        RecipeBomblet.RECIPE_ID
    ));

    private static Path recipeDirectory;
    private static List<GeneratedRecipe> recipes;

    @BeforeAll
    public static void setUpTestManager() throws Exception {
        RecipeTestHelper.setUp("generated-recipe-crafting");
        recipeDirectory = getResourcePath(RECIPE_RESOURCE_ROOT);
        registerGeneratedItemFixtures();
        recipes = loadGeneratedRecipes();
    }

    @AfterAll
    public static void tearDown() {
        RecipeTestHelper.tearDown();
    }

    @TestFactory
    public Stream<DynamicTest> craftsOrSmeltsEveryNonDynamicRecipe() {
        Assertions.assertFalse(recipes.isEmpty(), "No generated non-dynamic recipes were found");
        return recipes.stream().map(recipe -> DynamicTest.dynamicTest(recipe.id.toString(), () -> assertRecipeWorks(recipe)));
    }

    private static void assertRecipeWorks(GeneratedRecipe generatedRecipe) {
        IRecipe<?> recipe = RecipeTestHelper.getWorld().getRecipeManager().getRecipes().stream()
            .filter(loadedRecipe -> generatedRecipe.id.equals(loadedRecipe.getId()))
            .findFirst()
            .orElse(null);
        Assertions.assertNotNull(recipe, "Recipe did not load: " + generatedRecipe.id);

        if ("minecraft:smelting".equals(generatedRecipe.type)) {
            Assertions.assertEquals(1, recipe.getIngredients().size(), generatedRecipe.id.toString());
            ItemStack input = firstIngredientStack(recipe.getIngredients().get(0), generatedRecipe.id);
            FurnaceHelper.assertSmelts(RecipeTestHelper.getWorld(), recipe.getRecipeOutput(), input);
            return;
        }

        Assertions.assertEquals("minecraft:crafting_shaped".equals(generatedRecipe.type), recipe instanceof ShapedRecipe,
            "Unexpected crafting recipe implementation for " + generatedRecipe.id);
        ItemStack[] inputs = craftingInputs(recipe, generatedRecipe.id);
        CraftingHelper.assertCrafts(RecipeTestHelper.getPlayer(), RecipeTestHelper.getWorld(), recipe.getRecipeOutput(),
            CraftingGridType.CRAFTING_TABLE, inputs);
    }

    private static ItemStack[] craftingInputs(IRecipe<?> recipe, ResourceLocation recipeId) {
        ItemStack[] inputs = new ItemStack[9];
        Arrays.fill(inputs, ItemStack.EMPTY);
        List<Ingredient> ingredients = recipe.getIngredients();
        if (recipe instanceof ShapedRecipe) {
            ShapedRecipe shapedRecipe = (ShapedRecipe) recipe;
            Assertions.assertEquals(shapedRecipe.getRecipeWidth() * shapedRecipe.getRecipeHeight(), ingredients.size(), recipeId.toString());
            for (int i = 0; i < ingredients.size(); i++) {
                inputs[(i / shapedRecipe.getRecipeWidth()) * 3 + (i % shapedRecipe.getRecipeWidth())] =
                    firstIngredientStack(ingredients.get(i), recipeId);
            }
        } else {
            Assertions.assertTrue(ingredients.size() <= inputs.length, "Too many ingredients for crafting table: " + recipeId);
            for (int i = 0; i < ingredients.size(); i++) {
                inputs[i] = firstIngredientStack(ingredients.get(i), recipeId);
            }
        }
        return inputs;
    }

    private static ItemStack firstIngredientStack(Ingredient ingredient, ResourceLocation recipeId) {
        if (ingredient == Ingredient.EMPTY) {
            return ItemStack.EMPTY;
        }
        ItemStack[] matchingStacks = ingredient.getMatchingStacks();
        Assertions.assertTrue(matchingStacks.length > 0, "Recipe ingredient has no registered items: " + recipeId);
        return matchingStacks[0].copy();
    }

    private static List<GeneratedRecipe> loadGeneratedRecipes() throws IOException {
        List<Path> recipeFiles;
        try (Stream<Path> paths = Files.walk(recipeDirectory)) {
            recipeFiles = paths.filter(Files::isRegularFile)
                .filter(path -> path.getFileName().toString().endsWith(".json"))
                .sorted()
                .collect(Collectors.toList());
        }

        List<GeneratedRecipe> loadedRecipes = new ArrayList<GeneratedRecipe>();
        List<IRecipe<?>> recipeInstances = new ArrayList<IRecipe<?>>();
        for (Path recipeFile : recipeFiles) {
            String recipePath = recipeDirectory.relativize(recipeFile).toString().replace('\\', '/');
            recipePath = recipePath.substring(0, recipePath.length() - ".json".length());
            ResourceLocation recipeId = new ResourceLocation("icbm", recipePath);
            JsonObject recipeJson = readJson(recipeFile);
            String recipeType = recipeJson.get("type").getAsString();

            if (DYNAMIC_RECIPE_IDS.contains(recipeId.getPath())) {
                continue;
            }
            Assertions.assertTrue("minecraft:crafting_shaped".equals(recipeType)
                || "minecraft:crafting_shapeless".equals(recipeType)
                || "minecraft:smelting".equals(recipeType), "Unexpected non-dynamic recipe type: " + recipeId + " (" + recipeType + ")");
            Assertions.assertTrue(RecipeLoadingHelper.loadRecipe(RecipeTestHelper.getWorld(), recipeId, recipeFile),
                "Recipe was not loaded: " + recipeId);
            IRecipe<?> loadedRecipe = RecipeTestHelper.getWorld().getRecipeManager().getRecipes().stream()
                .filter(recipe -> recipeId.equals(recipe.getId()))
                .findFirst()
                .orElse(null);
            Assertions.assertNotNull(loadedRecipe, "Recipe loader did not register: " + recipeId);
            recipeInstances.add(loadedRecipe);
            loadedRecipes.add(new GeneratedRecipe(recipeId, recipeType));
        }
        RecipeTestHelper.registerRecipes(recipeInstances);
        return loadedRecipes;
    }

    private static void registerGeneratedItemFixtures() throws Exception {
        Set<ResourceLocation> itemIds = new HashSet<ResourceLocation>();
        collectItemIds(recipeDirectory, itemIds);
        collectItemIds(getResourcePath(TAG_RESOURCE_ROOT), itemIds);
        itemIds.add(new ResourceLocation("icbm", "test_uranium_ingot_a"));
        itemIds.add(new ResourceLocation("icbm", "test_uranium_ingot_b"));

        for (ResourceLocation itemId : itemIds) {
            if ("icbm".equals(itemId.getNamespace()) && Registry.ITEM.getOrDefault(itemId) == Items.AIR) {
                Registry.register(Registry.ITEM, itemId, new Item(new Item.Properties()));
            }
        }
    }

    private static void collectItemIds(Path directory, Set<ResourceLocation> itemIds) throws IOException {
        List<Path> jsonFiles;
        try (Stream<Path> paths = Files.walk(directory)) {
            jsonFiles = paths.filter(Files::isRegularFile)
                .filter(path -> path.getFileName().toString().endsWith(".json"))
                .collect(Collectors.toList());
        }
        for (Path jsonFile : jsonFiles) {
            collectItemIds(readJson(jsonFile), itemIds);
        }
    }

    private static void collectItemIds(JsonElement element, Set<ResourceLocation> itemIds) {
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            JsonElement item = object.get("item");
            if (item != null && item.isJsonPrimitive() && item.getAsJsonPrimitive().isString()) {
                itemIds.add(new ResourceLocation(item.getAsString()));
            }
            for (java.util.Map.Entry<String, JsonElement> entry : object.entrySet()) {
                collectItemIds(entry.getValue(), itemIds);
            }
        } else if (element.isJsonArray()) {
            for (JsonElement entry : element.getAsJsonArray()) {
                collectItemIds(entry, itemIds);
            }
        } else if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            String value = element.getAsString();
            if (value.contains(":") && !value.startsWith("#")) {
                itemIds.add(new ResourceLocation(value));
            }
        }
    }

    private static JsonObject readJson(Path path) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8)) {
            return new JsonParser().parse(reader).getAsJsonObject();
        }
    }

    private static Path getResourcePath(String resourcePath) throws IOException, URISyntaxException {
        URL resource = GeneratedRecipeCraftingTest.class.getClassLoader().getResource(resourcePath);
        Assertions.assertNotNull(resource, "Missing generated resource directory: " + resourcePath);
        return java.nio.file.Paths.get(resource.toURI());
    }

    private static class GeneratedRecipe {
        private final ResourceLocation id;
        private final String type;

        private GeneratedRecipe(ResourceLocation id, String type) {
            this.id = id;
            this.type = type;
        }
    }
}
