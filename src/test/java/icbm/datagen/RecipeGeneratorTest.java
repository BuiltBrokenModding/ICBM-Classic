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

    @Test
    public void generatesLegacySaltpeterAcquisitionRecipes() throws Exception {
        JsonObject saltpeterClump = getRecipe("clump_saltpeter");
        assertRecipeOutput(saltpeterClump, "icbm:clump_saltpeter", 4);
        assertPattern(saltpeterClump, "DPD", "PWP", "DPD");
        JsonObject clumpKeys = saltpeterClump.getAsJsonObject("key");
        assertIngredientAlternative(clumpKeys, "D", "tag", "forge:dirt");
        assertIngredientAlternative(clumpKeys, "D", "item", "minecraft:dirt");
        assertIngredientAlternative(clumpKeys, "P", "tag", "minecraft:leaves");
        assertIngredientAlternative(clumpKeys, "P", "tag", "minecraft:saplings");
        assertIngredientAlternative(clumpKeys, "W", "item", "minecraft:water_bucket");

        JsonObject saltpeterDust = getRecipe("saltpeter_dust_from_clump");
        Assertions.assertEquals("minecraft:smelting", saltpeterDust.get("type").getAsString());
        Assertions.assertEquals("icbm:clump_saltpeter", saltpeterDust.getAsJsonObject("ingredient").get("item").getAsString());
        Assertions.assertEquals("icbm:dust_saltpeter", saltpeterDust.get("result").getAsString());
        Assertions.assertEquals(0.1, saltpeterDust.get("experience").getAsDouble(), 0.0001);
        Assertions.assertEquals(200, saltpeterDust.get("cookingtime").getAsInt());
    }

    @Test
    public void generatesRecipesForConcreteAndReinforcedGlass() throws Exception {
        JsonObject normalConcrete = getRecipe("concrete_normal");
        assertRecipeOutput(normalConcrete, "icbm:concrete_normal", 8);
        assertPattern(normalConcrete, "sgs", "gwg", "sgs");
        assertIngredientAlternative(normalConcrete.getAsJsonObject("key"), "s", "item", "minecraft:sand");
        assertIngredientAlternative(normalConcrete.getAsJsonObject("key"), "g", "item", "minecraft:gravel");
        assertIngredientAlternative(normalConcrete.getAsJsonObject("key"), "w", "item", "minecraft:water_bucket");

        JsonObject compactConcrete = getRecipe("concrete_compact");
        assertRecipeOutput(compactConcrete, "icbm:concrete_compact", 8);
        assertPattern(compactConcrete, "coc", "oco", "coc");
        assertIngredientAlternative(compactConcrete.getAsJsonObject("key"), "c", "item", "icbm:concrete_normal");
        assertIngredientAlternative(compactConcrete.getAsJsonObject("key"), "o", "item", "minecraft:obsidian");

        JsonObject reinforcedConcrete = getRecipe("concrete_reinforced");
        assertRecipeOutput(reinforcedConcrete, "icbm:concrete_reinforced", 8);
        assertPattern(reinforcedConcrete, "coc", "oco", "coc");
        assertIngredientAlternative(reinforcedConcrete.getAsJsonObject("key"), "c", "item", "icbm:concrete_compact");
        assertIngredientAlternative(reinforcedConcrete.getAsJsonObject("key"), "o", "tag", "forge:ingots/iron");
        assertIngredientAlternative(reinforcedConcrete.getAsJsonObject("key"), "o", "item", "minecraft:iron_ingot");

        JsonObject reinforcedGlass = getRecipe("glass_reinforced");
        assertRecipeOutput(reinforcedGlass, "icbm:glass_reinforced", 8);
        assertPattern(reinforcedGlass, "igi", "gig", "igi");
        assertIngredientAlternative(reinforcedGlass.getAsJsonObject("key"), "g", "item", "minecraft:glass");
        assertIngredientAlternative(reinforcedGlass.getAsJsonObject("key"), "i", "tag", "forge:ingots/iron");
        assertIngredientAlternative(reinforcedGlass.getAsJsonObject("key"), "i", "item", "minecraft:iron_ingot");
    }

    @Test
    public void generatesRecipesForCargoCarriers() throws Exception {
        JsonObject parachute = getRecipe("parachute");
        assertRecipeOutput(parachute, "icbm:parachute", 4);
        assertPattern(parachute, " C ", "CGC", "SSS");
        assertIngredientAlternative(parachute.getAsJsonObject("key"), "C", "item", "minecraft:white_carpet");
        assertIngredientAlternative(parachute.getAsJsonObject("key"), "G", "item", "minecraft:slime_ball");
        assertIngredientAlternative(parachute.getAsJsonObject("key"), "S", "item", "minecraft:string");

        JsonObject balloon = getRecipe("balloon");
        assertRecipeOutput(balloon, "icbm:balloon", 4);
        assertPattern(balloon, "SCS", "CGC", "SCS");
        assertIngredientAlternative(balloon.getAsJsonObject("key"), "C", "item", "minecraft:white_carpet");
        assertIngredientAlternative(balloon.getAsJsonObject("key"), "G", "item", "minecraft:blaze_powder");
        assertIngredientAlternative(balloon.getAsJsonObject("key"), "S", "item", "minecraft:string");
    }

    @Test
    public void generatesDynamicCargoRecipes() throws Exception {
        JsonObject parachuteCargo = getRecipe("parachute_cargo");
        Assertions.assertEquals("icbm:cargo_holder", parachuteCargo.get("type").getAsString());

        JsonObject balloonCargo = getRecipe("balloon_cargo");
        Assertions.assertEquals("icbm:cargo_holder", balloonCargo.get("type").getAsString());
    }

    @Test
    public void generatesDynamicClusterMissileRecipe() throws Exception {
        JsonObject clusterMissileCargo = getRecipe("cluster_missile_cargo");
        Assertions.assertEquals("icbm:cluster_missile", clusterMissileCargo.get("type").getAsString());
    }

    @Test
    public void remoteDetonatorUsesLegacyButtonAndSteelUnlockCriteria() throws Exception {
        JsonObject remoteDetonator = getRecipe("tool_detonator_remote");
        assertIngredientAlternative(remoteDetonator.getAsJsonObject("key"), "b", "item", "minecraft:oak_button");

        JsonObject criteria = getAdvancement("tool_detonator_remote").getAsJsonObject("criteria");
        Assertions.assertTrue(criteria.has("steel"));
        Assertions.assertTrue(criteria.has("icbm_steel"));
        Assertions.assertFalse(criteria.has("item"));
        Assertions.assertFalse(criteria.has("icbm_copper"));
        Assertions.assertEquals("forge:ingots/steel", criteria.getAsJsonObject("steel")
            .getAsJsonObject("conditions").getAsJsonArray("items").get(0).getAsJsonObject().get("tag").getAsString());
        Assertions.assertEquals("icbm:ingot_steel", criteria.getAsJsonObject("icbm_steel")
            .getAsJsonObject("conditions").getAsJsonArray("items").get(0).getAsJsonObject().get("item").getAsString());
    }

    private void assertRecipeOutput(JsonObject recipe, String itemId, int count) {
        JsonObject result = recipe.getAsJsonObject("result");
        Assertions.assertEquals(itemId, result.get("item").getAsString());
        Assertions.assertEquals(count, result.get("count").getAsInt());
    }

    private void assertPattern(JsonObject recipe, String... expectedLines) {
        JsonArray pattern = recipe.getAsJsonArray("pattern");
        Assertions.assertEquals(expectedLines.length, pattern.size());
        for (int i = 0; i < expectedLines.length; i++) {
            Assertions.assertEquals(expectedLines[i], pattern.get(i).getAsString());
        }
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

    private JsonObject getAdvancement(String recipeId) throws Exception {
        String resourcePath = "data/icbm/advancements/recipes/icbm/" + recipeId + ".json";
        URL resource = getClass().getClassLoader().getResource(resourcePath);
        Assertions.assertNotNull(resource, "Missing generated recipe advancement: " + resourcePath);

        try (InputStreamReader reader = new InputStreamReader(resource.openStream(), StandardCharsets.UTF_8)) {
            return new JsonParser().parse(reader).getAsJsonObject();
        }
    }
}