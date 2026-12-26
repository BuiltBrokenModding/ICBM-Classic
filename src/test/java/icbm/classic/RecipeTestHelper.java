package icbm.classic;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.registry.Bootstrap;
import net.minecraftforge.common.capabilities.Capability;

import java.util.Collection;
import java.util.Collections;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class RecipeTestHelper {
    private static TestManager testManager;
    private static boolean bootstrapped;

    private RecipeTestHelper() {
    }

    public static void setUp(String name) {
        if (!bootstrapped) {
            Bootstrap.register();
            bootstrapped = true;
        }
        testManager = new TestManager(name, message -> {
            throw new AssertionError(message);
        });
        testManager.getWorld();
        testManager.getPlayer();
    }

    public static FakeWorldServer getWorld() {
        return testManager.getWorld();
    }

    public static TestPlayer getPlayer() {
        return testManager.getPlayer();
    }

    public static void registerRecipe(IRecipe<?> recipe) {
        getWorld().getRecipeManager().func_223389_a(Collections.singletonList(recipe));
    }

    public static void registerRecipes(Collection<IRecipe<?>> recipes) {
        getWorld().getRecipeManager().func_223389_a(recipes);
    }


    @SuppressWarnings("unchecked")
    public static <T> Capability<T> mockCapability(String name) {
        Capability<T> capability = mock(Capability.class);
        when(capability.getName()).thenReturn(name);
        return capability;
    }

    public static void cleanUp() {
        if (testManager != null) {
            testManager.cleanupBetweenTests();
        }
    }

    public static void tearDown() {
        if (testManager != null) {
            testManager.tearDownTest();
            testManager = null;
        }
    }
}