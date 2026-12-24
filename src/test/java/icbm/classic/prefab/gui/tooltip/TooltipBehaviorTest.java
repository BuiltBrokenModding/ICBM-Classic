package icbm.classic.prefab.gui.tooltip;

import icbm.classic.prefab.gui.GuiContainerBase;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.inventory.container.Container;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

class TooltipBehaviorTest {

    @Test
    void resolvesSupplierTooltipWhenRequested() {
        final GuiContainerBase<Container> screen = mock(GuiContainerBase.class);
        final AtomicInteger requests = new AtomicInteger();
        final StringTextComponent tooltipText = new StringTextComponent("Current tooltip");
        final ExposedTooltip tooltip = new ExposedTooltip(screen, () -> {
            requests.incrementAndGet();
            return tooltipText;
        });

        assertSame(tooltipText, tooltip.resolve());
        assertEquals(1, requests.get());
    }

    @Test
    void selectsNormalAndShiftTooltips() {
        final GuiContainerBase<Container> screen = mock(GuiContainerBase.class);
        final StringTextComponent normal = new StringTextComponent("normal");
        final StringTextComponent shifted = new StringTextComponent("shifted");
        final ExposedTranslations tooltip = new ExposedTranslations(screen, normal);
        tooltip.withShift(shifted);

        try (MockedStatic<Screen> shiftState = mockStatic(Screen.class)) {
            shiftState.when(Screen::hasShiftDown).thenReturn(false);
            assertSame(normal, tooltip.resolve());

            shiftState.when(Screen::hasShiftDown).thenReturn(true);
            assertSame(shifted, tooltip.resolve());
        }
    }

    @Test
    void returnsNoShiftTooltipWhenOneWasNotConfigured() {
        final GuiContainerBase<Container> screen = mock(GuiContainerBase.class);
        final StringTextComponent normal = new StringTextComponent("normal");
        final ExposedTranslations tooltip = new ExposedTranslations(screen, normal);

        try (MockedStatic<Screen> shiftState = mockStatic(Screen.class)) {
            shiftState.when(Screen::hasShiftDown).thenReturn(true);
            assertNull(tooltip.resolve());
        }
    }

    private static final class ExposedTooltip extends Tooltip<GuiContainerBase<Container>> {
        private ExposedTooltip(GuiContainerBase<Container> screen, java.util.function.Supplier<ITextComponent> supplier) {
            super(screen, 0, 0, 12, 12, supplier);
        }

        private ITextComponent resolve() {
            return getTooltip();
        }
    }

    private static final class ExposedTranslations extends TooltipTranslations<GuiContainerBase<Container>> {
        private ExposedTranslations(GuiContainerBase<Container> screen, ITextComponent normal) {
            super(screen, 0, 0, 12, 12, normal);
        }

        private ITextComponent resolve() {
            return getTooltip();
        }
    }
}