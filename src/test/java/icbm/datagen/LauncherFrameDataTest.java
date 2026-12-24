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
import java.util.Map;

public class LauncherFrameDataTest {

    private static final String[] FRAME_BLOCKS = {"launcher_frame", "launcher_frame_base", "launcher_frame_top"};
    private static final String[] SECTIONS = {"base", "middle", "top"};
    private static final String[] MODELS = {"launcher_frame_base", "launcher_frame", "launcher_frame_top"};

    @Test
    public void frameBlockstatesProvideModelsForEachDynamicSection() throws Exception {
        for (String block : FRAME_BLOCKS) {
            JsonObject variants = readJson("assets/icbm/blockstates/" + block + ".json").getAsJsonObject("variants");
            for (int sectionIndex = 0; sectionIndex < SECTIONS.length; sectionIndex++) {
                String section = SECTIONS[sectionIndex];
                int facingCount = 0;
                for (Map.Entry<String, JsonElement> variant : variants.entrySet()) {
                    if (variant.getKey().contains("section=" + section)) {
                        Assertions.assertEquals("icbm:block/" + MODELS[sectionIndex],
                            variant.getValue().getAsJsonObject().get("model").getAsString(), block + " " + section);
                        facingCount++;
                    }
                }
                Assertions.assertEquals(4, facingCount, block + " should provide one model per horizontal facing for " + section);
            }
        }
    }

    @Test
    public void everyFramePieceDropsTheCraftableBaseItem() throws Exception {
        for (String block : FRAME_BLOCKS) {
            JsonObject loot = readJson("data/icbm/loot_tables/blocks/" + block + ".json");
            JsonArray pools = loot.getAsJsonArray("pools");
            Assertions.assertEquals(1, pools.size(), block);
            JsonArray entries = pools.get(0).getAsJsonObject().getAsJsonArray("entries");
            Assertions.assertEquals(1, entries.size(), block);
            Assertions.assertEquals("icbm:launcher_frame", entries.get(0).getAsJsonObject().get("name").getAsString(), block);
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