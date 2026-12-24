package icbm.classic.content.blocks.launcher.base.gui;

import icbm.classic.ICBMConstants;
import icbm.classic.content.blocks.launcher.base.TileLauncherBase;
import icbm.classic.lib.LanguageUtility;
import icbm.classic.prefab.gui.GuiContainerBase;
import icbm.classic.prefab.gui.TextInput;
import icbm.classic.prefab.gui.button.FaceRotationButton;
import icbm.classic.prefab.gui.components.SlotEnergyBar;
import icbm.classic.prefab.gui.tooltip.TooltipTranslations;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GuiLauncherBase extends GuiContainerBase<ContainerLaunchBase>
{
    public static final ResourceLocation TEXTURE = new ResourceLocation(ICBMConstants.DOMAIN, ICBMConstants.GUI_DIRECTORY + "gui_silo_base.png");
    public static final ITextComponent LOCK_HEIGHT_TOOLTIP = new TranslationTextComponent("gui.icbm.launcherbase.lock_height");
    public static final ITextComponent GROUP_ID_TOOLTIP = new TranslationTextComponent("gui.icbm.launcherbase.group_id");
    public static final ITextComponent GROUP_INDEX_TOOLTIP = new TranslationTextComponent("gui.icbm.launcherbase.group_index");
    public static final ITextComponent FIRING_DELAY_TOOLTIP = new TranslationTextComponent("gui.icbm.launcherbase.firing_delay");

    private final TileLauncherBase tileEntity;

    public GuiLauncherBase(ContainerLaunchBase container, PlayerInventory inventory, ITextComponent title)
    {
        super(container, inventory, title);
        this.tileEntity = container.getHost();
        xSize = 175;
        ySize = 166;
    }

    @Override
    public ResourceLocation getBackground() {
        return TEXTURE;
    }

    /** Adds the buttons (and other controls) to the screen in question. */
    @Override
    public void init()
    {
        super.init();

        int componentID = 0;

        // Target field
        addButton(TextInput.intField(this.font, guiLeft + 17, guiTop + 17, 30, 12,
            tileEntity::getLockHeight, tileEntity::setLockHeight, (o) -> TileLauncherBase.PACKET_LOCK_HEIGHT.sendToServer(tileEntity)));
        addButton(TextInput.intField(this.font, guiLeft + 82, guiTop + 17, 30, 12,
            tileEntity::getGroupId, tileEntity::setGroupId, (o) -> TileLauncherBase.PACKET_GROUP_ID.sendToServer(tileEntity)));
        addButton(TextInput.intField(this.font, guiLeft + 127, guiTop + 17, 30, 12,
            tileEntity::getGroupIndex, tileEntity::setGroupIndex, (o) -> TileLauncherBase.PACKET_GROUP_INDEX.sendToServer(tileEntity)));
        addButton(TextInput.intField(this.font, guiLeft + 17, guiTop + 17 + 16, 30, 12,
            tileEntity::getFiringDelay, tileEntity::setFiringDelay, (o) -> TileLauncherBase.PACKET_FIRING_DELAY.sendToServer(tileEntity)));

        addButton(new FaceRotationButton(guiLeft + 157, guiTop + 3,  tileEntity::getLaunchDirection, tileEntity::getSeatSide, tileEntity::setSeatSide,
            () -> TileLauncherBase.PACKET_SEAT_ROTATION.sendToServer(tileEntity)));

        addButton(new SlotEnergyBar(guiLeft + 141, guiTop + 66,
            tileEntity.energyStorage::getEnergyStored,
            tileEntity.energyStorage::getMaxEnergyStored,
            TEXTURE
           ).withActionCost(tileEntity::getFiringCost)
        );

        addButton(new TooltipTranslations(this, 4, 16, 14, 14, LOCK_HEIGHT_TOOLTIP).withDelay(1));
        addButton(new TooltipTranslations(this,68, 16, 14, 14, GROUP_ID_TOOLTIP).withDelay(1));
        addButton(new TooltipTranslations(this,113, 16, 14, 14, GROUP_INDEX_TOOLTIP).withDelay(1));
        addButton(new TooltipTranslations(this,4, 16 + 16, 14, 14, FIRING_DELAY_TOOLTIP).withDelay(1));
    }

    /** Draw the foreground layer for the GuiContainer (everything in front of the items) */
    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
    {
        this.font.drawString("\u00a77" + LanguageUtility.getLocal("gui.icbm.launcherbase"), 30, 6, 4210752);
        super.drawGuiContainerForegroundLayer(mouseX, mouseY);
    }
}
