package icbm.datagen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class ItemModelGeneratorTest {

    private static final String[] CRAFTING_ITEMS = {
        "battery", "circuit_basic", "circuit_advanced", "circuit_elite", "clump_steel", "ingot_copper",
        "ingot_steel", "plate_iron", "plate_steel", "wire_copper", "wire_gold"
    };

    @Test
    public void craftingItemsUseTheirLegacyTextures() throws Exception {
        for (String item : CRAFTING_ITEMS) {
            String modelPath = "assets/icbm/models/item/" + item + ".json";
            URL model = getClass().getClassLoader().getResource(modelPath);
            Assertions.assertNotNull(model, "Missing generated item model: " + modelPath);

            JsonObject modelJson;
            try (InputStreamReader reader = new InputStreamReader(model.openStream(), StandardCharsets.UTF_8)) {
                modelJson = new JsonParser().parse(reader).getAsJsonObject();
            }

            Assertions.assertEquals("item/generated", modelJson.get("parent").getAsString(), item);
            Assertions.assertEquals("icbm:items/" + item, modelJson.getAsJsonObject("textures").get("layer0").getAsString(), item);

            String texturePath = "assets/icbm/textures/items/" + item + ".png";
            Assertions.assertNotNull(getClass().getClassLoader().getResource(texturePath), "Missing legacy crafting texture: " + texturePath);
        }
    }

    @Test
    public void missileModuleUsesTheLegacyMissileModel() throws Exception {
        String modelPath = "assets/icbm/models/item/missile_module.json";
        URL model = getClass().getClassLoader().getResource(modelPath);
        Assertions.assertNotNull(model, "Missing generated missile module model: " + modelPath);

        try (InputStreamReader reader = new InputStreamReader(model.openStream(), StandardCharsets.UTF_8)) {
            JsonObject modelJson = new JsonParser().parse(reader).getAsJsonObject();
            Assertions.assertEquals("icbm:item/base/missile", modelJson.get("parent").getAsString());
        }

        Assertions.assertNotNull(getClass().getClassLoader().getResource("assets/icbm/models/item/base/missile.json"));
    }

    @Test
    public void heldItemMissileUsesTheLegacyMissileModel() throws Exception {
        JsonObject model = readJson("assets/icbm/models/item/missile_held_item.json");

        Assertions.assertEquals("icbm:item/base/missile", model.get("parent").getAsString());
    }

    @Test
    public void loggedMissileModelsUseResolvableTextures() throws Exception {
        JsonObject attractive = readJson("assets/icbm/models/item/missile_explosive_attractive.json");
        JsonObject textures = attractive.getAsJsonObject("textures");
        for (JsonElement element : attractive.getAsJsonArray("elements")) {
            JsonObject faces = element.getAsJsonObject().getAsJsonObject("faces");
            for (Map.Entry<String, JsonElement> face : faces.entrySet()) {
                String texture = face.getValue().getAsJsonObject().get("texture").getAsString();
                if (texture.startsWith("#")) {
                    Assertions.assertTrue(textures.has(texture.substring(1)), "Undefined texture key " + texture);
                }
            }
        }

        JsonObject anvil = readJson("assets/icbm/models/item/missile_explosive_anvil.json");
        Assertions.assertEquals("minecraft:block/anvil", anvil.getAsJsonObject("textures").get("3").getAsString());

        JsonObject exothermic = readJson("assets/icbm/models/item/missile_explosive_exothermic.json");
        Assertions.assertEquals("minecraft:block/lava_flow", exothermic.getAsJsonObject("textures").get("3").getAsString());
    }

    @Test
    public void loggedSoundsUseTheCurrentAssetNamespace() throws Exception {
        JsonObject sounds = readJson("assets/icbm/sounds.json");
        for (String sound : new String[] {"meep", "radioactive_tick"}) {
            String soundName = sounds.getAsJsonObject(sound).getAsJsonArray("sounds")
                .get(0).getAsJsonObject().get("name").getAsString();
            Assertions.assertEquals("icbm:" + sound, soundName, sound);
            Assertions.assertNotNull(getClass().getClassLoader().getResource("assets/icbm/sounds/" + sound + ".ogg"), sound);
        }
    }

    private JsonObject readJson(String resourcePath) throws Exception {
        URL resource = getClass().getClassLoader().getResource(resourcePath);
        Assertions.assertNotNull(resource, "Missing resource: " + resourcePath);
        try (InputStreamReader reader = new InputStreamReader(resource.openStream(), StandardCharsets.UTF_8)) {
            return new JsonParser().parse(reader).getAsJsonObject();
        }
    }
}