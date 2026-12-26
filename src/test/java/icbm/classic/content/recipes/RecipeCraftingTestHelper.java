package icbm.classic.content.recipes;

import com.builtbroken.mc.testing.junit.helpers.CraftingGridType;
import com.builtbroken.mc.testing.junit.helpers.CraftingHelper;
import com.builtbroken.mc.testing.junit.helpers.FurnaceHelper;
import com.builtbroken.mc.testing.junit.helpers.RecipeLoadingHelper;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import icbm.classic.RecipeTestHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DynamicTest;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class RecipeCraftingTestHelper {
    private static final String RECIPE_RESOURCE_ROOT = "data/icbm/recipes";
    private static final String TAG_RESOURCE_ROOT = "data/icbm/tags/items";
    private static final Set<String> DYNAMIC_RECIPE_IDS = new HashSet<String>(Arrays.asList(
        "parachute_cargo", "balloon_cargo", "cluster_missile_cargo", "bomblet_condensed"
    ));

    private static Map<ResourceLocation, IRecipe<?>> recipes;

    private RecipeCraftingTestHelper() {
    }

    static void setUp(String name) throws Exception {
        RecipeTestHelper.setUp(name);
        registerGeneratedItemFixtures();
        recipes = loadGeneratedRecipes();
    }

    static void tearDown() {
        RecipeTestHelper.tearDown();
    }

    static Stream<DynamicTest> tests(List<RecipeCase> recipeCases) {
        Map<ResourceLocation, Integer> occurrences = new HashMap<ResourceLocation, Integer>();
        return recipeCases.stream().map(recipeCase -> {
            int occurrence = occurrences.containsKey(recipeCase.id) ? occurrences.get(recipeCase.id) + 1 : 1;
            occurrences.put(recipeCase.id, occurrence);
            String testName = recipeCase.id.toString();
            if (occurrence > 1) {
                testName += " alternative " + occurrence;
            }
            return DynamicTest.dynamicTest(testName, () -> assertRecipeWorks(recipeCase));
        });
    }

    static void assertCompleteStaticRecipeCoverage(List<RecipeCase>... groups) {
        Set<ResourceLocation> expectedRecipeIds = new HashSet<ResourceLocation>();
        for (List<RecipeCase> group : groups) {
            for (RecipeCase recipeCase : group) {
                expectedRecipeIds.add(recipeCase.id);
            }
        }
        Assertions.assertEquals(recipes.keySet(), expectedRecipeIds,
            "Manual expectations must cover every generated non-dynamic recipe exactly by ID");
    }

    static RecipeCase shaped(String recipeId, String outputId, int outputCount, String[] pattern, Object... keyMappings) {
        Map<Character, String> ingredients = ingredientMap(keyMappings);
        String[] inputs = new String[9];
        for (int row = 0; row < pattern.length; row++) {
            Assertions.assertTrue(pattern[row].length() <= 3, "Recipe pattern exceeds crafting grid width: " + recipeId);
            for (int column = 0; column < pattern[row].length(); column++) {
                char symbol = pattern[row].charAt(column);
                if (symbol != ' ') {
                    String itemId = ingredients.get(symbol);
                    Assertions.assertNotNull(itemId, "No expected item for recipe key " + symbol + " in " + recipeId);
                    inputs[row * 3 + column] = itemId;
                }
            }
        }
        return new RecipeCase(recipeId, outputId, outputCount, inputs, null);
    }

    static RecipeCase shapeless(String recipeId, String outputId, int outputCount, String... inputIds) {
        Assertions.assertTrue(inputIds.length <= 9, "Too many ingredients for crafting table: " + recipeId);
        String[] inputs = new String[9];
        for (int i = 0; i < inputIds.length; i++) {
            inputs[i] = inputIds[i];
        }
        return new RecipeCase(recipeId, outputId, outputCount, inputs, null);
    }

    static RecipeCase smelting(String recipeId, String outputId, String inputId) {
        return new RecipeCase(recipeId, outputId, 1, null, inputId);
    }

    private static Map<Character, String> ingredientMap(Object... keyMappings) {
        Assertions.assertEquals(0, keyMappings.length % 2, "Expected key/item pairs");
        Map<Character, String> ingredients = new LinkedHashMap<Character, String>();
        for (int i = 0; i < keyMappings.length; i += 2) {
            Assertions.assertTrue(keyMappings[i] instanceof Character, "Recipe key must be a character");
            Assertions.assertTrue(keyMappings[i + 1] instanceof String, "Recipe ingredient must be an item ID");
            ingredients.put((Character) keyMappings[i], (String) keyMappings[i + 1]);
        }
        return ingredients;
    }

    private static void assertRecipeWorks(RecipeCase recipeCase) {
        IRecipe<?> recipe = recipes.get(recipeCase.id);
        Assertions.assertNotNull(recipe, "Recipe did not load: " + recipeCase.id);
        ItemStack expectedOutput = stack(recipeCase.outputId, recipeCase.outputCount);
        ItemStack declaredOutput = recipe.getRecipeOutput();
        Assertions.assertEquals(expectedOutput.getItem(), declaredOutput.getItem(), "Unexpected output item for " + recipeCase.id);
        Assertions.assertEquals(expectedOutput.getCount(), declaredOutput.getCount(), "Unexpected output count for " + recipeCase.id);

        if (recipeCase.smeltingInputId != null) {
            FurnaceHelper.assertSmelts(RecipeTestHelper.getWorld(), expectedOutput, stack(recipeCase.smeltingInputId));
        } else {
            ItemStack[] inputs = new ItemStack[9];
            for (int i = 0; i < recipeCase.inputs.length; i++) {
                inputs[i] = recipeCase.inputs[i] == null ? ItemStack.EMPTY : stack(recipeCase.inputs[i]);
            }
            CraftingHelper.assertCrafts(RecipeTestHelper.getPlayer(), RecipeTestHelper.getWorld(), expectedOutput,
                CraftingGridType.CRAFTING_TABLE, inputs);
        }
    }

    private static ItemStack stack(String itemId) {
        return stack(itemId, 1);
    }

    private static ItemStack stack(String itemId, int count) {
        Item item = Registry.ITEM.getOrDefault(new ResourceLocation(itemId));
        Assertions.assertNotSame(Items.AIR, item, "Missing item fixture: " + itemId);
        return new ItemStack(item, count);
    }

    private static Map<ResourceLocation, IRecipe<?>> loadGeneratedRecipes() throws IOException, URISyntaxException {
        Path recipeDirectory = getResourcePath(RECIPE_RESOURCE_ROOT);
        List<Path> recipeFiles;
        try (Stream<Path> paths = Files.walk(recipeDirectory)) {
            recipeFiles = paths.filter(Files::isRegularFile)
                .filter(path -> path.getFileName().toString().endsWith(".json"))
                .sorted()
                .collect(Collectors.toList());
        }

        Map<ResourceLocation, IRecipe<?>> loadedRecipes = new LinkedHashMap<ResourceLocation, IRecipe<?>>();
        List<IRecipe<?>> recipeInstances = new ArrayList<IRecipe<?>>();
        for (Path recipeFile : recipeFiles) {
            String recipePath = recipeDirectory.relativize(recipeFile).toString().replace('\\', '/');
            recipePath = recipePath.substring(0, recipePath.length() - ".json".length());
            ResourceLocation recipeId = new ResourceLocation("icbm", recipePath);
            if (DYNAMIC_RECIPE_IDS.contains(recipeId.getPath())) {
                continue;
            }
            Assertions.assertTrue(RecipeLoadingHelper.loadRecipe(RecipeTestHelper.getWorld(), recipeId, recipeFile),
                "Recipe was not loaded: " + recipeId);
            IRecipe<?> recipe = RecipeTestHelper.getWorld().getRecipeManager().getRecipes().stream()
                .filter(loadedRecipe -> recipeId.equals(loadedRecipe.getId()))
                .findFirst()
                .orElse(null);
            Assertions.assertNotNull(recipe, "Recipe loader did not register: " + recipeId);
            loadedRecipes.put(recipeId, recipe);
            recipeInstances.add(recipe);
        }
        RecipeTestHelper.registerRecipes(recipeInstances);
        return loadedRecipes;
    }

    private static void registerGeneratedItemFixtures() throws IOException, URISyntaxException {
        Set<ResourceLocation> itemIds = new HashSet<ResourceLocation>();
        collectItemIds(getResourcePath(RECIPE_RESOURCE_ROOT), itemIds);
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
            JsonObject json = readJson(jsonFile);
            collectItemIds(json, itemIds);
        }
    }

    private static void collectItemIds(JsonElement element, Set<ResourceLocation> itemIds) {
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            JsonElement item = object.get("item");
            if (item != null && item.isJsonPrimitive() && item.getAsJsonPrimitive().isString()) {
                itemIds.add(new ResourceLocation(item.getAsString()));
            }
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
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
        URL resource = RecipeCraftingTestHelper.class.getClassLoader().getResource(resourcePath);
        Assertions.assertNotNull(resource, "Missing generated resource directory: " + resourcePath);
        return java.nio.file.Paths.get(resource.toURI());
    }

    static final class RecipeCase {
        private final ResourceLocation id;
        private final String outputId;
        private final int outputCount;
        private final String[] inputs;
        private final String smeltingInputId;

        private RecipeCase(String recipeId, String outputId, int outputCount, String[] inputs, String smeltingInputId) {
            this.id = new ResourceLocation("icbm", recipeId);
            this.outputId = outputId.contains(":") ? outputId : "icbm:" + outputId;
            this.outputCount = outputCount;
            this.inputs = inputs;
            this.smeltingInputId = smeltingInputId;
        }
    }
}