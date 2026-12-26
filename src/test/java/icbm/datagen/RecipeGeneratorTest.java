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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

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
            JsonObject recipe = getRecipe("missile_explosive_" + suffix);
            Assertions.assertEquals("icbm:missile_explosive_" + suffix, recipe.getAsJsonObject("result").get("item").getAsString());
            Assertions.assertEquals("minecraft:crafting_shapeless", recipe.get("type").getAsString());
            JsonArray ingredients = recipe.getAsJsonArray("ingredients");
            Assertions.assertEquals(2, ingredients.size());
            assertIngredient(ingredients, "icbm:missile_module");
            assertIngredient(ingredients, "icbm:explosive_" + suffix);
        }
    }

    @Test
    public void generatesLegacyAnvilExplosiveRecipe() throws Exception {
        JsonObject anvilExplosive = getRecipe("explosive_anvil");
        assertRecipeOutput(anvilExplosive, "icbm:explosive_anvil", 10);
        assertPattern(anvilExplosive, "aaa", "ara", "aaa");
        assertIngredientAlternative(anvilExplosive.getAsJsonObject("key"), "a", "item", "minecraft:anvil");
        assertIngredientAlternative(anvilExplosive.getAsJsonObject("key"), "r", "item", "icbm:explosive_repulsive");

        JsonObject criteria = getAdvancement("explosive_anvil").getAsJsonObject("criteria");
        Assertions.assertEquals("icbm:explosive_repulsive", criteria.getAsJsonObject("item")
            .getAsJsonObject("conditions").getAsJsonArray("items").get(0).getAsJsonObject().get("item").getAsString());
    }

    @Test
    public void generatesLegacyHandheldLauncherRecipes() throws Exception {
        JsonObject directLauncher = getRecipe("launcher_held_direct");
        Assertions.assertEquals("icbm:launcher_held_direct", directLauncher.getAsJsonObject("result").get("item").getAsString());
        Assertions.assertEquals("minecraft:crafting_shaped", directLauncher.get("type").getAsString());
        assertPattern(directLauncher, "sss", "rcg", "w w");
        JsonObject directKeys = directLauncher.getAsJsonObject("key");
        assertIngredientAlternative(directKeys, "s", "tag", "forge:ingots/steel");
        assertIngredientAlternative(directKeys, "s", "item", "icbm:ingot_steel");
        assertIngredientAlternative(directKeys, "r", "item", "icbm:tool_position_laser");
        assertIngredientAlternative(directKeys, "c", "tag", "forge:circuits/basic");
        assertIngredientAlternative(directKeys, "c", "item", "icbm:circuit_basic");
        assertIngredientAlternative(directKeys, "g", "tag", "forge:wires/copper");
        assertIngredientAlternative(directKeys, "g", "item", "icbm:wire_copper");
        assertIngredientAlternative(directKeys, "w", "tag", "minecraft:planks");

        JsonObject directCriteria = getAdvancement("launcher_held_direct").getAsJsonObject("criteria");
        Assertions.assertTrue(directCriteria.has("steel"));
        Assertions.assertTrue(directCriteria.has("icbm_steel"));

        JsonObject ballisticLauncher = getRecipe("launcher_held_ballistic");
        Assertions.assertEquals("icbm:launcher_held_ballistic", ballisticLauncher.getAsJsonObject("result").get("item").getAsString());
        Assertions.assertEquals("minecraft:crafting_shapeless", ballisticLauncher.get("type").getAsString());
        JsonArray ballisticIngredients = ballisticLauncher.getAsJsonArray("ingredients");
        Assertions.assertEquals(2, ballisticIngredients.size());
        assertIngredient(ballisticIngredients, "icbm:launcher_held_direct");
        assertIngredient(ballisticIngredients, "icbm:launcher_screen");
        Assertions.assertTrue(getAdvancement("launcher_held_ballistic").getAsJsonObject("criteria").has("launcher"));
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
        assertIngredientAlternative(advancedCircuitKeys, "b", "tag", "forge:circuits/basic");
        assertIngredientAlternative(advancedCircuitKeys, "b", "item", "icbm:circuit_basic");
        JsonObject eliteCircuitKeys = getRecipe("circuit_elite").getAsJsonObject("key");
        assertIngredientAlternative(eliteCircuitKeys, "b", "tag", "forge:circuits/basic");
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
    public void declaresTagsForLegacyOreDictionaryMaterials() throws Exception {
        assertTagContains("ingots/steel", "icbm:ingot_steel");
        assertTagContains("ingots/copper", "icbm:ingot_copper");
        assertTagContains("dusts/sulfur", "icbm:dust_sulfur");
        assertTagContains("dusts/saltpeter", "icbm:dust_saltpeter");
        assertTagContains("wires/copper", "icbm:wire_copper");
        assertTagContains("wires/gold", "icbm:wire_gold");
        assertTagContains("circuits/basic", "icbm:circuit_basic");
        assertTagContains("circuits/advanced", "icbm:circuit_advanced");
        Assertions.assertEquals(0, getGeneratedItemTag("forge", "ingots/uranium").getAsJsonArray("values").size());

        JsonObject basicCircuit = getRecipe("circuit_basic");
        assertIngredientAlternative(basicCircuit.getAsJsonObject("key"), "b", "tag", "minecraft:planks");

        JsonObject advancedCircuit = getRecipe("circuit_advanced");
        assertIngredientAlternative(advancedCircuit.getAsJsonObject("key"), "b", "tag", "forge:circuits/basic");

        JsonObject copperWire = getRecipe("wire_copper");
        assertIngredientAlternative(copperWire.getAsJsonObject("key"), "w", "tag", "minecraft:planks");
        JsonObject goldWire = getRecipe("wire_gold");
        assertIngredientAlternative(goldWire.getAsJsonObject("key"), "w", "tag", "minecraft:planks");
        JsonObject deactivationKit = getRecipe("tool_deactivation_kit");
        assertIngredientAlternative(deactivationKit.getAsJsonObject("key"), "w", "tag", "minecraft:planks");
        JsonObject positionLaser = getRecipe("tool_position_laser");
        assertIngredientAlternative(positionLaser.getAsJsonObject("key"), "w", "tag", "minecraft:planks");
    }

    @Test
    public void declaresEliteCircuitTagForLegacyRecipes() throws Exception {
        assertTagContains("circuits/elite", "icbm:circuit_elite");
    }

    @Test
    public void generatesCraftingMaterialTagsIntoGeneratedResources() throws Exception {
        String[] tags = {
            "circuits/basic", "circuits/advanced", "circuits/elite", "dusts/saltpeter", "dusts/sulfur",
            "ingots/copper", "ingots/steel", "ingots/uranium", "wires/copper", "wires/gold"
        };
        for (String tag : tags) {
            Path generatedTag = getGeneratedResourcesRoot().resolve("data/forge/tags/items/" + tag + ".json");
            Assertions.assertTrue(Files.isRegularFile(generatedTag), "Missing generated crafting item tag: " + generatedTag);

            Path staticTag = getMainResourcesRoot().resolve("data/forge/tags/items/" + tag + ".json");
            Assertions.assertFalse(Files.exists(staticTag), "Unexpected hand-maintained crafting item tag: " + staticTag);
        }
    }

    @Test
    public void declaresTagsForItemFamilies() throws Exception {
        for (String suffix : GRENADE_SUFFIXES) {
            assertTagContains("icbm", "projectiles/grenades", "icbm:grenade_" + suffix);
        }
        assertTagSize("icbm", "projectiles/grenades", GRENADE_SUFFIXES.length);

        for (String suffix : EXPLOSIVE_SUFFIXES) {
            assertTagContains("icbm", "explosives", "icbm:explosive_" + suffix);
            assertTagContains("icbm", "minecarts/explosives", "icbm:minecart_explosive_" + suffix);
            assertTagContains("icbm", "projectiles/missiles", "icbm:missile_explosive_" + suffix);
        }
        assertTagSize("icbm", "explosives", EXPLOSIVE_SUFFIXES.length);
        assertTagSize("icbm", "minecarts/explosives", EXPLOSIVE_SUFFIXES.length);

        assertTagContains("icbm", "projectiles/missiles", "icbm:missile_module");
        assertTagContains("icbm", "projectiles/missiles", "icbm:missile_surface_to_air");
        assertTagContains("icbm", "projectiles/missiles", "icbm:missile_cluster");
        assertTagContains("icbm", "projectiles/missiles", "icbm:missile_held_item");
        assertTagSize("icbm", "projectiles/missiles", EXPLOSIVE_SUFFIXES.length + 4);

        assertTagContains("icbm", "projectiles/bomblets", "icbm:bomblet_empty");
        assertTagContains("icbm", "projectiles/bomblets", "icbm:bomblet_explosive_condensed");
        assertTagSize("icbm", "projectiles/bomblets", 2);

        assertTagContains("icbm", "projectiles/containers", "icbm:parachute");
        assertTagContains("icbm", "projectiles/containers", "icbm:balloon");
        assertTagSize("icbm", "projectiles/containers", 2);
    }

    @Test
    public void generatesItemFamilyTagsIntoGeneratedResources() throws Exception {
        for (String tag : new String[] {"projectiles/grenades", "explosives", "minecarts/explosives", "projectiles/missiles", "projectiles/bomblets", "projectiles/containers"}) {
            Path tagFile = getGeneratedResourcesRoot().resolve("data/icbm/tags/items/" + tag + ".json");
            Assertions.assertTrue(Files.isRegularFile(tagFile), "Missing generated item tag: " + tagFile);
        }
        for (String tag : new String[] {"icbm_grenades", "icbm_explosives", "icbm_bomb_carts", "icbm_missiles", "icbm_bomblets", "icbm_cargo"}) {
            Path oldTagFile = getGeneratedResourcesRoot().resolve("data/icbm/tags/items/" + tag + ".json");
            Assertions.assertFalse(Files.exists(oldTagFile), "Unexpected stale generated item tag: " + oldTagFile);
        }
    }

    @Test
    public void generatesRestoredLegacyMissileAndBombletRecipes() throws Exception {
        JsonObject ironPlate = getRecipe("plate_iron");
        assertRecipeOutput(ironPlate, "icbm:plate_iron", 4);
        assertPattern(ironPlate, "ii", "ii");
        assertIngredientAlternative(ironPlate.getAsJsonObject("key"), "i", "tag", "forge:ingots/iron");
        assertIngredientAlternative(ironPlate.getAsJsonObject("key"), "i", "item", "minecraft:iron_ingot");

        JsonObject missileModule = getRecipe("missile_module");
        assertRecipeItem("missile_module", "icbm:missile_module");
        assertPattern(missileModule, " i ", "ici", "ifi");
        assertIngredientAlternative(missileModule.getAsJsonObject("key"), "i", "tag", "forge:ingots/steel");
        assertIngredientAlternative(missileModule.getAsJsonObject("key"), "i", "item", "icbm:ingot_steel");
        assertIngredientAlternative(missileModule.getAsJsonObject("key"), "c", "tag", "forge:circuits/basic");
        assertIngredientAlternative(missileModule.getAsJsonObject("key"), "c", "item", "icbm:circuit_basic");
        assertIngredientAlternative(missileModule.getAsJsonObject("key"), "f", "item", "minecraft:flint_and_steel");

        JsonObject clusterMissile = getRecipe("missile_cluster");
        assertRecipeItem("missile_cluster", "icbm:missile_cluster");
        assertPattern(clusterMissile, "c", "e", "m");
        assertIngredientAlternative(clusterMissile.getAsJsonObject("key"), "c", "tag", "forge:circuits/basic");
        assertIngredientAlternative(clusterMissile.getAsJsonObject("key"), "e", "item", "minecraft:dispenser");
        assertIngredientAlternative(clusterMissile.getAsJsonObject("key"), "m", "item", "icbm:missile_module");

        JsonObject samMissile = getRecipe("missile_surface_to_air");
        assertRecipeItem("missile_surface_to_air", "icbm:missile_surface_to_air");
        assertPattern(samMissile, "c", "e", "m");
        assertIngredientAlternative(samMissile.getAsJsonObject("key"), "c", "tag", "forge:circuits/basic");
        assertIngredientAlternative(samMissile.getAsJsonObject("key"), "c", "item", "icbm:circuit_basic");
        assertIngredientAlternative(samMissile.getAsJsonObject("key"), "e", "item", "icbm:explosive_condensed");
        assertIngredientAlternative(samMissile.getAsJsonObject("key"), "m", "item", "icbm:missile_module");

        JsonObject emptyBomblet = getRecipe("bomblet_empty");
        assertRecipeOutput(emptyBomblet, "icbm:bomblet_empty", 16);
        assertPattern(emptyBomblet, " i ", "ici", "ipi");
        assertIngredientAlternative(emptyBomblet.getAsJsonObject("key"), "i", "tag", "forge:ingots/steel");
        assertIngredientAlternative(emptyBomblet.getAsJsonObject("key"), "c", "tag", "forge:circuits/basic");
        assertIngredientAlternative(emptyBomblet.getAsJsonObject("key"), "p", "item", "minecraft:oak_button");
    }

    @Test
    public void generatesRecipesForAllLegacySpikeVariants() throws Exception {
        JsonObject normalSpike = getRecipe("spikes_normal");
        assertRecipeOutput(normalSpike, "icbm:spikes_normal", 6);
        assertPattern(normalSpike, "ccc", "iii");
        assertIngredientAlternative(normalSpike.getAsJsonObject("key"), "c", "item", "minecraft:cactus");
        assertIngredientAlternative(normalSpike.getAsJsonObject("key"), "i", "tag", "forge:ingots/iron");
        assertIngredientAlternative(normalSpike.getAsJsonObject("key"), "i", "item", "minecraft:iron_ingot");

        JsonObject poisonSpike = getRecipe("spikes_poison");
        assertRecipeItem("spikes_poison", "icbm:spikes_poison");
        assertPattern(poisonSpike, "c", "i");
        assertIngredientAlternative(poisonSpike.getAsJsonObject("key"), "c", "item", "icbm:dust_poison");
        assertIngredientAlternative(poisonSpike.getAsJsonObject("key"), "i", "item", "icbm:spikes_normal");

        JsonObject fireSpike = getRecipe("spikes_fire");
        assertRecipeItem("spikes_fire", "icbm:spikes_fire");
        assertPattern(fireSpike, "c", "i");
        assertIngredientAlternative(fireSpike.getAsJsonObject("key"), "c", "tag", "forge:dusts/sulfur");
        assertIngredientAlternative(fireSpike.getAsJsonObject("key"), "c", "item", "icbm:dust_sulfur");
        assertIngredientAlternative(fireSpike.getAsJsonObject("key"), "i", "item", "icbm:spikes_normal");
    }

    @Test
    public void generatesRecipesForLegacyMachinesAndLaserDetonator() throws Exception {
        JsonObject launcherFrame = getRecipe("launcher_frame");
        assertRecipeItem("launcher_frame", "icbm:launcher_frame");
        assertPattern(launcherFrame, "ibi", "ibi");
        assertIngredientAlternative(launcherFrame.getAsJsonObject("key"), "i", "tag", "forge:ingots/iron");
        assertIngredientAlternative(launcherFrame.getAsJsonObject("key"), "i", "item", "minecraft:iron_ingot");
        assertIngredientAlternative(launcherFrame.getAsJsonObject("key"), "b", "item", "minecraft:iron_bars");

        JsonObject launcherBase = getRecipe("launcher_base");
        assertRecipeItem("launcher_base", "icbm:launcher_base");
        assertPattern(launcherBase, "ici", "ppp");
        assertIngredientAlternative(launcherBase.getAsJsonObject("key"), "c", "tag", "forge:circuits/basic");
        assertIngredientAlternative(launcherBase.getAsJsonObject("key"), "i", "tag", "forge:ingots/steel");
        assertIngredientAlternative(launcherBase.getAsJsonObject("key"), "p", "item", "icbm:plate_steel");

        JsonObject launcherConnector = getRecipe("launcher_connector");
        assertRecipeOutput(launcherConnector, "icbm:launcher_connector", 4);
        assertPattern(launcherConnector, "iwi", "whw", "iwi");
        assertIngredientAlternative(launcherConnector.getAsJsonObject("key"), "i", "tag", "forge:ingots/steel");
        assertIngredientAlternative(launcherConnector.getAsJsonObject("key"), "w", "tag", "forge:wires/copper");
        assertIngredientAlternative(launcherConnector.getAsJsonObject("key"), "h", "item", "minecraft:hopper");

        JsonObject launcherScreen = getRecipe("launcher_screen");
        assertRecipeItem("launcher_screen", "icbm:launcher_screen");
        assertPattern(launcherScreen, "cg", "sw");
        assertIngredientAlternative(launcherScreen.getAsJsonObject("key"), "c", "tag", "forge:circuits/basic");
        assertIngredientAlternative(launcherScreen.getAsJsonObject("key"), "g", "item", "minecraft:glass");
        assertIngredientAlternative(launcherScreen.getAsJsonObject("key"), "s", "tag", "forge:ingots/steel");
        assertIngredientAlternative(launcherScreen.getAsJsonObject("key"), "w", "tag", "forge:wires/copper");

        JsonObject cruiseLauncher = getRecipe("launcher_cruise");
        assertRecipeItem("launcher_cruise", "icbm:launcher_cruise");
        assertPattern(cruiseLauncher, "CLP", "SBS");
        assertIngredientAlternative(cruiseLauncher.getAsJsonObject("key"), "L", "item", "icbm:launcher_base");
        assertIngredientAlternative(cruiseLauncher.getAsJsonObject("key"), "B", "item", "icbm:launcher_screen");
        assertIngredientAlternative(cruiseLauncher.getAsJsonObject("key"), "C", "tag", "forge:circuits/advanced");
        assertIngredientAlternative(cruiseLauncher.getAsJsonObject("key"), "P", "item", "icbm:plate_steel");
        assertIngredientAlternative(cruiseLauncher.getAsJsonObject("key"), "S", "tag", "forge:ingots/steel");

        JsonObject empTower = getRecipe("emp_tower_base");
        assertRecipeItem("emp_tower_base", "icbm:emp_tower_base");
        assertPattern(empTower, "pwp", "ece", "prp");
        assertIngredientAlternative(empTower.getAsJsonObject("key"), "p", "item", "icbm:plate_steel");
        assertIngredientAlternative(empTower.getAsJsonObject("key"), "w", "tag", "forge:wires/gold");
        assertIngredientAlternative(empTower.getAsJsonObject("key"), "c", "tag", "forge:circuits/elite");
        assertIngredientAlternative(empTower.getAsJsonObject("key"), "e", "item", "icbm:battery");
        assertIngredientAlternative(empTower.getAsJsonObject("key"), "r", "item", "minecraft:redstone");

        JsonObject empTowerCoil = getRecipe("emp_tower_coil");
        assertRecipeItem("emp_tower_coil", "icbm:emp_tower_coil");
        assertPattern(empTowerCoil, "prp", "ewe", "prp");
        assertIngredientAlternative(empTowerCoil.getAsJsonObject("key"), "p", "item", "icbm:plate_steel");
        assertIngredientAlternative(empTowerCoil.getAsJsonObject("key"), "w", "tag", "forge:wires/gold");
        assertIngredientAlternative(empTowerCoil.getAsJsonObject("key"), "e", "item", "icbm:battery");
        assertIngredientAlternative(empTowerCoil.getAsJsonObject("key"), "r", "item", "minecraft:redstone");

        JsonObject radar = getRecipe("radar_screen");
        assertRecipeItem("radar_screen", "icbm:radar_screen");
        assertPattern(radar, "gcs", "pcp");
        assertIngredientAlternative(radar.getAsJsonObject("key"), "g", "tag", "forge:ingots/gold");
        assertIngredientAlternative(radar.getAsJsonObject("key"), "c", "tag", "forge:circuits/advanced");
        assertIngredientAlternative(radar.getAsJsonObject("key"), "s", "item", "icbm:launcher_screen");
        assertIngredientAlternative(radar.getAsJsonObject("key"), "p", "item", "icbm:plate_steel");

        JsonObject laserDetonator = getRecipe("tool_detonator_laser");
        assertRecipeItem("tool_detonator_laser", "icbm:tool_detonator_laser");
        assertPattern(laserDetonator, "r  ", " c ", "  h");
        assertIngredientAlternative(laserDetonator.getAsJsonObject("key"), "r", "item", "icbm:tool_position_laser");
        assertIngredientAlternative(laserDetonator.getAsJsonObject("key"), "c", "tag", "forge:circuits/elite");
        assertIngredientAlternative(laserDetonator.getAsJsonObject("key"), "c", "item", "icbm:circuit_elite");
        assertIngredientAlternative(laserDetonator.getAsJsonObject("key"), "h", "item", "icbm:tool_detonator_remote");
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
    public void generatesDynamicBombletRecipe() throws Exception {
        JsonObject bomblet = getRecipe("bomblet_condensed");
        Assertions.assertEquals("icbm:bomblet", bomblet.get("type").getAsString());
    }

    @Test
    public void remoteDetonatorUsesLegacyButtonAndSteelUnlockCriteria() throws Exception {
        JsonObject remoteDetonator = getRecipe("tool_detonator_remote");
        assertIngredientAlternative(remoteDetonator.getAsJsonObject("key"), "b", "item", "minecraft:oak_button");
        assertIngredientAlternative(remoteDetonator.getAsJsonObject("key"), "c", "tag", "forge:circuits/advanced");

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

    private void assertIngredient(JsonArray ingredients, String expectedItem) {
        boolean found = false;
        for (JsonElement entry : ingredients) {
            JsonObject ingredient = entry.getAsJsonObject();
            if (ingredient.has("item") && expectedItem.equals(ingredient.get("item").getAsString())) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found, "Missing item ingredient " + expectedItem);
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

    private JsonObject getItemTag(String tagPath) throws Exception {
        return getItemTag("forge", tagPath);
    }

    private JsonObject getItemTag(String namespace, String tagPath) throws Exception {
        String resourcePath = "data/" + namespace + "/tags/items/" + tagPath + ".json";
        URL resource = getClass().getClassLoader().getResource(resourcePath);
        Assertions.assertNotNull(resource, "Missing item tag: " + resourcePath);

        try (InputStreamReader reader = new InputStreamReader(resource.openStream(), StandardCharsets.UTF_8)) {
            return new JsonParser().parse(reader).getAsJsonObject();
        }
    }

    private JsonObject getGeneratedItemTag(String namespace, String tagPath) throws Exception {
        Path generatedTag = getGeneratedResourcesRoot().resolve("data/" + namespace + "/tags/items/" + tagPath + ".json");
        Assertions.assertTrue(Files.isRegularFile(generatedTag), "Missing generated item tag: " + generatedTag);
        try (InputStreamReader reader = new InputStreamReader(Files.newInputStream(generatedTag), StandardCharsets.UTF_8)) {
            return new JsonParser().parse(reader).getAsJsonObject();
        }
    }

    private void assertTagContains(String tagPath, String itemId) throws Exception {
        assertTagContains("forge", tagPath, itemId);
    }

    private void assertTagContains(String namespace, String tagPath, String itemId) throws Exception {
        JsonArray values = getItemTag(namespace, tagPath).getAsJsonArray("values");
        boolean found = false;
        for (JsonElement value : values) {
            if (itemId.equals(value.getAsString())) {
                found = true;
                break;
            }
        }
        Assertions.assertTrue(found, "Missing " + itemId + " from " + namespace + ":" + tagPath);
    }

    private void assertTagSize(String namespace, String tagPath, int expectedSize) throws Exception {
        Assertions.assertEquals(expectedSize, getItemTag(namespace, tagPath).getAsJsonArray("values").size(),
            "Unexpected number of items in " + namespace + ":" + tagPath);
    }

    private Path getGeneratedResourcesRoot() {
        return getProjectRoot().resolve("src/generated/resources");
    }

    private Path getMainResourcesRoot() {
        return getProjectRoot().resolve("src/main/resources");
    }

    private Path getProjectRoot() {
        Path projectRoot = Paths.get("").toAbsolutePath();
        while (projectRoot != null && !Files.isRegularFile(projectRoot.resolve("settings.gradle"))) {
            projectRoot = projectRoot.getParent();
        }
        Assertions.assertNotNull(projectRoot, "Could not locate project root from test working directory");
        return projectRoot;
    }
}