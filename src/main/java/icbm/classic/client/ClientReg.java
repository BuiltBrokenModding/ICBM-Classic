package icbm.classic.client;

import icbm.classic.ICBMConstants;
import icbm.classic.client.render.entity.*;
import icbm.classic.client.render.entity.item.RenderAsItem;
import icbm.classic.client.render.entity.layer.LayerChickenHelmet;
import icbm.classic.content.blast.redmatter.EntityRedmatter;
import icbm.classic.content.blast.redmatter.render.RenderRedmatter;
import icbm.classic.content.blocks.emptower.TESREmpTower;
import icbm.classic.content.blocks.emptower.TileEMPTower;
import icbm.classic.content.blocks.emptower.TileEmpTowerFake;
import icbm.classic.content.blocks.emptower.gui.GuiEMPTower;
import icbm.classic.content.blocks.generator.gui.GuiGenerator;
import icbm.classic.content.blocks.launcher.base.TESRLauncherBase;
import icbm.classic.content.blocks.launcher.base.TileLauncherBase;
import icbm.classic.content.blocks.launcher.base.gui.GuiLauncherBase;
import icbm.classic.content.blocks.launcher.cruise.TESRCruiseLauncher;
import icbm.classic.content.blocks.launcher.cruise.TileCruiseLauncher;
import icbm.classic.content.blocks.launcher.cruise.gui.GuiCruiseLauncher;
import icbm.classic.content.blocks.launcher.screen.gui.GuiLauncherScreen;
import icbm.classic.content.blocks.radarstation.gui.GuiRadarStation;
import icbm.classic.content.cargo.balloon.EntityBalloon;
import icbm.classic.content.cargo.parachute.EntityParachute;
import icbm.classic.content.cargo.parachute.RenderParachute;
import icbm.classic.content.cluster.bomblet.EntityBombDroplet;
import icbm.classic.content.cluster.bomblet.RenderBombDroplet;
import icbm.classic.content.entity.*;
import icbm.classic.content.entity.flyingblock.EntityFlyingBlock;
import icbm.classic.content.entity.flyingblock.RenderEntityBlock;
import icbm.classic.content.missile.entity.EntityMissile;
import icbm.classic.content.reg.BlockReg;
import icbm.classic.content.reg.ContainerReg;
import icbm.classic.lib.colors.ColorHelper;
import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IEnviromentBlockReader;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import javax.annotation.Nullable;

/**
 * Created by Dark(DarkGuardsman, Robin) on 1/7/19.
 */
public class ClientReg {

    public static void clientSetup(final FMLClientSetupEvent event) {
        final EntityRenderer<ChickenEntity> render = Minecraft.getInstance().getRenderManager().getRenderer(ChickenEntity.class);
        if (render instanceof ChickenRenderer) {
            ((ChickenRenderer) render).addLayer(new LayerChickenHelmet((ChickenRenderer) render));
        }
        registerScreens();
    }

    public static void registerBlockColor(ColorHandlerEvent.Block event) {
        event.getBlockColors().register(ClientReg::colorColoring, BlockReg.EMP_TOWER_BASE.get(), BlockReg.EMP_TOWER_COIL.get());
    }

    private static int colorColoring(BlockState state, @Nullable IEnviromentBlockReader worldIn, @Nullable BlockPos pos, int tintIndex) {
        if (worldIn != null && pos != null) {
            final TileEntity tile = worldIn.getTileEntity(pos);
            if (tile instanceof TileEMPTower) {
                //TODO cache as chargePercent(0 to 100 int) -> value
                int red = (int) Math.floor(Math.cos(((TileEMPTower) tile).getChargePercentage()) * 255);
                int blue = (int) Math.floor(Math.sin(((TileEMPTower) tile).getChargePercentage()) * 255);
                return ColorHelper.toRGB(red, 0, blue);
            } else if (tile instanceof TileEmpTowerFake && ((TileEmpTowerFake) tile).getHost() != null) {
                int red = (int) Math.floor(Math.cos(((TileEmpTowerFake) tile).getHost().getChargePercentage()) * 255);
                int blue = (int) Math.floor(Math.sin(((TileEmpTowerFake) tile).getHost().getChargePercentage()) * 255);
                return ColorHelper.toRGB(red, 0, blue);
            }
        }
        return 0;
    }

    public static void registerAllModels(ModelRegistryEvent event) {

        // Models needed for block entity renders
        ModelLoader.addSpecialModel(new ResourceLocation(ICBMConstants.DOMAIN, "block/emp_tower/coil"));
        ModelLoader.addSpecialModel(new ResourceLocation(ICBMConstants.DOMAIN, "block/emp_tower/electric"));

        // Models needed for entity renders
        ModelLoader.addSpecialModel(new ResourceLocation(ICBMConstants.DOMAIN, "entity/entity_balloon"));

        //---------------------------------------
        //Entity renders
        //---------------------------------------
        RenderingRegistry.registerEntityRenderingHandler(EntityExplosive.class, RenderExBlock::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityRedmatter.class, RenderRedmatter::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityFlyingBlock.class, RenderEntityBlock::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityExplosion.class, RenderExplosion::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityGrenade.class,
            (rm) -> new RenderAsItem<EntityGrenade>(rm, EntityGrenade::renderItemStack).setBillboard(true));
        RenderingRegistry.registerEntityRenderingHandler(EntityParachute.class, (r) -> new RenderParachute(r, 1));
        RenderingRegistry.registerEntityRenderingHandler(EntityBalloon.class,
            (rm) -> new RenderAsItem<EntityBalloon>(rm, (e) -> e.getRenderStack().orElseThrow(IllegalStateException::new)));
        RenderingRegistry.registerEntityRenderingHandler(EntityLightBeam.class, RenderLightBeam::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityExplosiveFragment.class, RenderFragments::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityBombDroplet.class, RenderBombDroplet::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityPlayerSeat.class, RenderSeat::new);
        RenderingRegistry.registerEntityRenderingHandler(EntitySmoke.class, RenderSmoke::new);

        RenderingRegistry.registerEntityRenderingHandler(EntityMissile.class, manager -> RenderMissile.INSTANCE = new RenderMissile(manager));

        ClientRegistry.bindTileEntitySpecialRenderer(TileLauncherBase.class, new TESRLauncherBase());
        ClientRegistry.bindTileEntitySpecialRenderer(TileCruiseLauncher.class, new TESRCruiseLauncher());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEMPTower.class, new TESREmpTower());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEmpTowerFake.class, new TESREmpTower());
    }

    public static void registerScreens() {
        ScreenManager.registerFactory(ContainerReg.EMP_TOWER_BASE.get(), GuiEMPTower::new);
        ScreenManager.registerFactory(ContainerReg.GENERATOR.get(), GuiGenerator::new);
        ScreenManager.registerFactory(ContainerReg.RADAR_STATION.get(), GuiRadarStation::new);
        ScreenManager.registerFactory(ContainerReg.LAUNCHER_BASE.get(), GuiLauncherBase::new);
        ScreenManager.registerFactory(ContainerReg.LAUNCHER_SCREEN.get(), GuiLauncherScreen::new);
        ScreenManager.registerFactory(ContainerReg.LAUNCHER_CRUISE.get(), GuiCruiseLauncher::new);
    }
}
