package icbm.classic.content.cargo;

import com.builtbroken.mc.testing.junit.helpers.CraftingGridType;
import com.builtbroken.mc.testing.junit.helpers.CraftingHelper;
import icbm.classic.ICBMConstants;
import icbm.classic.RecipeTestHelper;
import icbm.classic.api.ICBMClassicAPI;
import icbm.classic.api.missiles.projectile.IProjectileStack;
import icbm.classic.content.cargo.balloon.BalloonProjectileData;
import icbm.classic.content.cargo.parachute.ParachuteProjectileData;
import icbm.classic.lib.projectile.ProjectileStack;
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

public class RecipeCargoDataTest {
    private static Item parachuteItem;
    private static Capability<IProjectileStack> originalProjectileCapability;

    @BeforeAll
    public static void setUpTestManager() {
        RecipeTestHelper.setUp("recipe-cargo-data");
        originalProjectileCapability = ICBMClassicAPI.PROJECTILE_STACK_CAPABILITY;
        ICBMClassicAPI.PROJECTILE_STACK_CAPABILITY = RecipeTestHelper.mockCapability("test_projectile_stack");
        parachuteItem = new TestProjectileItem();
    }

    @AfterEach
    public void cleanupBetweenTests() {
        RecipeTestHelper.cleanUp();
    }

    @AfterAll
    public static void tearDown() {
        RecipeTestHelper.tearDown();
        ICBMClassicAPI.PROJECTILE_STACK_CAPABILITY = originalProjectileCapability;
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

    @Test
    public void craftsCargoInParachuteThroughCraftingTable() {
        RecipeTestHelper.registerRecipe(new RecipeCargoData(new ResourceLocation(ICBMConstants.DOMAIN, RecipeCargoData.PARACHUTE_RECIPE_ID),
            () -> parachuteItem, () -> Items.LEAD, () -> Items.CHEST, () -> Items.BOW));
        ItemStack result = CraftingHelper.assertCrafts(RecipeTestHelper.getPlayer(), RecipeTestHelper.getWorld(),
            new ItemStack(parachuteItem), CraftingGridType.CRAFTING_TABLE,
            new ItemStack(parachuteItem), new ItemStack(Items.COOKIE), ItemStack.EMPTY,
            ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY,
            ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);

        ProjectileStack projectileStack = (ProjectileStack) result.getCapability(ICBMClassicAPI.PROJECTILE_STACK_CAPABILITY).orElse(null);
        Assertions.assertNotNull(projectileStack);
        Assertions.assertTrue(projectileStack.getProjectileData() instanceof ParachuteProjectileData);
        Assertions.assertEquals(Items.COOKIE, ((ParachuteProjectileData) projectileStack.getProjectileData()).getHeldItem().getItem());
    }

    private static class TestProjectileItem extends Item {
        TestProjectileItem() {
            super(new Item.Properties());
            setRegistryName(new ResourceLocation("icbm_test", "parachute"));
        }

        @Override
        public ICapabilityProvider initCapabilities(ItemStack stack, CompoundNBT nbt) {
            return new ItemStackCapProvider(stack).with(ICBMClassicAPI.PROJECTILE_STACK_CAPABILITY, ProjectileStack::new);
        }
    }
}