package icbm.datagen;

import com.google.gson.JsonObject;
import icbm.classic.ICBMConstants;
import icbm.classic.content.blocks.explosive.BlockExplosive;
import icbm.classic.content.cargo.RecipeCargoData;
import icbm.classic.content.cluster.bomblet.RecipeBomblet;
import icbm.classic.content.cluster.missile.RecipeCluster;
import icbm.classic.content.reg.BlockReg;
import icbm.classic.content.reg.ItemReg;
import icbm.classic.content.reg.RecipeReg;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.data.CookingRecipeBuilder;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.IFinishedRecipe;
import net.minecraft.data.RecipeProvider;
import net.minecraft.data.ShapedRecipeBuilder;
import net.minecraft.data.ShapelessRecipeBuilder;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.Tags;

import java.util.Arrays;
import java.util.function.Consumer;

public class RecipeGenerator extends RecipeProvider {
    private static final Tag<Item> INGOT_STEEL = new ItemTags.Wrapper(new ResourceLocation("forge", "ingots/steel"));
    private static final Tag<Item> CIRCUIT_BASIC = new ItemTags.Wrapper(new ResourceLocation("forge", "circuits/basic"));
    private static final Tag<Item> CIRCUIT_ADVANCED = new ItemTags.Wrapper(new ResourceLocation("forge", "circuits/advanced"));
    private static final Tag<Item> CIRCUIT_ELITE = new ItemTags.Wrapper(new ResourceLocation("forge", "circuits/elite"));
    private static final Tag<Item> WIRE_COPPER = new ItemTags.Wrapper(new ResourceLocation("forge", "wires/copper"));
    private static final Tag<Item> WIRE_GOLD = new ItemTags.Wrapper(new ResourceLocation("forge", "wires/gold"));
    private static final Tag<Item> PLANKS = new ItemTags.Wrapper(new ResourceLocation("minecraft", "planks"));
    private static final Tag<Item> LEAVES = new ItemTags.Wrapper(new ResourceLocation("minecraft", "leaves"));
    private static final Tag<Item> SAPLINGS = new ItemTags.Wrapper(new ResourceLocation("minecraft", "saplings"));

    public RecipeGenerator(DataGenerator generatorIn) {
        super(generatorIn);
    }

    @Override
    @SuppressWarnings("ConstantConditions")
    protected void registerRecipes(Consumer<IFinishedRecipe> pWriter) {
        BlockExplosive explosiveCondensed = BlockReg.EXPLOSIVE_CONDENSED.get();

        // TODO add the ingredients to JEI so these recipes are discoverable there
        Tag<Item> DUSTS_SULFUR = new ItemTags.Wrapper(new ResourceLocation("forge", "dusts/sulfur")); // needed for Debilitation and Incendiary
        Tag<Item> INGOT_URANIUM = new ItemTags.Wrapper(new ResourceLocation("forge", "ingots/uranium")); // needed for Nuclear
        Tag<Item> INGOT_COPPER = new ItemTags.Wrapper(new ResourceLocation("forge", "ingots/copper")); // needed for defuser
        Tag<Item> INGOT_IRON = new ItemTags.Wrapper(new ResourceLocation("forge", "ingots/iron"));
        Tag<Item> INGOT_GOLD = new ItemTags.Wrapper(new ResourceLocation("forge", "ingots/gold"));

        // reference for porting recipes: https://github.com/BuiltBrokenModding/ICBM-Classic/tree/prod/1.12/src/main/resources/assets/icbmclassic/recipes
        // ================== EXPLOSIVES ==================
        shaped(BlockReg.EXPLOSIVE_GRAVITY.get())
            .patternLine("eee")
            .patternLine("ere")
            .patternLine("eee")
            .key('e', Items.ENDER_EYE)
            .key('r', BlockReg.EXPLOSIVE_SHRAPNEL.get())
            .addCriterion("item", hasItem(Items.ENDER_EYE))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_ATTRACTIVE.get())
            .patternLine("cc")
            .key('c', explosiveCondensed)
            .addCriterion("item", hasItem(explosiveCondensed))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_BREACHING.get(), 2)
            .patternLine("grg")
            .patternLine("grg")
            .patternLine("grg")
            .key('g', Items.GUNPOWDER)
            .key('r', explosiveCondensed)
            .addCriterion("item", hasItem(explosiveCondensed))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_CHEMICAL.get())
            .patternLine("ppp")
            .patternLine("prp")
            .patternLine("ppp")
            .key('p', ItemReg.DUST_POISON.get())
            .key('r', BlockReg.EXPLOSIVE_DEBILITATION.get())
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_DEBILITATION.get()))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_COLOR.get())
            .patternLine("CCC")
            .patternLine("CrC")
            .patternLine("CCC")
            .key('C', Tags.Items.DYES)
            .key('r', BlockReg.EXPLOSIVE_REPULSIVE.get())
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_REPULSIVE.get()))
            .build(pWriter);

        shaped(explosiveCondensed, 3)
            .patternLine("trt")
            .patternLine("rtr")
            .patternLine("trt")
            .key('t', Items.TNT)
            .key('r', Items.REDSTONE)
            .addCriterion("item", hasItem(Items.TNT))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_CONTAGIOUS.get(), 2)
            .patternLine(" c ")
            .patternLine("crc")
            .patternLine(" c ")
            .key('r', Items.ROTTEN_FLESH)
            .key('c', BlockReg.EXPLOSIVE_CHEMICAL.get())
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_CHEMICAL.get()))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_DEBILITATION.get(), 3)
            .patternLine("sss")
            .patternLine("wrw")
            .patternLine("sss")
            .key('r', BlockReg.EXPLOSIVE_SHRAPNEL.get())
            .key('w', Items.WATER_BUCKET)
            .key('s', DUSTS_SULFUR)
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_SHRAPNEL.get()))
            .build(pWriter);

        // TODO need Battery and Wire items
//        shaped(BlockReg.EXPLOSIVE_EMP.get(), 1)
//            .patternLine("rer")
//            .patternLine("sas")
//            .patternLine("sss")
//            .key('a', BlockReg.EXPLOSIVE_REPULSIVE.get())
//            .key('e', ItemReg.Battery.get())
//            .key('r', Items.REDSTONE)
//            .key('s', ItemReg.Wire.get())
//            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_REPULSIVE.get()))
//            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_ENDER.get())
            .patternLine("ses")
            .patternLine("eae")
            .patternLine("ses")
            .key('a', BlockReg.EXPLOSIVE_ATTRACTIVE.get())
            .key('e', Items.ENDER_EYE)
            .key('s', Blocks.END_STONE)
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_ATTRACTIVE.get()))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_ENDOTHERMIC.get())
            .patternLine("isi")
            .patternLine("sas")
            .patternLine("isi")
            .key('a', BlockReg.EXPLOSIVE_ATTRACTIVE.get())
            .key('i', Blocks.ICE)
            .key('s', Blocks.SNOW)
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_ATTRACTIVE.get()))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_EXOTHERMIC.get())
            .patternLine("iii")
            .patternLine("igi")
            .patternLine("iii")
            .key('i', BlockReg.EXPLOSIVE_INCENDIARY.get())
            .key('g', Blocks.GLASS)
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_INCENDIARY.get()))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_FRAGMENTATION.get())
            .patternLine(" a ")
            .patternLine("ara")
            .patternLine(" a ")
            .key('a', BlockReg.EXPLOSIVE_SHRAPNEL.get())
            .key('r', BlockReg.EXPLOSIVE_INCENDIARY.get())
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_INCENDIARY.get()))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_INCENDIARY.get())
            .patternLine("aaa")
            .patternLine("ara")
            .patternLine("ala")
            .key('a', DUSTS_SULFUR)
            .key('l', Items.LAVA_BUCKET)
            .key('r', BlockReg.EXPLOSIVE_SHRAPNEL.get())
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_SHRAPNEL.get()))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_NUCLEAR.get())
            .patternLine("tit")
            .patternLine("iii")
            .patternLine("tit")
            .key('i', INGOT_URANIUM)
            .key('t', BlockReg.EXPLOSIVE_THERMOBARIC.get())
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_THERMOBARIC.get()))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_REPULSIVE.get())
            .patternLine("c")
            .patternLine("c")
            .key('c', explosiveCondensed)
            .addCriterion("item", hasItem(explosiveCondensed))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_ANVIL.get(), 10)
            .patternLine("aaa")
            .patternLine("ara")
            .patternLine("aaa")
            .key('a', Items.ANVIL)
            .key('r', BlockReg.EXPLOSIVE_REPULSIVE.get())
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_REPULSIVE.get()))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_SHRAPNEL.get())
            .patternLine("aaa")
            .patternLine("aca")
            .patternLine("aaa")
            .key('a', Items.ARROW)
            .key('c', explosiveCondensed)
            .addCriterion("item", hasItem(explosiveCondensed))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_SMOKE.get())
            .patternLine("ccc")
            .patternLine("crc")
            .patternLine("ccc")
            .key('c', Items.COAL)
            .key('r', BlockReg.EXPLOSIVE_REPULSIVE.get())
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_REPULSIVE.get()))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_SONIC.get())
            .patternLine("ini")
            .patternLine("nrn")
            .patternLine("ini")
            .key('i', Items.IRON_INGOT)
            .key('n', Blocks.NOTE_BLOCK)
            .key('r', BlockReg.EXPLOSIVE_REPULSIVE.get())
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_REPULSIVE.get()))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_THERMOBARIC.get())
            .patternLine("cic")
            .patternLine("iri")
            .patternLine("cic")
            .key('i', BlockReg.EXPLOSIVE_INCENDIARY.get())
            .key('c', BlockReg.EXPLOSIVE_CHEMICAL.get())
            .key('r', BlockReg.EXPLOSIVE_REPULSIVE.get())
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_REPULSIVE.get()))
            .build(pWriter);

        // ------ VANILLA implementations ------ // TODO check if we can easily use the mekanism editions instead

        shaped(BlockReg.EXPLOSIVE_ANTIMATTER.get())
            .patternLine("nnn")
            .patternLine("nrn")
            .patternLine("nnn")
            .key('n', Items.NETHER_STAR)
            .key('r', BlockReg.EXPLOSIVE_NUCLEAR.get())
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_NUCLEAR.get()))
            .build(pWriter);

        shaped(BlockReg.EXPLOSIVE_REDMATTER.get())
            .patternLine("nnn")
            .patternLine("nrn")
            .patternLine("nnn")
            .key('n', Items.NETHER_STAR)
            .key('r', BlockReg.EXPLOSIVE_ANTIMATTER.get())
            .addCriterion("item", hasItem(BlockReg.EXPLOSIVE_ANTIMATTER.get()))
            .build(pWriter);

        // -------------------------------------
        // ================================================

        // ======== Grandes ========
        addGrenadeRecipe(pWriter, ItemReg.GRENADE_CONDENSED.get(), BlockReg.EXPLOSIVE_CONDENSED.get());
        addGrenadeRecipe(pWriter, ItemReg.GRENADE_SHRAPNEL.get(), BlockReg.EXPLOSIVE_SHRAPNEL.get());
        addGrenadeRecipe(pWriter, ItemReg.GRENADE_INCENDIARY.get(), BlockReg.EXPLOSIVE_INCENDIARY.get());
        addGrenadeRecipe(pWriter, ItemReg.GRENADE_DEBILITATION.get(), BlockReg.EXPLOSIVE_DEBILITATION.get());
        addGrenadeRecipe(pWriter, ItemReg.GRENADE_CHEMICAL.get(), BlockReg.EXPLOSIVE_CHEMICAL.get());
        addGrenadeRecipe(pWriter, ItemReg.GRENADE_ANVIL.get(), BlockReg.EXPLOSIVE_ANVIL.get());
        addGrenadeRecipe(pWriter, ItemReg.GRENADE_REPULSIVE.get(), BlockReg.EXPLOSIVE_REPULSIVE.get());
        addGrenadeRecipe(pWriter, ItemReg.GRENADE_ATTRACTIVE.get(), BlockReg.EXPLOSIVE_ATTRACTIVE.get());
        addGrenadeRecipe(pWriter, ItemReg.GRENADE_COLOR.get(), BlockReg.EXPLOSIVE_COLOR.get());
        addGrenadeRecipe(pWriter, ItemReg.GRENADE_SMOKE.get(), BlockReg.EXPLOSIVE_SMOKE.get());

		// ======== Carts ==========
        addMinecartRecipe(pWriter, ItemReg.MINECART_CONDENSED.get(), BlockReg.EXPLOSIVE_CONDENSED.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_SHRAPNEL.get(), BlockReg.EXPLOSIVE_SHRAPNEL.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_INCENDIARY.get(), BlockReg.EXPLOSIVE_INCENDIARY.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_DEBILITATION.get(), BlockReg.EXPLOSIVE_DEBILITATION.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_CHEMICAL.get(), BlockReg.EXPLOSIVE_CHEMICAL.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_ANVIL.get(), BlockReg.EXPLOSIVE_ANVIL.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_REPULSIVE.get(), BlockReg.EXPLOSIVE_REPULSIVE.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_ATTRACTIVE.get(), BlockReg.EXPLOSIVE_ATTRACTIVE.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_COLOR.get(), BlockReg.EXPLOSIVE_COLOR.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_SMOKE.get(), BlockReg.EXPLOSIVE_SMOKE.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_FRAGMENTATION.get(), BlockReg.EXPLOSIVE_FRAGMENTATION.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_CONTAGIOUS.get(), BlockReg.EXPLOSIVE_CONTAGIOUS.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_SONIC.get(), BlockReg.EXPLOSIVE_SONIC.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_BREACHING.get(), BlockReg.EXPLOSIVE_BREACHING.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_THERMOBARIC.get(), BlockReg.EXPLOSIVE_THERMOBARIC.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_NUCLEAR.get(), BlockReg.EXPLOSIVE_NUCLEAR.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_EMP.get(), BlockReg.EXPLOSIVE_EMP.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_EXOTHERMIC.get(), BlockReg.EXPLOSIVE_EXOTHERMIC.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_ENDOTHERMIC.get(), BlockReg.EXPLOSIVE_ENDOTHERMIC.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_GRAVITY.get(), BlockReg.EXPLOSIVE_GRAVITY.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_ENDER.get(), BlockReg.EXPLOSIVE_ENDER.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_ANTIMATTER.get(), BlockReg.EXPLOSIVE_ANTIMATTER.get());
        addMinecartRecipe(pWriter, ItemReg.MINECART_REDMATTER.get(), BlockReg.EXPLOSIVE_REDMATTER.get());

        // ========== Missiles ==========
        addMissileRecipe(pWriter, ItemReg.MISSILE_CONDENSED.get(), BlockReg.EXPLOSIVE_CONDENSED.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_SHRAPNEL.get(), BlockReg.EXPLOSIVE_SHRAPNEL.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_INCENDIARY.get(), BlockReg.EXPLOSIVE_INCENDIARY.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_DEBILITATION.get(), BlockReg.EXPLOSIVE_DEBILITATION.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_CHEMICAL.get(), BlockReg.EXPLOSIVE_CHEMICAL.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_ANVIL.get(), BlockReg.EXPLOSIVE_ANVIL.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_REPULSIVE.get(), BlockReg.EXPLOSIVE_REPULSIVE.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_ATTRACTIVE.get(), BlockReg.EXPLOSIVE_ATTRACTIVE.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_COLOR.get(), BlockReg.EXPLOSIVE_COLOR.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_SMOKE.get(), BlockReg.EXPLOSIVE_SMOKE.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_FRAGMENTATION.get(), BlockReg.EXPLOSIVE_FRAGMENTATION.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_CONTAGIOUS.get(), BlockReg.EXPLOSIVE_CONTAGIOUS.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_SONIC.get(), BlockReg.EXPLOSIVE_SONIC.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_BREACHING.get(), BlockReg.EXPLOSIVE_BREACHING.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_THERMOBARIC.get(), BlockReg.EXPLOSIVE_THERMOBARIC.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_NUCLEAR.get(), BlockReg.EXPLOSIVE_NUCLEAR.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_EMP.get(), BlockReg.EXPLOSIVE_EMP.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_EXOTHERMIC.get(), BlockReg.EXPLOSIVE_EXOTHERMIC.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_ENDOTHERMIC.get(), BlockReg.EXPLOSIVE_ENDOTHERMIC.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_GRAVITY.get(), BlockReg.EXPLOSIVE_GRAVITY.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_ENDER.get(), BlockReg.EXPLOSIVE_ENDER.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_ANTIMATTER.get(), BlockReg.EXPLOSIVE_ANTIMATTER.get());
        addMissileRecipe(pWriter, ItemReg.MISSILE_REDMATTER.get(), BlockReg.EXPLOSIVE_REDMATTER.get());
        // =================================

        // ======== CRAFTING ITEMS ========
        shaped(ItemReg.DUST_POISON.get(), 3)
            .patternLine("er")
            .key('e', Items.SPIDER_EYE)
            .key('r', Items.ROTTEN_FLESH)
            .addCriterion("item", hasItem(Items.SPIDER_EYE))
            .build(pWriter);

        shaped(ItemReg.CLUMP_SALTPETER.get(), 4)
            .patternLine("DPD")
            .patternLine("PWP")
            .patternLine("DPD")
            .key('D', Items.DIRT)
            .key('P', Ingredient.merge(Arrays.asList(Ingredient.fromTag(LEAVES), Ingredient.fromTag(SAPLINGS))))
            .key('W', Items.WATER_BUCKET)
            .addCriterion("item", hasItem(Items.WATER_BUCKET))
            .build(pWriter);

        shaped(ItemReg.ANTIDOTE_PILL.get(), 6)
            .patternLine("sss")
            .patternLine("sss")
            .patternLine("sss")
            .key('s', Tags.Items.SEEDS)
            .addCriterion("item", hasItem(Tags.Items.SEEDS))
            .build(pWriter);

        shaped(ItemReg.BATTERY.get())
            .patternLine("RCR")
            .patternLine("PPP")
            .patternLine("SIS")
            .key('R', Items.REDSTONE)
            .key('C', itemOrTag(INGOT_COPPER, ItemReg.INGOT_COPPER.get()))
            .key('P', Items.PAPER)
            .key('S', itemOrTag(DUSTS_SULFUR, ItemReg.DUST_SULFUR.get()))
            .key('I', itemOrTag(INGOT_IRON, Items.IRON_INGOT))
            .addCriterion("item", hasItem(Items.REDSTONE))
            .build(pWriter);

        shaped(ItemReg.CIRCUIT_BASIC.get(), 4)
            .patternLine("rcr")
            .patternLine("iii")
            .patternLine("bbb")
            .key('r', Items.REDSTONE)
            .key('c', Items.CLAY_BALL)
            .key('i', itemOrTag(INGOT_COPPER, ItemReg.INGOT_COPPER.get()))
            .key('b', PLANKS)
            .addCriterion("copper", hasItem(INGOT_COPPER))
            .addCriterion("icbm_copper", hasItem(ItemReg.INGOT_COPPER.get()))
            .build(pWriter);

        shaped(ItemReg.CIRCUIT_ADVANCED.get())
            .patternLine("wcw")
            .patternLine("ibi")
            .patternLine("wcw")
            .key('w', itemOrTag(WIRE_COPPER, ItemReg.WIRE_COPPER.get()))
            .key('c', itemOrTag(INGOT_COPPER, ItemReg.INGOT_COPPER.get()))
            .key('i', Items.REDSTONE_TORCH)
            .key('b', itemOrTag(CIRCUIT_BASIC, ItemReg.CIRCUIT_BASIC.get()))
            .addCriterion("forge_circuit", hasItem(CIRCUIT_BASIC))
            .addCriterion("icbm_circuit", hasItem(ItemReg.CIRCUIT_BASIC.get()))
            .build(pWriter);

        shaped(ItemReg.CIRCUIT_ELITE.get())
            .patternLine("wcw")
            .patternLine("ibi")
            .patternLine("wcw")
            .key('w', itemOrTag(WIRE_GOLD, ItemReg.WIRE_GOLD.get()))
            .key('c', Items.QUARTZ)
            .key('i', itemOrTag(INGOT_GOLD, Items.GOLD_INGOT))
            .key('b', itemOrTag(CIRCUIT_BASIC, ItemReg.CIRCUIT_BASIC.get()))
            .addCriterion("forge_circuit", hasItem(CIRCUIT_BASIC))
            .addCriterion("icbm_circuit", hasItem(ItemReg.CIRCUIT_BASIC.get()))
            .build(pWriter);

        shaped(ItemReg.WIRE_COPPER.get(), 18)
            .patternLine("cwc")
            .patternLine("csc")
            .patternLine("cwc")
            .key('c', itemOrTag(INGOT_COPPER, ItemReg.INGOT_COPPER.get()))
            .key('w', PLANKS)
            .key('s', Items.STICK)
            .addCriterion("item", hasItem(ItemReg.INGOT_COPPER.get()))
            .build(pWriter);

        shaped(ItemReg.WIRE_GOLD.get(), 18)
            .patternLine("gwg")
            .patternLine("gsg")
            .patternLine("gwg")
            .key('g', itemOrTag(INGOT_GOLD, Items.GOLD_INGOT))
            .key('w', PLANKS)
            .key('s', Items.STICK)
            .addCriterion("item", hasItem(Items.GOLD_INGOT))
            .build(pWriter);

        shaped(ItemReg.CLUMP_STEEL.get())
            .patternLine("ic")
            .patternLine("cc")
            .key('i', Items.IRON_INGOT)
            .key('c', Ingredient.fromItems(Items.COAL, Items.CHARCOAL))
            .addCriterion("item", hasItem(Items.IRON_INGOT))
            .build(pWriter);

        shaped(ItemReg.PLATE_STEEL.get(), 4)
            .patternLine("ii")
            .patternLine("ii")
            .key('i', itemOrTag(INGOT_STEEL, ItemReg.INGOT_STEEL.get()))
            .addCriterion("steel", hasItem(INGOT_STEEL))
            .addCriterion("icbm_steel", hasItem(ItemReg.INGOT_STEEL.get()))
            .build(pWriter);

        shaped(ItemReg.PLATE_IRON.get(), 4)
            .patternLine("ii")
            .patternLine("ii")
            .key('i', itemOrTag(INGOT_IRON, Items.IRON_INGOT))
            .addCriterion("iron", hasItem(INGOT_IRON))
            .addCriterion("vanilla_iron", hasItem(Items.IRON_INGOT))
            .build(pWriter);

        shaped(ItemReg.MISSILE_MODULE.get())
            .patternLine(" i ")
            .patternLine("ici")
            .patternLine("ifi")
            .key('i', itemOrTag(INGOT_STEEL, ItemReg.INGOT_STEEL.get()))
            .key('c', itemOrTag(CIRCUIT_BASIC, ItemReg.CIRCUIT_BASIC.get()))
            .key('f', Items.FLINT_AND_STEEL)
            .addCriterion("steel", hasItem(INGOT_STEEL))
            .addCriterion("icbm_steel", hasItem(ItemReg.INGOT_STEEL.get()))
            .addCriterion("circuit", hasItem(CIRCUIT_BASIC))
            .addCriterion("icbm_circuit", hasItem(ItemReg.CIRCUIT_BASIC.get()))
            .build(pWriter);

        shaped(ItemReg.BOMBLET_EMPTY.get(), 16)
            .patternLine(" i ")
            .patternLine("ici")
            .patternLine("ipi")
            .key('i', itemOrTag(INGOT_STEEL, ItemReg.INGOT_STEEL.get()))
            .key('c', itemOrTag(CIRCUIT_BASIC, ItemReg.CIRCUIT_BASIC.get()))
            .key('p', Items.OAK_BUTTON)
            .addCriterion("steel", hasItem(INGOT_STEEL))
            .addCriterion("icbm_steel", hasItem(ItemReg.INGOT_STEEL.get()))
            .build(pWriter);

        shaped(ItemReg.MISSILE_CLUSTER.get())
            .patternLine("c")
            .patternLine("e")
            .patternLine("m")
            .key('c', itemOrTag(CIRCUIT_BASIC, ItemReg.CIRCUIT_BASIC.get()))
            .key('e', Items.DISPENSER)
            .key('m', ItemReg.MISSILE_MODULE.get())
            .addCriterion("circuit", hasItem(CIRCUIT_BASIC))
            .addCriterion("icbm_circuit", hasItem(ItemReg.CIRCUIT_BASIC.get()))
            .build(pWriter);

        shaped(ItemReg.MISSILE_SURFACE_TO_AIR.get())
            .patternLine("c")
            .patternLine("e")
            .patternLine("m")
            .key('c', itemOrTag(CIRCUIT_BASIC, ItemReg.CIRCUIT_BASIC.get()))
            .key('e', BlockReg.EXPLOSIVE_CONDENSED.get())
            .key('m', ItemReg.MISSILE_MODULE.get())
            .addCriterion("circuit", hasItem(CIRCUIT_BASIC))
            .addCriterion("icbm_circuit", hasItem(ItemReg.CIRCUIT_BASIC.get()))
            .addCriterion("module", hasItem(ItemReg.MISSILE_MODULE.get()))
            .build(pWriter);

        shaped(ItemReg.EXPLOSIVE_EMP.get())
            .patternLine("rer")
            .patternLine("sas")
            .patternLine("sss")
            .key('r', Items.REDSTONE)
            .key('e', ItemReg.BATTERY.get())
            .key('a', BlockReg.EXPLOSIVE_REPULSIVE.get())
            .key('s', ItemReg.WIRE_COPPER.get())
            .addCriterion("item", hasItem(ItemReg.BATTERY.get()))
            .build(pWriter);

        CookingRecipeBuilder.smeltingRecipe(Ingredient.fromItems(ItemReg.CLUMP_STEEL.get()), ItemReg.INGOT_STEEL.get(), 0.1F, 200)
            .addCriterion("item", hasItem(ItemReg.CLUMP_STEEL.get()))
            .build(pWriter, new ResourceLocation(ICBMConstants.DOMAIN, "steel_ingot_from_clump"));

        CookingRecipeBuilder.smeltingRecipe(Ingredient.fromItems(ItemReg.PLATE_IRON.get()), Items.IRON_INGOT, 0.0F, 200)
            .addCriterion("item", hasItem(ItemReg.PLATE_IRON.get()))
            .build(pWriter, new ResourceLocation(ICBMConstants.DOMAIN, "iron_ingot_from_plate"));

        CookingRecipeBuilder.smeltingRecipe(Ingredient.fromItems(ItemReg.CLUMP_SALTPETER.get()), ItemReg.DUST_SALTPETER.get(), 0.1F, 200)
            .addCriterion("item", hasItem(ItemReg.CLUMP_SALTPETER.get()))
            .build(pWriter, new ResourceLocation(ICBMConstants.DOMAIN, "saltpeter_dust_from_clump"));
        // ================================

        // ======== BUILDING MATERIALS ========
        shaped(ItemReg.CONCRETE_NORMAL.get(), 8)
            .patternLine("sgs")
            .patternLine("gwg")
            .patternLine("sgs")
            .key('s', Items.SAND)
            .key('g', Items.GRAVEL)
            .key('w', Items.WATER_BUCKET)
            .addCriterion("item", hasItem(Items.SAND))
            .build(pWriter);

        shaped(ItemReg.CONCRETE_COMPACT.get(), 8)
            .patternLine("coc")
            .patternLine("oco")
            .patternLine("coc")
            .key('c', ItemReg.CONCRETE_NORMAL.get())
            .key('o', Items.OBSIDIAN)
            .addCriterion("item", hasItem(ItemReg.CONCRETE_NORMAL.get()))
            .build(pWriter);

        shaped(ItemReg.CONCRETE_REINFORCED.get(), 8)
            .patternLine("coc")
            .patternLine("oco")
            .patternLine("coc")
            .key('c', ItemReg.CONCRETE_COMPACT.get())
            .key('o', itemOrTag(INGOT_IRON, Items.IRON_INGOT))
            .addCriterion("iron", hasItem(INGOT_IRON))
            .addCriterion("vanilla_iron", hasItem(Items.IRON_INGOT))
            .build(pWriter);

        shaped(ItemReg.GLASS_REINFORCED.get(), 8)
            .patternLine("igi")
            .patternLine("gig")
            .patternLine("igi")
            .key('g', Blocks.GLASS)
            .key('i', itemOrTag(INGOT_IRON, Items.IRON_INGOT))
            .addCriterion("glass", hasItem(Blocks.GLASS))
            .addCriterion("iron", hasItem(INGOT_IRON))
            .addCriterion("vanilla_iron", hasItem(Items.IRON_INGOT))
            .build(pWriter);
        // ====================================

        // ======== SPIKES ========
        shaped(ItemReg.SPIKE_NORMAL.get(), 6)
            .patternLine("ccc")
            .patternLine("iii")
            .key('c', Items.CACTUS)
            .key('i', itemOrTag(INGOT_IRON, Items.IRON_INGOT))
            .addCriterion("cactus", hasItem(Items.CACTUS))
            .addCriterion("iron", hasItem(INGOT_IRON))
            .addCriterion("vanilla_iron", hasItem(Items.IRON_INGOT))
            .build(pWriter);

        shaped(ItemReg.SPIKE_POISON.get())
            .patternLine("c")
            .patternLine("i")
            .key('c', ItemReg.DUST_POISON.get())
            .key('i', ItemReg.SPIKE_NORMAL.get())
            .addCriterion("item", hasItem(ItemReg.SPIKE_NORMAL.get()))
            .build(pWriter);

        shaped(ItemReg.SPIKE_FIRE.get())
            .patternLine("c")
            .patternLine("i")
            .key('c', itemOrTag(DUSTS_SULFUR, ItemReg.DUST_SULFUR.get()))
            .key('i', ItemReg.SPIKE_NORMAL.get())
            .addCriterion("sulfur", hasItem(DUSTS_SULFUR))
            .addCriterion("icbm_sulfur", hasItem(ItemReg.DUST_SULFUR.get()))
            .build(pWriter);
        // =======================

        // ======== MACHINES ========
        shaped(ItemReg.LAUNCHER_FRAME.get())
            .patternLine("ibi")
            .patternLine("ibi")
            .key('i', itemOrTag(INGOT_IRON, Items.IRON_INGOT))
            .key('b', Blocks.IRON_BARS)
            .addCriterion("iron", hasItem(INGOT_IRON))
            .addCriterion("vanilla_iron", hasItem(Items.IRON_INGOT))
            .build(pWriter);

        shaped(ItemReg.LAUNCHER_BASE.get())
            .patternLine("ici")
            .patternLine("ppp")
            .key('i', itemOrTag(INGOT_STEEL, ItemReg.INGOT_STEEL.get()))
            .key('c', itemOrTag(CIRCUIT_BASIC, ItemReg.CIRCUIT_BASIC.get()))
            .key('p', ItemReg.PLATE_STEEL.get())
            .addCriterion("steel", hasItem(INGOT_STEEL))
            .addCriterion("icbm_steel", hasItem(ItemReg.INGOT_STEEL.get()))
            .build(pWriter);

        shaped(ItemReg.LAUNCHER_CONNECTOR.get(), 4)
            .patternLine("iwi")
            .patternLine("whw")
            .patternLine("iwi")
            .key('i', itemOrTag(INGOT_STEEL, ItemReg.INGOT_STEEL.get()))
            .key('w', itemOrTag(WIRE_COPPER, ItemReg.WIRE_COPPER.get()))
            .key('h', Items.HOPPER)
            .addCriterion("steel", hasItem(INGOT_STEEL))
            .addCriterion("icbm_steel", hasItem(ItemReg.INGOT_STEEL.get()))
            .build(pWriter);

        shaped(ItemReg.LAUNCHER_SCREEN.get())
            .patternLine("cg")
            .patternLine("sw")
            .key('c', itemOrTag(CIRCUIT_BASIC, ItemReg.CIRCUIT_BASIC.get()))
            .key('g', Blocks.GLASS)
            .key('s', itemOrTag(INGOT_STEEL, ItemReg.INGOT_STEEL.get()))
            .key('w', itemOrTag(WIRE_COPPER, ItemReg.WIRE_COPPER.get()))
            .addCriterion("steel", hasItem(INGOT_STEEL))
            .addCriterion("icbm_steel", hasItem(ItemReg.INGOT_STEEL.get()))
            .build(pWriter);

        shaped(ItemReg.LAUNCHER_CRUISE.get())
            .patternLine("CLP")
            .patternLine("SBS")
            .key('C', itemOrTag(CIRCUIT_ADVANCED, ItemReg.CIRCUIT_ADVANCED.get()))
            .key('L', ItemReg.LAUNCHER_BASE.get())
            .key('P', ItemReg.PLATE_STEEL.get())
            .key('S', itemOrTag(INGOT_STEEL, ItemReg.INGOT_STEEL.get()))
            .key('B', ItemReg.LAUNCHER_SCREEN.get())
            .addCriterion("launcher", hasItem(ItemReg.LAUNCHER_BASE.get()))
            .build(pWriter);

        shaped(ItemReg.EMP_TOWER_BASE.get())
            .patternLine("pwp")
            .patternLine("ece")
            .patternLine("prp")
            .key('p', ItemReg.PLATE_STEEL.get())
            .key('w', itemOrTag(WIRE_GOLD, ItemReg.WIRE_GOLD.get()))
            .key('e', ItemReg.BATTERY.get())
            .key('c', itemOrTag(CIRCUIT_ELITE, ItemReg.CIRCUIT_ELITE.get()))
            .key('r', Items.REDSTONE)
            .addCriterion("battery", hasItem(ItemReg.BATTERY.get()))
            .build(pWriter);

        shaped(ItemReg.EMP_TOWER_COIL.get())
            .patternLine("prp")
            .patternLine("ewe")
            .patternLine("prp")
            .key('p', ItemReg.PLATE_STEEL.get())
            .key('r', Items.REDSTONE)
            .key('e', ItemReg.BATTERY.get())
            .key('w', itemOrTag(WIRE_GOLD, ItemReg.WIRE_GOLD.get()))
            .addCriterion("battery", hasItem(ItemReg.BATTERY.get()))
            .build(pWriter);

        shaped(ItemReg.RADAR_SCREEN.get())
            .patternLine("gcs")
            .patternLine("pcp")
            .key('g', itemOrTag(INGOT_GOLD, Items.GOLD_INGOT))
            .key('c', itemOrTag(CIRCUIT_ADVANCED, ItemReg.CIRCUIT_ADVANCED.get()))
            .key('s', ItemReg.LAUNCHER_SCREEN.get())
            .key('p', ItemReg.PLATE_STEEL.get())
            .addCriterion("screen", hasItem(ItemReg.LAUNCHER_SCREEN.get()))
            .build(pWriter);
        // ==========================

        // ======== CARGO CARRIERS ========
        shaped(ItemReg.PARACHUTE.get(), 4)
            .patternLine(" C ")
            .patternLine("CGC")
            .patternLine("SSS")
            .key('C', Items.WHITE_CARPET)
            .key('G', Items.SLIME_BALL)
            .key('S', Items.STRING)
            .addCriterion("item", hasItem(Items.WHITE_CARPET))
            .build(pWriter);

        shaped(ItemReg.BALLON.get(), 4)
            .patternLine("SCS")
            .patternLine("CGC")
            .patternLine("SCS")
            .key('C', Items.WHITE_CARPET)
            .key('G', Items.BLAZE_POWDER)
            .key('S', Items.STRING)
            .addCriterion("item", hasItem(Items.WHITE_CARPET))
            .build(pWriter);

        new DynamicRecipe(RecipeCargoData.PARACHUTE_RECIPE_ID, RecipeReg.CARGO_HOLDER.getId(), RecipeReg.CARGO_HOLDER.get()).build(pWriter);
        new DynamicRecipe(RecipeCargoData.BALLOON_RECIPE_ID, RecipeReg.CARGO_HOLDER.getId(), RecipeReg.CARGO_HOLDER.get()).build(pWriter);
        new DynamicRecipe(RecipeCluster.RECIPE_ID, RecipeReg.CLUSTER_MISSILE.getId(), RecipeReg.CLUSTER_MISSILE.get()).build(pWriter);
        new DynamicRecipe(RecipeBomblet.RECIPE_ID, RecipeReg.BOMBLET.getId(), RecipeReg.BOMBLET.get()).build(pWriter);
        // ================================

        // ======== TOOLS ========
        shaped(ItemReg.TOOL_DEACTIVATION_KIT.get())
            .patternLine("w w")
            .patternLine("rar")
            .patternLine("ici")
            .key('i', itemOrTag(INGOT_COPPER, ItemReg.INGOT_COPPER.get()))
            .key('c', itemOrTag(CIRCUIT_BASIC, ItemReg.CIRCUIT_BASIC.get()))
            .key('w', PLANKS)
            .key('r', Items.REDSTONE)
            .key('a', Items.SHEARS)
            .addCriterion("item", hasItem(INGOT_COPPER))
            .addCriterion("icbm_copper", hasItem(ItemReg.INGOT_COPPER.get()))
            .build(pWriter);

        shaped(ItemReg.TOOL_POSITION_LASER.get())
            .patternLine("gci")
            .patternLine(" bw")
            .key('g', Blocks.GLASS)
            .key('b', Blocks.STONE_BUTTON)
            .key('i', itemOrTag(INGOT_STEEL, ItemReg.INGOT_STEEL.get()))
            .key('c', itemOrTag(CIRCUIT_BASIC, ItemReg.CIRCUIT_BASIC.get()))
            .key('w', PLANKS)
            .addCriterion("item", hasItem(INGOT_STEEL))
            .addCriterion("icbm_steel", hasItem(ItemReg.INGOT_STEEL.get()))
            .build(pWriter);

        shaped(ItemReg.LAUNCHER_HELD_DIRECT.get())
            .patternLine("sss")
            .patternLine("rcg")
            .patternLine("w w")
            .key('s', itemOrTag(INGOT_STEEL, ItemReg.INGOT_STEEL.get()))
            .key('r', ItemReg.TOOL_POSITION_LASER.get())
            .key('c', itemOrTag(CIRCUIT_BASIC, ItemReg.CIRCUIT_BASIC.get()))
            .key('g', itemOrTag(WIRE_COPPER, ItemReg.WIRE_COPPER.get()))
            .key('w', PLANKS)
            .addCriterion("steel", hasItem(INGOT_STEEL))
            .addCriterion("icbm_steel", hasItem(ItemReg.INGOT_STEEL.get()))
            .build(pWriter);

        shapeless(ItemReg.LAUNCHER_HELD_BALLISTIC.get())
            .addIngredient(ItemReg.LAUNCHER_HELD_DIRECT.get())
            .addIngredient(ItemReg.LAUNCHER_SCREEN.get())
            .addCriterion("launcher", hasItem(ItemReg.LAUNCHER_HELD_DIRECT.get()))
            .build(pWriter);

        shaped(ItemReg.TOOL_DETONATOR_REMOTE.get())
            .patternLine("iri")
            .patternLine("ici")
            .patternLine("ibi")
            .key('r', Items.REDSTONE_TORCH)
            .key('b', Items.OAK_BUTTON)
            .key('i', itemOrTag(INGOT_STEEL, ItemReg.INGOT_STEEL.get()))
            .key('c', itemOrTag(CIRCUIT_ADVANCED, ItemReg.CIRCUIT_ADVANCED.get()))
            .addCriterion("steel", hasItem(INGOT_STEEL))
            .addCriterion("icbm_steel", hasItem(ItemReg.INGOT_STEEL.get()))
            .build(pWriter);

        shaped(ItemReg.TOOL_DETONATOR_LASER.get())
            .patternLine("r  ")
            .patternLine(" c ")
            .patternLine("  h")
            .key('r', ItemReg.TOOL_POSITION_LASER.get())
            .key('c', itemOrTag(CIRCUIT_ELITE, ItemReg.CIRCUIT_ELITE.get()))
            .key('h', ItemReg.TOOL_DETONATOR_REMOTE.get())
            .addCriterion("radar", hasItem(ItemReg.TOOL_POSITION_LASER.get()))
            .build(pWriter);
        // ================================
    }

    private void addGrenadeRecipe(Consumer<IFinishedRecipe> writer, Item grenade, Block explosive) {
        shaped(grenade)
            .patternLine("s")
            .patternLine("x")
            .key('s', Items.STRING)
            .key('x', explosive)
            .addCriterion("item", hasItem(explosive))
            .build(writer);
    }

    private void addMinecartRecipe(Consumer<IFinishedRecipe> writer, Item minecart, Block explosive) {
        shaped(minecart)
            .patternLine("x")
            .patternLine("c")
            .key('x', explosive)
            .key('c', Items.MINECART)
            .addCriterion("item", hasItem(explosive))
            .build(writer);
    }

    private void addMissileRecipe(Consumer<IFinishedRecipe> writer, Item missile, Block explosive) {
        shapeless(missile)
            .addIngredient(ItemReg.MISSILE_MODULE.get())
            .addIngredient(explosive.asItem())
            .addCriterion("module", hasItem(ItemReg.MISSILE_MODULE.get()))
            .addCriterion("explosive", hasItem(explosive))
            .build(writer);
    }

    private Ingredient itemOrTag(Tag<Item> tag, Item item) {
        return Ingredient.merge(Arrays.asList(Ingredient.fromTag(tag), Ingredient.fromItems(item)));
    }

    private static class DynamicRecipe implements IFinishedRecipe {
        private final ResourceLocation id;
        private final ResourceLocation serializerId;
        private final IRecipeSerializer<?> serializer;

        private DynamicRecipe(String path, ResourceLocation serializerId, IRecipeSerializer<?> serializer) {
            this.id = new ResourceLocation(ICBMConstants.DOMAIN, path);
            this.serializerId = serializerId;
            this.serializer = serializer;
        }

        private void build(Consumer<IFinishedRecipe> writer) {
            writer.accept(this);
        }

        @Override
        public void serialize(JsonObject json) {
            json.addProperty("type", serializerId.toString());
        }

        @Override
        public ResourceLocation getID() {
            return id;
        }

        @Override
        public IRecipeSerializer<?> getSerializer() {
            return serializer;
        }

        @Override
        public JsonObject getAdvancementJson() {
            return null;
        }

        @Override
        public ResourceLocation getAdvancementID() {
            return null;
        }
    }

    private ShapedRecipeBuilder shaped(Item item, int count) {
        return ShapedRecipeBuilder.shapedRecipe(item, count);
    }

    private ShapedRecipeBuilder shaped(Item item) {
        return shaped(item, 1);
    }

    private ShapelessRecipeBuilder shapeless(Item item) {
        return ShapelessRecipeBuilder.shapelessRecipe(item);
    }

    private ShapedRecipeBuilder shaped(Block block) {
        return shaped(block.asItem(), 1);
    }

    private ShapedRecipeBuilder shaped(Block block, int count) {
        return shaped(block.asItem(), count);
    }
}
