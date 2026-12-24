package icbm.classic.content.blocks;

import icbm.classic.api.ICBMClassicAPI;
import icbm.classic.content.blocks.emptower.BlockEmpTowerBase;
import icbm.classic.content.blocks.emptower.TileEMPTower;
import icbm.classic.content.blocks.emptower.gui.ContainerEMPTower;
import icbm.classic.content.blocks.emptower.gui.GuiEMPTower;
import icbm.classic.content.blocks.launcher.base.BlockLauncherBase;
import icbm.classic.content.blocks.launcher.base.TileLauncherBase;
import icbm.classic.content.blocks.launcher.base.gui.ContainerLaunchBase;
import icbm.classic.content.blocks.launcher.base.gui.GuiLauncherBase;
import icbm.classic.content.blocks.launcher.cruise.BlockCruiseLauncher;
import icbm.classic.content.blocks.launcher.cruise.TileCruiseLauncher;
import icbm.classic.content.blocks.launcher.cruise.gui.ContainerCruiseLauncher;
import icbm.classic.content.blocks.launcher.cruise.gui.GuiCruiseLauncher;
import icbm.classic.content.blocks.launcher.screen.BlockLaunchScreen;
import icbm.classic.content.blocks.launcher.screen.TileLauncherScreen;
import icbm.classic.content.blocks.launcher.screen.gui.ContainerLaunchScreen;
import icbm.classic.content.blocks.launcher.screen.gui.GuiLauncherScreen;
import icbm.classic.content.blocks.radarstation.BlockRadarStation;
import icbm.classic.content.blocks.radarstation.TileRadarStation;
import icbm.classic.content.blocks.radarstation.gui.ContainerRadarStation;
import icbm.classic.content.blocks.radarstation.gui.GuiRadarStation;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.world.World;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.network.NetworkHooks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class GuiContainerInteractionTest {
    private static final BlockPos POS = new BlockPos(2, 3, 4);

    @BeforeAll
    static void initializeRegistries() {
        Bootstrap.register();
    }

    @Test
    void empTowerInteractionOpensItsMenu() {
        assertOpensMenu(new BlockEmpTowerBase(properties()), mock(TileEMPTower.class));
    }

    @Test
    void radarStationInteractionOpensItsMenu() {
        assertOpensMenu(new BlockRadarStation(properties()), mock(TileRadarStation.class));
    }

    @Test
    void launcherBaseInteractionOpensItsMenu() {
        assertOpensMenu(new BlockLauncherBase(properties()), mock(TileLauncherBase.class));
    }

    @Test
    void launcherScreenInteractionOpensItsMenu() {
        assertOpensMenu(new BlockLaunchScreen(properties()), mock(TileLauncherScreen.class));
    }

    @Test
    void cruiseLauncherInteractionOpensItsMenu() {
        assertOpensMenu(new BlockCruiseLauncher(properties()), mock(TileCruiseLauncher.class));
    }

    @Test
    void eachScreenUsesItsMatchingContainer() {
        assertContainerType(GuiEMPTower.class, ContainerEMPTower.class);
        assertContainerType(GuiRadarStation.class, ContainerRadarStation.class);
        assertContainerType(GuiLauncherBase.class, ContainerLaunchBase.class);
        assertContainerType(GuiLauncherScreen.class, ContainerLaunchScreen.class);
        assertContainerType(GuiCruiseLauncher.class, ContainerCruiseLauncher.class);
    }

    private static void assertOpensMenu(Block block, TileEntity tile) {
        final World world = mock(World.class);
        final ServerPlayerEntity player = mock(ServerPlayerEntity.class);
        final ItemStack heldStack = mock(ItemStack.class);
        when(world.getTileEntity(POS)).thenReturn(tile);
        when(player.getHeldItem(Hand.MAIN_HAND)).thenReturn(heldStack);
        when(heldStack.getCapability(ICBMClassicAPI.GPS_CAPABILITY)).thenReturn(LazyOptional.empty());
        when(tile.getPos()).thenReturn(POS);

        try (MockedStatic<NetworkHooks> networkHooks = mockStatic(NetworkHooks.class)) {
            final boolean handled = block.onBlockActivated(
                block.getDefaultState(), world, POS, player, Hand.MAIN_HAND,
                new BlockRayTraceResult(Vec3d.ZERO, Direction.UP, POS, false)
            );

            assertTrue(handled);
            networkHooks.verify(() -> NetworkHooks.openGui(player, (INamedContainerProvider) tile, POS));
        }
    }

    private static void assertContainerType(Class<?> guiClass, Class<?> containerClass) {
        final Type genericSuperclass = guiClass.getGenericSuperclass();
        assertTrue(genericSuperclass instanceof ParameterizedType);
        final Type actualType = ((ParameterizedType) genericSuperclass).getActualTypeArguments()[0];
        assertEquals(containerClass, actualType);
    }

    private static Block.Properties properties() {
        return Block.Properties.create(Material.IRON);
    }
}