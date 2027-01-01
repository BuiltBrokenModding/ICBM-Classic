package icbm.classic.content.blocks.generator.gui;

import icbm.classic.prefab.gui.GuiContainerBase;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

public class GuiGenerator extends GuiContainerBase<ContainerGenerator> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("minecraft", "textures/gui/container/furnace.png");

    public GuiGenerator(ContainerGenerator container, PlayerInventory inventory, ITextComponent title) {
        super(container, inventory, title);
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    public ResourceLocation getBackground() {
        return TEXTURE;
    }
}