package icbm.classic.prefab.gui.tooltip;

import icbm.classic.prefab.gui.GuiContainerBase;
import net.minecraft.inventory.container.Container;
import net.minecraft.util.text.StringTextComponent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TooltipPositionTest {

    @Test
    void positionsTooltipRelativeToCenteredGui() {
        final GuiContainerBase<Container> screen = mock(GuiContainerBase.class);
        when(screen.getGuiLeft()).thenReturn(120);
        when(screen.getGuiTop()).thenReturn(45);

        final TooltipTranslations<GuiContainerBase<Container>> tooltip = new TooltipTranslations<>(
            screen, 4, 16, 14, 14, new StringTextComponent("Tooltip")
        );

        assertEquals(124, tooltip.x);
        assertEquals(61, tooltip.y);
    }
}