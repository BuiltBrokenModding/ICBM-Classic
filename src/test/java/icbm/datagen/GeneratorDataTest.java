package icbm.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;

@Tag("unit")
@DisplayName("Generator block data")
public class GeneratorDataTest {

    @Test
    @DisplayName("uses the furnace model for all horizontal facings and its item")
    public void usesFurnaceModels() throws Exception {
        JsonObject variants = readJson("assets/icbm/blockstates/generator.json").getAsJsonObject("variants");
        String[] facings = {"north", "south", "east", "west"};
        int[] rotations = {0, 180, 90, 270};
        for (int i = 0; i < facings.length; i++) {
            JsonObject variant = variants.getAsJsonObject("facing=" + facings[i]);
            Assertions.assertEquals("minecraft:block/furnace", variant.get("model").getAsString(), facings[i]);
            Assertions.assertEquals(rotations[i], variant.has("y") ? variant.get("y").getAsInt() : 0, facings[i]);
        }
        Assertions.assertEquals(4, variants.size());

        JsonObject itemModel = readJson("assets/icbm/models/item/generator.json");
        Assertions.assertEquals("block/furnace", itemModel.get("parent").getAsString());
    }

    @Test
    @DisplayName("drops itself and is named Generator")
    public void dropsItselfAndHasDisplayName() throws Exception {
        JsonObject loot = readJson("data/icbm/loot_tables/blocks/generator.json");
        JsonArray entries = loot.getAsJsonArray("pools").get(0).getAsJsonObject().getAsJsonArray("entries");
        Assertions.assertEquals("icbm:generator", entries.get(0).getAsJsonObject().get("name").getAsString());

        JsonObject translations = readJson("assets/icbm/lang/en_us.json");
        Assertions.assertEquals("Generator", translations.get("block.icbm.generator").getAsString());
    }

    private JsonObject readJson(String resourcePath) throws Exception {
        URL resource = getClass().getClassLoader().getResource(resourcePath);
        Assertions.assertNotNull(resource, "Missing resource: " + resourcePath);
        try (InputStreamReader reader = new InputStreamReader(resource.openStream(), StandardCharsets.UTF_8)) {
            return new JsonParser().parse(reader).getAsJsonObject();
        }
    }
}