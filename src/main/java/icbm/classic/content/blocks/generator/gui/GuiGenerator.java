package icbm.classic.content.blocks.generator.gui;

import icbm.classic.lib.LanguageUtility;
import icbm.classic.prefab.gui.GuiContainerBase;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

public class GuiGenerator extends GuiContainerBase<ContainerGenerator> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("icbm", "textures/gui/gui_generator.png");

    public GuiGenerator(ContainerGenerator container, PlayerInventory inventory, ITextComponent title) {
        super(container, inventory, title);
		this.ySize = 166;
		this.xSize = 175;
    }

    @Override
    public ResourceLocation getBackground() {
        return TEXTURE;
    }

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
	{
		this.font.drawString("\u00a77" + LanguageUtility.getLocal("gui.icbm.generator"), 30, 6, 4210752);
		super.drawGuiContainerForegroundLayer(mouseX, mouseY);
	}
}
