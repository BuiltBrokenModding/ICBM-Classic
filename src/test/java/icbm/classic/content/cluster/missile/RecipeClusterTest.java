package icbm.classic.content.cluster.missile;

import com.builtbroken.mc.testing.junit.helpers.CraftingGridType;
import com.builtbroken.mc.testing.junit.helpers.CraftingHelper;
import icbm.classic.ICBMConstants;
import icbm.classic.RecipeTestHelper;
import icbm.classic.api.ICBMClassicAPI;
import icbm.classic.api.missiles.ICapabilityMissileStack;
import icbm.classic.content.cluster.action.ActionDataCluster;
import icbm.classic.prefab.item.ItemStackCapProvider;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class RecipeClusterTest {
    private static Item clusterItem;
    private static Capability<ICapabilityMissileStack> originalMissileStackCapability;

    @BeforeAll
    public static void setUpTestManager() {
        RecipeTestHelper.setUp("recipe-cluster");
        originalMissileStackCapability = ICBMClassicAPI.MISSILE_STACK_CAPABILITY;
        ICBMClassicAPI.MISSILE_STACK_CAPABILITY = RecipeTestHelper.mockCapability("test_missile_stack");
        clusterItem = new TestClusterItem();
    }

    @AfterEach
    public void cleanupBetweenTests() {
        RecipeTestHelper.cleanUp();
    }

    @AfterAll
    public static void tearDown() {
        RecipeTestHelper.tearDown();
        ICBMClassicAPI.MISSILE_STACK_CAPABILITY = originalMissileStackCapability;
    }

    @Test
    public void findsOneClusterAndMultiplePayloadsAndCopiesOneFromEachStack() {
        ItemStack cluster = new ItemStack(Items.CARROT);
        ItemStack arrows = new ItemStack(Items.ARROW, 8);
        ItemStack paper = new ItemStack(Items.PAPER, 3);

        RecipeCluster.RecipeInput input = RecipeCluster.findInput(
            Arrays.asList(ItemStack.EMPTY, arrows, cluster, paper),
            Items.CARROT,
            stack -> true,
            stack -> true
        );

        Assertions.assertNotNull(input);
        Assertions.assertSame(cluster, input.cluster);
        Assertions.assertEquals(Arrays.asList(arrows, paper), input.payloads);

        List<ItemStack> copies = RecipeCluster.copyPayloads(input.payloads);
        Assertions.assertEquals(2, copies.size());
        Assertions.assertNotSame(arrows, copies.get(0));
        Assertions.assertNotSame(paper, copies.get(1));
        Assertions.assertEquals(1, copies.get(0).getCount());
        Assertions.assertEquals(1, copies.get(1).getCount());
        Assertions.assertEquals(8, arrows.getCount());
        Assertions.assertEquals(3, paper.getCount());
    }

    @Test
    public void rejectsMissingDuplicateInvalidAndDisallowedInputs() {
        ItemStack cluster = new ItemStack(Items.CARROT);
        ItemStack payload = new ItemStack(Items.ARROW);

        Assertions.assertNull(RecipeCluster.findInput(
            Collections.singletonList(cluster), Items.CARROT, stack -> true, stack -> true
        ));
        Assertions.assertNull(RecipeCluster.findInput(
            Arrays.asList(cluster, new ItemStack(Items.CARROT), payload), Items.CARROT, stack -> true, stack -> true
        ));
        Assertions.assertNull(RecipeCluster.findInput(
            Arrays.asList(cluster, payload), Items.CARROT, stack -> false, stack -> true
        ));
        Assertions.assertNull(RecipeCluster.findInput(
            Arrays.asList(cluster, payload), Items.CARROT, stack -> true, stack -> false
        ));
        Assertions.assertNull(RecipeCluster.findInput(
            Arrays.asList(cluster, payload, new ItemStack(Items.CARROT)), Items.CARROT, stack -> true, stack -> true
        ));
    }

    @Test
    public void checksCapacityUsingExistingContentsAndOneEntryPerCraftingSlot() {
        List<ItemStack> existing = Collections.singletonList(new ItemStack(Items.ARROW));
        List<ItemStack> additions = Arrays.asList(new ItemStack(Items.PAPER, 64), new ItemStack(Items.STICK, 16));

        Assertions.assertTrue(RecipeCluster.fitsCapacity(existing, additions, stack -> 2, 6));
        Assertions.assertFalse(RecipeCluster.fitsCapacity(existing, additions, stack -> 2, 5));
        Assertions.assertFalse(RecipeCluster.fitsCapacity(existing, Collections.<ItemStack>emptyList(), stack -> 1, 200));
        Assertions.assertFalse(RecipeCluster.fitsCapacity(existing, additions, stack -> Integer.MAX_VALUE, Integer.MAX_VALUE));
    }

    @Test
    public void copiesExistingClusterContentsWithoutSharingStacks() {
        ActionDataCluster source = new ActionDataCluster();
        ItemStack existingPayload = new ItemStack(Items.ARROW, 5);
        source.getClusterSpawnEntries().add(existingPayload);

        ActionDataCluster destination = new ActionDataCluster();
        destination.getClusterSpawnEntries().add(new ItemStack(Items.PAPER));
        RecipeCluster.copyClusterContents(source, destination);

        Assertions.assertEquals(1, destination.getClusterSpawnEntries().size());
        ItemStack copiedPayload = destination.getClusterSpawnEntries().get(0);
        Assertions.assertNotSame(existingPayload, copiedPayload);
        Assertions.assertEquals(Items.ARROW, copiedPayload.getItem());
        Assertions.assertEquals(5, copiedPayload.getCount());
        copiedPayload.setCount(2);
        Assertions.assertEquals(5, existingPayload.getCount());
    }

    @Test
    public void craftsPayloadIntoClusterThroughCraftingTable() {
        RecipeTestHelper.registerRecipe(new RecipeCluster(new ResourceLocation(ICBMConstants.DOMAIN, RecipeCluster.RECIPE_ID), () -> clusterItem));
        ItemStack result = CraftingHelper.assertCrafts(RecipeTestHelper.getPlayer(), RecipeTestHelper.getWorld(),
            new ItemStack(clusterItem), CraftingGridType.CRAFTING_TABLE,
            ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY,
            ItemStack.EMPTY, new ItemStack(clusterItem), new ItemStack(Items.ARROW, 4),
            ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);

        CapabilityClusterMissileStack missileStack = (CapabilityClusterMissileStack) result
            .getCapability(ICBMClassicAPI.MISSILE_STACK_CAPABILITY).orElse(null);
        Assertions.assertNotNull(missileStack);
        Assertions.assertEquals(1, missileStack.getActionDataCluster().getClusterSpawnEntries().size());
        Assertions.assertEquals(Items.ARROW, missileStack.getActionDataCluster().getClusterSpawnEntries().get(0).getItem());
        Assertions.assertEquals(1, missileStack.getActionDataCluster().getClusterSpawnEntries().get(0).getCount());
    }

    private static class TestClusterItem extends Item {
        TestClusterItem() {
            super(new Item.Properties());
            setRegistryName(new ResourceLocation("icbm_test", "cluster"));
        }

        @Override
        public ICapabilityProvider initCapabilities(ItemStack stack, CompoundNBT nbt) {
            return new ItemStackCapProvider(stack).with(ICBMClassicAPI.MISSILE_STACK_CAPABILITY,
                () -> new CapabilityClusterMissileStack(() -> null));
        }
    }
}