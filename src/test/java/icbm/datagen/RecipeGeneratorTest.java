package icbm.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class RecipeGeneratorTest {

    private static final String[] GRENADE_SUFFIXES = {
        "condensed", "shrapnel", "incendiary", "debilitation", "chemical", "anvil", "repulsive", "attractive", "color", "smoke"
    };
    private static final String[] EXPLOSIVE_SUFFIXES = {
        "condensed", "shrapnel", "incendiary", "debilitation", "chemical", "anvil", "repulsive", "attractive", "color", "smoke",
        "fragmentation", "contagious", "sonic", "breaching", "thermobaric", "nuclear", "emp", "exothermic", "endothermic",
        "gravity", "ender", "antimatter", "redmatter"
    };

    @Test
    public void generatesRecipesForRegisteredGrenades() throws Exception {
        for (String suffix : GRENADE_SUFFIXES) {
            assertRecipe("grenade_" + suffix, "s", "minecraft:string", suffix);
        }
    }

    @Test
    public void generatesRecipesForRegisteredExplosiveMinecarts() throws Exception {
        for (String suffix : EXPLOSIVE_SUFFIXES) {
            assertRecipe("minecart_explosive_" + suffix, "c", "minecraft:minecart", suffix);
        }
    }

    @Test
    public void generatesRecipesForRegisteredExplosiveMissiles() throws Exception {
        for (String suffix : EXPLOSIVE_SUFFIXES) {
            JsonObject recipe = assertRecipe("missile_explosive_" + suffix, "f", "minecraft:flint_and_steel", suffix);
            JsonObject keys = recipe.getAsJsonObject("key");
            assertIngredientAlternative(keys, "i", "tag", "forge:ingots/steel");
            assertIngredientAlternative(keys, "i", "item", "icbm:ingot_steel");
            assertIngredientAlternative(keys, "c", "tag", "forge:circuit_basic");
            assertIngredientAlternative(keys, "c", "item", "icbm:circuit_basic");
        }
    }

    @Test
    public void generatesRecipesForLegacyCraftingMaterials() throws Exception {
        assertRecipeItem("battery", "icbm:battery");
        assertRecipeItem("circuit_basic", "icbm:circuit_basic");
        assertRecipeItem("circuit_advanced", "icbm:circuit_advanced");
        assertRecipeItem("circuit_elite", "icbm:circuit_elite");
        assertRecipeItem("clump_steel", "icbm:clump_steel");
        assertRecipeItem("plate_steel", "icbm:plate_steel");
        assertRecipeItem("wire_copper", "icbm:wire_copper");
        assertRecipeItem("wire_gold", "icbm:wire_gold");
        assertRecipeItem("explosive_emp", "icbm:explosive_emp");
        assertRecipeItem("steel_ingot_from_clump", "icbm:ingot_steel");
        assertRecipeItem("iron_ingot_from_plate", "minecraft:iron_ingot");

        JsonObject batteryKeys = getRecipe("battery").getAsJsonObject("key");
        assertIngredientAlternative(batteryKeys, "C", "item", "icbm:ingot_copper");
        assertIngredientAlternative(batteryKeys, "S", "item", "icbm:dust_sulfur");
        assertIngredientAlternative(batteryKeys, "I", "item", "minecraft:iron_ingot");
        assertIngredientAlternative(getRecipe("wire_gold").getAsJsonObject("key"), "g", "item", "minecraft:gold_ingot");
        JsonObject advancedCircuitKeys = getRecipe("circuit_advanced").getAsJsonObject("key");
        assertIngredientAlternative(advancedCircuitKeys, "b", "tag", "forge:circuit_basic");
        assertIngredientAlternative(advancedCircuitKeys, "b", "item", "icbm:circuit_basic");
        JsonObject eliteCircuitKeys = getRecipe("circuit_elite").getAsJsonObject("key");
        assertIngredientAlternative(eliteCircuitKeys, "b", "tag", "forge:circuit_basic");
        assertIngredientAlternative(eliteCircuitKeys, "b", "item", "icbm:circuit_basic");
        assertIngredientAlternative(eliteCircuitKeys, "i", "item", "minecraft:gold_ingot");

        Assertions.assertEquals(4, getRecipe("circuit_basic").getAsJsonObject("result").get("count").getAsInt());
        Assertions.assertEquals(18, getRecipe("wire_copper").getAsJsonObject("result").get("count").getAsInt());
        Assertions.assertEquals(18, getRecipe("wire_gold").getAsJsonObject("result").get("count").getAsInt());
    }

    private void assertRecipeItem(String recipeId, String itemId) throws Exception {
        JsonElement result = getRecipe(recipeId).get("result");
        String actual = result.isJsonObject() ? result.getAsJsonObject().get("item").getAsString() : result.getAsString();
        Assertions.assertEquals(itemId, actual);
    }

    private void assertIngredientAlternative(JsonObject keys, String key, String field, String expected) {
        JsonElement ingredientEntry = keys.get(key);
        JsonArray alternatives = ingredientEntry.isJsonArray() ? ingredientEntry.getAsJsonArray() : new JsonArray();
        if (!ingredientEntry.isJsonArray()) {
            alternatives.add(ingredientEntry);
        }
        boolean found = false;
        for (JsonElement alternative : alternatives) {
            JsonObject ingredient = alternative.getAsJsonObject();
            if (ingredient.has(field) && expected.equals(ingredient.get(field).getAsString())) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found, "Missing " + field + " ingredient " + expected + " for key " + key);
    }

    private JsonObject assertRecipe(String outputId, String baseKey, String baseItemId, String explosiveSuffix) throws Exception {
        JsonObject recipe = getRecipe(outputId);

        Assertions.assertEquals("icbm:" + outputId, recipe.getAsJsonObject("result").get("item").getAsString());
        JsonObject keys = recipe.getAsJsonObject("key");
        Assertions.assertEquals(baseItemId, keys.getAsJsonObject(baseKey).get("item").getAsString());
        Assertions.assertEquals("icbm:explosive_" + explosiveSuffix, keys.getAsJsonObject("x").get("item").getAsString());
        return recipe;
    }

    private JsonObject getRecipe(String recipeId) throws Exception {
        String resourcePath = "data/icbm/recipes/" + recipeId + ".json";
        URL resource = getClass().getClassLoader().getResource(resourcePath);
        Assertions.assertNotNull(resource, "Missing generated recipe resource: " + resourcePath);

        try (InputStreamReader reader = new InputStreamReader(resource.openStream(), StandardCharsets.UTF_8)) {
            return new JsonParser().parse(reader).getAsJsonObject();
        }
    }
}