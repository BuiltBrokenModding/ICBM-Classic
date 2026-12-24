package icbm.datagen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;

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
}