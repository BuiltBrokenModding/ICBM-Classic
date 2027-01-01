package icbm.classic.content.blocks;

import icbm.classic.content.blocks.emptower.gui.ContainerEMPTower;
import icbm.classic.content.blocks.emptower.gui.GuiEMPTower;
import icbm.classic.content.blocks.generator.gui.ContainerGenerator;
import icbm.classic.content.blocks.generator.gui.GuiGenerator;
import icbm.classic.content.blocks.launcher.base.gui.ContainerLaunchBase;
import icbm.classic.content.blocks.launcher.base.gui.GuiLauncherBase;
import icbm.classic.content.blocks.launcher.cruise.gui.ContainerCruiseLauncher;
import icbm.classic.content.blocks.launcher.cruise.gui.GuiCruiseLauncher;
import icbm.classic.content.blocks.launcher.screen.gui.ContainerLaunchScreen;
import icbm.classic.content.blocks.launcher.screen.gui.GuiLauncherScreen;
import icbm.classic.content.blocks.radarstation.gui.ContainerRadarStation;
import icbm.classic.content.blocks.radarstation.gui.GuiRadarStation;
import org.junit.jupiter.api.Test;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuiContainerInteractionTest {
    @Test
    void eachScreenUsesItsMatchingContainer() {
        assertContainerType(GuiEMPTower.class, ContainerEMPTower.class);
        assertContainerType(GuiGenerator.class, ContainerGenerator.class);
        assertContainerType(GuiRadarStation.class, ContainerRadarStation.class);
        assertContainerType(GuiLauncherBase.class, ContainerLaunchBase.class);
        assertContainerType(GuiLauncherScreen.class, ContainerLaunchScreen.class);
        assertContainerType(GuiCruiseLauncher.class, ContainerCruiseLauncher.class);
    }

    private static void assertContainerType(Class<?> guiClass, Class<?> containerClass) {
        final Type genericSuperclass = guiClass.getGenericSuperclass();
        assertTrue(genericSuperclass instanceof ParameterizedType);
        final Type actualType = ((ParameterizedType) genericSuperclass).getActualTypeArguments()[0];
        assertEquals(containerClass, actualType);
    }
}