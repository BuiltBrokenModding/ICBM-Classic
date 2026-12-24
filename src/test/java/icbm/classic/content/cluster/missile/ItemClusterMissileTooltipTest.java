package icbm.classic.content.cluster.missile;

import icbm.classic.api.ICBMClassicAPI;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.util.text.ITextComponent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class ItemClusterMissileTooltipTest {

    @BeforeAll
    public static void registerItems() {
        Bootstrap.register();
    }

    @Test
    public void clusterWithContentsShowsTooltip() {
        ItemClusterMissile item = new ItemClusterMissile(new Item.Properties());
        ItemStack stack = new ItemStack(item);
        CapabilityClusterMissileStack capability = (CapabilityClusterMissileStack) stack
            .getCapability(ICBMClassicAPI.MISSILE_STACK_CAPABILITY)
            .orElseThrow(IllegalStateException::new);
        capability.getActionDataCluster().getClusterSpawnEntries().add(new ItemStack(Items.ARROW));
        List<ITextComponent> lines = new ArrayList<>();

        item.addInformation(stack, null, lines, ITooltipFlag.TooltipFlags.NORMAL);

        Assertions.assertFalse(lines.isEmpty());
    }

    @Test
    public void clusterWithoutMissileCapabilityDoesNotCrashTooltip() {
        ItemClusterMissile item = new ItemClusterMissile(new Item.Properties());
        List<ITextComponent> lines = new ArrayList<>();

        Assertions.assertDoesNotThrow(() -> item.addInformation(
            new ItemStack(Items.ARROW), null, lines, ITooltipFlag.TooltipFlags.NORMAL
        ));
    }
}