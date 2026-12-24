package icbm.classic.mods.jei;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

public class JeiItemSubtypeKeyTest {

    @BeforeAll
    public static void registerItems() {
        Bootstrap.register();
    }

    @Test
    public void includesPayloadItemsAndStateInSubtypeKey() {
        ItemStack holder = new ItemStack(Items.CHEST);
        ItemStack firstPayload = new ItemStack(Items.APPLE);
        ItemStack secondPayload = new ItemStack(Items.STICK);

        String key = JeiItemSubtypeKey.create(holder, Arrays.asList(firstPayload, secondPayload), "ENTITY", stack -> null);

        Assertions.assertEquals("0|ENTITY|minecraft:apple:0|minecraft:stick:0", key);
    }

    @Test
    public void usesJeiSubtypeInformationForContainedItems() {
        ItemStack holder = new ItemStack(Items.CHEST);
        ItemStack payload = new ItemStack(Items.APPLE);

        String key = JeiItemSubtypeKey.create(holder, Collections.singletonList(payload), "ITEM", stack -> "custom-subtype");

        Assertions.assertEquals("0|ITEM|minecraft:apple:custom-subtype", key);
    }

    @Test
    public void doesNotAddPayloadDataForAnEmptyHolder() {
        String key = JeiItemSubtypeKey.create(new ItemStack(Items.CHEST), Collections.<ItemStack>emptyList(), "", stack -> null);

        Assertions.assertEquals("0", key);
    }

    @Test
    public void fallsBackToDamageWhenJeiSubtypeIsEmpty() {
        ItemStack damagedPayload = new ItemStack(Items.IRON_SWORD);
        damagedPayload.setDamage(5);

        String key = JeiItemSubtypeKey.create(new ItemStack(Items.CHEST), Collections.singletonList(damagedPayload), "ITEM", stack -> "");

        Assertions.assertEquals("0|ITEM|minecraft:iron_sword:5", key);
    }
}