package icbm.classic.content.cargo;

import icbm.classic.content.cargo.balloon.BalloonProjectileData;
import icbm.classic.lib.projectile.ProjectileStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

public class RecipeCargoDataTest {

    @BeforeAll
    public static void registerItems() {
        Bootstrap.register();
    }

    @Test
    public void findsOneCarrierAndOneAllowedPayloadInEitherOrder() {
        ItemStack carrier = new ItemStack(Items.CARROT);
        ItemStack cargo = new ItemStack(Items.STICK, 8);

        RecipeCargoData.RecipeInput input = RecipeCargoData.findInput(
            Arrays.asList(ItemStack.EMPTY, cargo, carrier),
            Items.CARROT,
            stack -> true,
            stack -> true
        );

        Assertions.assertNotNull(input);
        Assertions.assertSame(carrier, input.carrier);
        Assertions.assertSame(cargo, input.cargo);
    }

    @Test
    public void rejectsInvalidCarrierForbiddenCargoAndExtraItems() {
        ItemStack carrier = new ItemStack(Items.CARROT);
        ItemStack cargo = new ItemStack(Items.STICK);

        Assertions.assertNull(RecipeCargoData.findInput(
            Arrays.asList(carrier, cargo), Items.CARROT, stack -> false, stack -> true
        ));
        Assertions.assertNull(RecipeCargoData.findInput(
            Arrays.asList(carrier, cargo), Items.CARROT, stack -> true, stack -> false
        ));
        Assertions.assertNull(RecipeCargoData.findInput(
            Arrays.asList(carrier, cargo, new ItemStack(Items.PAPER)), Items.CARROT, stack -> true, stack -> true
        ));
        Assertions.assertNull(RecipeCargoData.findInput(
            Arrays.asList(cargo), Items.CARROT, stack -> true, stack -> true
        ));
    }

    @Test
    public void storesOneCopyOfCargoInProjectileData() {
        ProjectileStack projectileStack = new ProjectileStack();
        ItemStack cargo = new ItemStack(Items.STICK, 8);
        BalloonProjectileData defaultData = new BalloonProjectileData(() -> null);

        CargoProjectileData<?, ?> result = RecipeCargoData.attachCargo(projectileStack, cargo, defaultData);

        Assertions.assertSame(defaultData, result);
        Assertions.assertSame(defaultData, projectileStack.getProjectileData());
        Assertions.assertEquals(Items.STICK, defaultData.getHeldItem().getItem());
        Assertions.assertEquals(1, defaultData.getHeldItem().getCount());
        Assertions.assertEquals(8, cargo.getCount());
    }

    @Test
    public void reusesExistingCargoDataAndRequiresFallbackDataWhenEmpty() {
        ProjectileStack projectileStack = new ProjectileStack();
        BalloonProjectileData existingData = new BalloonProjectileData(() -> null);
        projectileStack.setProjectileData(existingData);

        CargoProjectileData<?, ?> result = RecipeCargoData.attachCargo(
            projectileStack,
            new ItemStack(Items.PAPER, 3),
            new BalloonProjectileData(() -> null)
        );

        Assertions.assertSame(existingData, result);
        Assertions.assertEquals(Items.PAPER, existingData.getHeldItem().getItem());
        Assertions.assertEquals(1, existingData.getHeldItem().getCount());
        Assertions.assertNull(RecipeCargoData.attachCargo(new ProjectileStack(), new ItemStack(Items.PAPER), null));
    }
}