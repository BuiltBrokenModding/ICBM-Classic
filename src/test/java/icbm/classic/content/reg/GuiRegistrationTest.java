package icbm.classic.content.reg;

import icbm.classic.ICBMConstants;
import icbm.classic.content.blocks.emptower.TileEMPTower;
import icbm.classic.content.blocks.launcher.base.TileLauncherBase;
import icbm.classic.content.blocks.launcher.cruise.TileCruiseLauncher;
import icbm.classic.content.blocks.launcher.screen.TileLauncherScreen;
import icbm.classic.content.blocks.radarstation.TileRadarStation;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Bootstrap;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

class GuiRegistrationTest {

    @Test
    void machineGuiContainersAreRegistered() throws Exception {
        Bootstrap.register();
        final Set<ResourceLocation> containerIds = getRegisteredIds(ContainerReg.CONTAINER_TYPES);

        Assertions.assertTrue(containerIds.contains(new ResourceLocation(ICBMConstants.DOMAIN, "emp_tower_base")));
        Assertions.assertTrue(containerIds.contains(new ResourceLocation(ICBMConstants.DOMAIN, "radar_screen")));
        Assertions.assertTrue(containerIds.contains(new ResourceLocation(ICBMConstants.DOMAIN, "launcher_base")));
        Assertions.assertTrue(containerIds.contains(new ResourceLocation(ICBMConstants.DOMAIN, "launcher_screen")));
        Assertions.assertTrue(containerIds.contains(new ResourceLocation(ICBMConstants.DOMAIN, "launcher_cruise")));
    }

    @Test
    void guiTilesProvideNamedMenus() {
        Assertions.assertTrue(INamedContainerProvider.class.isAssignableFrom(TileEMPTower.class));
        Assertions.assertTrue(INamedContainerProvider.class.isAssignableFrom(TileRadarStation.class));
        Assertions.assertTrue(INamedContainerProvider.class.isAssignableFrom(TileLauncherBase.class));
        Assertions.assertTrue(INamedContainerProvider.class.isAssignableFrom(TileLauncherScreen.class));
        Assertions.assertTrue(INamedContainerProvider.class.isAssignableFrom(TileCruiseLauncher.class));
    }

    @SuppressWarnings("unchecked")
    private static Set<ResourceLocation> getRegisteredIds(DeferredRegister<?> register) throws Exception {
        final Field entriesField = DeferredRegister.class.getDeclaredField("entries");
        entriesField.setAccessible(true);
        final Map<RegistryObject<?>, Supplier<?>> entries = (Map<RegistryObject<?>, Supplier<?>>) entriesField.get(register);
        return entries.keySet().stream()
            .map(RegistryObject::getId)
            .collect(Collectors.toSet());
    }
}