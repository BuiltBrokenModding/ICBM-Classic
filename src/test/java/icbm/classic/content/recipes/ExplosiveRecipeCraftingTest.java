package icbm.classic.content.recipes;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static icbm.classic.content.recipes.RecipeCraftingTestHelper.RecipeCase;
import static icbm.classic.content.recipes.RecipeCraftingTestHelper.shaped;

public class ExplosiveRecipeCraftingTest {
    private static final List<RecipeCase> RECIPES = Arrays.asList(
        shaped("explosive_gravity", "explosive_gravity", 1, new String[] {"eee", "ere", "eee"},
            'e', "minecraft:ender_eye", 'r', "icbm:explosive_shrapnel"),
        shaped("explosive_attractive", "explosive_attractive", 1, new String[] {"cc"},
            'c', "icbm:explosive_condensed"),
        shaped("explosive_breaching", "explosive_breaching", 2, new String[] {"grg", "grg", "grg"},
            'g', "minecraft:gunpowder", 'r', "icbm:explosive_condensed"),
        shaped("explosive_chemical", "explosive_chemical", 1, new String[] {"ppp", "prp", "ppp"},
            'p', "icbm:dust_poison", 'r', "icbm:explosive_debilitation"),
        shaped("explosive_color", "explosive_color", 1, new String[] {"CCC", "CrC", "CCC"},
            'C', "minecraft:red_dye", 'r', "icbm:explosive_repulsive"),
        shaped("explosive_color", "explosive_color", 1, new String[] {"CCC", "CrC", "CCC"},
            'C', "minecraft:blue_dye", 'r', "icbm:explosive_repulsive"),
        shaped("explosive_condensed", "explosive_condensed", 3, new String[] {"trt", "rtr", "trt"},
            't', "minecraft:tnt", 'r', "minecraft:redstone"),
        shaped("explosive_contagious", "explosive_contagious", 2, new String[] {" c ", "crc", " c "},
            'c', "icbm:explosive_chemical", 'r', "minecraft:rotten_flesh"),
        shaped("explosive_debilitation", "explosive_debilitation", 3, new String[] {"sss", "wrw", "sss"},
            's', "icbm:dust_sulfur", 'w', "minecraft:water_bucket", 'r', "icbm:explosive_shrapnel"),
        shaped("explosive_ender", "explosive_ender", 1, new String[] {"ses", "eae", "ses"},
            's', "minecraft:end_stone", 'e', "minecraft:ender_eye", 'a', "icbm:explosive_attractive"),
        shaped("explosive_endothermic", "explosive_endothermic", 1, new String[] {"isi", "sas", "isi"},
            'i', "minecraft:ice", 's', "minecraft:snow", 'a', "icbm:explosive_attractive"),
        shaped("explosive_exothermic", "explosive_exothermic", 1, new String[] {"iii", "igi", "iii"},
            'i', "icbm:explosive_incendiary", 'g', "minecraft:glass"),
        shaped("explosive_fragmentation", "explosive_fragmentation", 1, new String[] {" a ", "ara", " a "},
            'a', "icbm:explosive_shrapnel", 'r', "icbm:explosive_incendiary"),
        shaped("explosive_incendiary", "explosive_incendiary", 1, new String[] {"aaa", "ara", "ala"},
            'a', "icbm:dust_sulfur", 'r', "icbm:explosive_shrapnel", 'l', "minecraft:lava_bucket"),
        shaped("explosive_nuclear", "explosive_nuclear", 1, new String[] {"tit", "iii", "tit"},
            't', "icbm:explosive_thermobaric", 'i', "icbm:test_uranium_ingot_a"),
        shaped("explosive_nuclear", "explosive_nuclear", 1, new String[] {"tit", "iii", "tit"},
            't', "icbm:explosive_thermobaric", 'i', "icbm:test_uranium_ingot_b"),
        shaped("explosive_repulsive", "explosive_repulsive", 1, new String[] {"c", "c"},
            'c', "icbm:explosive_condensed"),
        shaped("explosive_anvil", "explosive_anvil", 10, new String[] {"aaa", "ara", "aaa"},
            'a', "minecraft:anvil", 'r', "icbm:explosive_repulsive"),
        shaped("explosive_shrapnel", "explosive_shrapnel", 1, new String[] {"aaa", "aca", "aaa"},
            'a', "minecraft:arrow", 'c', "icbm:explosive_condensed"),
        shaped("explosive_smoke", "explosive_smoke", 1, new String[] {"ccc", "crc", "ccc"},
            'c', "minecraft:coal", 'r', "icbm:explosive_repulsive"),
        shaped("explosive_sonic", "explosive_sonic", 1, new String[] {"ini", "nrn", "ini"},
            'i', "minecraft:iron_ingot", 'n', "minecraft:note_block", 'r', "icbm:explosive_repulsive"),
        shaped("explosive_thermobaric", "explosive_thermobaric", 1, new String[] {"cic", "iri", "cic"},
            'c', "icbm:explosive_chemical", 'i', "icbm:explosive_incendiary", 'r', "icbm:explosive_repulsive"),
        shaped("explosive_antimatter", "explosive_antimatter", 1, new String[] {"nnn", "nrn", "nnn"},
            'n', "minecraft:nether_star", 'r', "icbm:explosive_nuclear"),
        shaped("explosive_redmatter", "explosive_redmatter", 1, new String[] {"nnn", "nrn", "nnn"},
            'n', "minecraft:nether_star", 'r', "icbm:explosive_antimatter")
    );

    @BeforeAll
    public static void setUp() throws Exception {
        RecipeCraftingTestHelper.setUp("explosive-recipes");
    }

    @AfterAll
    public static void tearDown() {
        RecipeCraftingTestHelper.tearDown();
    }

    @TestFactory
    public Stream<DynamicTest> craftsExplosivesFromExpectedInputs() {
        Assertions.assertEquals(24, RECIPES.size());
        return RecipeCraftingTestHelper.tests(RECIPES);
    }

    static List<RecipeCase> cases() {
        return RECIPES;
    }
}