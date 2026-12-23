package icbm.classic.content.cluster.missile;

import icbm.classic.content.cluster.action.ActionDataCluster;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class RecipeClusterTest {

    @BeforeAll
    public static void registerItems() {
        Bootstrap.register();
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
}