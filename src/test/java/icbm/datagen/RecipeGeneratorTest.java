package icbm.datagen;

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
            Assertions.assertEquals("forge:ingots/steel", keys.getAsJsonObject("i").get("tag").getAsString());
            Assertions.assertEquals("forge:circuit_basic", keys.getAsJsonObject("c").get("tag").getAsString());
        }
    }

    private JsonObject assertRecipe(String outputId, String baseKey, String baseItemId, String explosiveSuffix) throws Exception {
        String resourcePath = "data/icbm/recipes/" + outputId + ".json";
        URL resource = getClass().getClassLoader().getResource(resourcePath);
        Assertions.assertNotNull(resource, "Missing generated recipe resource: " + resourcePath);

        JsonObject recipe;
        try (InputStreamReader reader = new InputStreamReader(resource.openStream(), StandardCharsets.UTF_8)) {
            recipe = new JsonParser().parse(reader).getAsJsonObject();
        }

        Assertions.assertEquals("icbm:" + outputId, recipe.getAsJsonObject("result").get("item").getAsString());
        JsonObject keys = recipe.getAsJsonObject("key");
        Assertions.assertEquals(baseItemId, keys.getAsJsonObject(baseKey).get("item").getAsString());
        Assertions.assertEquals("icbm:explosive_" + explosiveSuffix, keys.getAsJsonObject("x").get("item").getAsString());
        return recipe;
    }
}