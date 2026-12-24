package icbm.classic.content.blocks.radarstation.gui;

import icbm.classic.ICBMConstants;
import icbm.classic.content.blocks.launcher.LauncherLangs;
import icbm.classic.content.blocks.radarstation.TileRadarStation;
import icbm.classic.prefab.gui.GuiContainerBase;
import icbm.classic.prefab.gui.TextInput;
import icbm.classic.prefab.gui.button.RedstoneButton;
import icbm.classic.prefab.gui.components.SlotEnergyBar;
import icbm.classic.prefab.gui.tooltip.TooltipTranslations;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

public class GuiRadarStation extends GuiContainerBase<ContainerRadarStation>
{
    public static final ResourceLocation TEXTURE = new ResourceLocation(ICBMConstants.DOMAIN, ICBMConstants.GUI_DIRECTORY + "gui_radar.png");

    private final TileRadarStation tileEntity;

    public GuiRadarStation(ContainerRadarStation container, PlayerInventory inventory, ITextComponent title)
    {
        super(container, inventory, title);
        this.tileEntity = container.getHost();
        this.ySize = 184;
        this.xSize = 175;
    }

    @Override
    public ResourceLocation getBackground() {
        return TEXTURE;
    }

    @Override
    public void init()
    {
        super.init();

        int componentID = 0;

        // Hz
        addButton(TextInput.textField(font, guiLeft + 135, guiTop + 17, 34, 12,
            tileEntity.getRadio()::getChannel, tileEntity.getRadio()::setChannel, (o) -> TileRadarStation.PACKET_RADIO_HZ.sendToServer(tileEntity)));

        // trigger
        addButton(TextInput.intField(font, guiLeft + 18, guiTop + 77, 29, 12,
            tileEntity::getTriggerRange, tileEntity::setTriggerRange, (o) -> TileRadarStation.PACKET_TRIGGER_RANGE.sendToServer(tileEntity)));

        // detection
        addButton(TextInput.intField(font, guiLeft + 49, guiTop + 77, 29, 12,
            tileEntity::getDetectionRange, tileEntity::setDetectionRange, (o) -> TileRadarStation.PACKET_DETECTION_RANGE.sendToServer(tileEntity)));

        addButton(
            new RedstoneButton( 160 + guiLeft, 3 + guiTop, tileEntity::isOutputRedstone)
            .setAction(() -> TileRadarStation.PACKET_REDSTONE_OUTPUT.sendToServer(tileEntity))
                .setTooltip(() -> {
                    if(tileEntity.isOutputRedstone()) {
                        return TileRadarStation.TRANSLATION_TOOLTIP_REDSTONE_ON;
                    }
                    return TileRadarStation.TRANSLATION_TOOLTIP_REDSTONE_OFF;
                })
        );

        addButton(new SlotEnergyBar(guiLeft + 141, guiTop + 66,
            tileEntity.energyStorage::getEnergyStored,
            tileEntity.energyStorage::getMaxEnergyStored,
            TEXTURE)
            .withTickingCost(tileEntity::getEnergyCost)
        );
        addButton(new RadarComponent(this, 5, 18));

        // Range tooltip
        addButton(new TooltipTranslations(this,4, 76, 14, 14, TileRadarStation.TRANSLATION_TOOLTIP_RANGE).withShift(TileRadarStation.TRANSLATION_TOOLTIP_RANGE_SHIFT).withDelay(1));

        // Radio tooltip
        addButton(new TooltipTranslations(this,119, 16, 14, 14, LauncherLangs.TRANSLATION_TOOLTIP_RADIO).withDelay(1));
    }

    /** Draw the foreground layer for the GuiContainer (everything in front of the items) */
    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
    {
        this.font.drawString("\u00a77" + tileEntity.getDisplayName().getFormattedText(), 30, 6, 4210752);
        super.drawGuiContainerForegroundLayer(mouseX, mouseY);
    }
}
