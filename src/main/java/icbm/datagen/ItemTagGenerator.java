package icbm.datagen;

import icbm.classic.ICBMConstants;
import icbm.classic.content.reg.ItemReg;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.ItemTagsProvider;
import net.minecraft.item.Item;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.RegistryObject;

public class ItemTagGenerator extends ItemTagsProvider {

    public ItemTagGenerator(DataGenerator generator) {
        super(generator);
    }

    @Override
    protected void registerTags() {
        addItems("projectiles/grenades",
            ItemReg.GRENADE_CONDENSED, ItemReg.GRENADE_SHRAPNEL, ItemReg.GRENADE_INCENDIARY, ItemReg.GRENADE_DEBILITATION,
            ItemReg.GRENADE_CHEMICAL, ItemReg.GRENADE_ANVIL, ItemReg.GRENADE_REPULSIVE, ItemReg.GRENADE_ATTRACTIVE,
            ItemReg.GRENADE_COLOR, ItemReg.GRENADE_SMOKE);

        addItems("explosives",
            ItemReg.EXPLOSIVE_CONDENSED, ItemReg.EXPLOSIVE_SHRAPNEL, ItemReg.EXPLOSIVE_INCENDIARY, ItemReg.EXPLOSIVE_DEBILITATION,
            ItemReg.EXPLOSIVE_CHEMICAL, ItemReg.EXPLOSIVE_ANVIL, ItemReg.EXPLOSIVE_REPULSIVE, ItemReg.EXPLOSIVE_ATTRACTIVE,
            ItemReg.EXPLOSIVE_COLOR, ItemReg.EXPLOSIVE_SMOKE, ItemReg.EXPLOSIVE_FRAGMENTATION, ItemReg.EXPLOSIVE_CONTAGIOUS,
            ItemReg.EXPLOSIVE_SONIC, ItemReg.EXPLOSIVE_BREACHING, ItemReg.EXPLOSIVE_THERMOBARIC, ItemReg.EXPLOSIVE_NUCLEAR,
            ItemReg.EXPLOSIVE_EMP, ItemReg.EXPLOSIVE_EXOTHERMIC, ItemReg.EXPLOSIVE_ENDOTHERMIC, ItemReg.EXPLOSIVE_GRAVITY,
            ItemReg.EXPLOSIVE_ENDER, ItemReg.EXPLOSIVE_ANTIMATTER, ItemReg.EXPLOSIVE_REDMATTER);

        addItems("minecarts/explosives",
            ItemReg.MINECART_CONDENSED, ItemReg.MINECART_SHRAPNEL, ItemReg.MINECART_INCENDIARY, ItemReg.MINECART_DEBILITATION,
            ItemReg.MINECART_CHEMICAL, ItemReg.MINECART_ANVIL, ItemReg.MINECART_REPULSIVE, ItemReg.MINECART_ATTRACTIVE,
            ItemReg.MINECART_COLOR, ItemReg.MINECART_SMOKE, ItemReg.MINECART_FRAGMENTATION, ItemReg.MINECART_CONTAGIOUS,
            ItemReg.MINECART_SONIC, ItemReg.MINECART_BREACHING, ItemReg.MINECART_THERMOBARIC, ItemReg.MINECART_NUCLEAR,
            ItemReg.MINECART_EMP, ItemReg.MINECART_EXOTHERMIC, ItemReg.MINECART_ENDOTHERMIC, ItemReg.MINECART_GRAVITY,
            ItemReg.MINECART_ENDER, ItemReg.MINECART_ANTIMATTER, ItemReg.MINECART_REDMATTER);

        addItems("projectiles/missiles",
            ItemReg.MISSILE_MODULE, ItemReg.MISSILE_SURFACE_TO_AIR, ItemReg.MISSILE_CLUSTER, ItemReg.MISSILE_HELD_ITEM,
            ItemReg.MISSILE_CONDENSED, ItemReg.MISSILE_SHRAPNEL, ItemReg.MISSILE_INCENDIARY, ItemReg.MISSILE_DEBILITATION,
            ItemReg.MISSILE_CHEMICAL, ItemReg.MISSILE_ANVIL, ItemReg.MISSILE_REPULSIVE, ItemReg.MISSILE_ATTRACTIVE,
            ItemReg.MISSILE_COLOR, ItemReg.MISSILE_SMOKE, ItemReg.MISSILE_FRAGMENTATION, ItemReg.MISSILE_CONTAGIOUS,
            ItemReg.MISSILE_SONIC, ItemReg.MISSILE_BREACHING, ItemReg.MISSILE_THERMOBARIC, ItemReg.MISSILE_NUCLEAR,
            ItemReg.MISSILE_EMP, ItemReg.MISSILE_EXOTHERMIC, ItemReg.MISSILE_ENDOTHERMIC, ItemReg.MISSILE_GRAVITY,
            ItemReg.MISSILE_ENDER, ItemReg.MISSILE_ANTIMATTER, ItemReg.MISSILE_REDMATTER);

        addItems("projectiles/bomblets", ItemReg.BOMBLET_EMPTY, ItemReg.BOMBLET_CONDENSED);
        addItems("projectiles/containers", ItemReg.PARACHUTE, ItemReg.BALLON);

        addItems("forge", "ingots/steel", ItemReg.INGOT_STEEL);
        addItems("forge", "ingots/copper", ItemReg.INGOT_COPPER);
        addItems("forge", "ingots/uranium");
        addItems("forge", "dusts/sulfur", ItemReg.DUST_SULFUR);
        addItems("forge", "dusts/saltpeter", ItemReg.DUST_SALTPETER);
        addItems("forge", "wires/copper", ItemReg.WIRE_COPPER);
        addItems("forge", "wires/gold", ItemReg.WIRE_GOLD);
        addItems("forge", "circuits/basic", ItemReg.CIRCUIT_BASIC);
        addItems("forge", "circuits/advanced", ItemReg.CIRCUIT_ADVANCED);
        addItems("forge", "circuits/elite", ItemReg.CIRCUIT_ELITE);
    }

    @SafeVarargs
    private final void addItems(String tagName, RegistryObject<? extends Item>... items) {
        addItems(ICBMConstants.DOMAIN, tagName, items);
    }

    @SafeVarargs
    private final void addItems(String namespace, String tagName, RegistryObject<? extends Item>... items) {
        Tag<Item> tag = new ItemTags.Wrapper(new ResourceLocation(namespace, tagName));
        getBuilder(tag);
        for (RegistryObject<? extends Item> item : items) {
            getBuilder(tag).add(item.get());
        }
    }
}
