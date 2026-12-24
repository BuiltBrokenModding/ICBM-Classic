package icbm.classic.prefab.gui.tooltip;

import icbm.classic.prefab.gui.GuiContainerBase;
import net.minecraft.inventory.container.Container;
import net.minecraft.util.text.ITextComponent;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class TooltipBaseTest {

    @Test
    void waitsForHoverDelayAndResetsTimerWhenPointerLeaves() {
        final GuiContainerBase<Container> screen = mock(GuiContainerBase.class);
        final AtomicInteger tooltipRequests = new AtomicInteger();
        final TestTooltip tooltip = new TestTooltip(screen, tooltipRequests);
        tooltip.withDelay(1.0F);

        tooltip.render(5, 5, 0.6F);
        assertEquals(0, tooltipRequests.get());

        tooltip.render(50, 50, 0.1F);
        tooltip.render(5, 5, 0.5F);
        assertEquals(0, tooltipRequests.get());

        tooltip.render(5, 5, 0.6F);
        assertEquals(1, tooltipRequests.get());
        assertEquals(1.0F, tooltip.getHoverDelay());
    }

    private static final class TestTooltip extends TooltipBase<GuiContainerBase<Container>> {
        private final AtomicInteger tooltipRequests;

        private TestTooltip(GuiContainerBase<Container> screen, AtomicInteger tooltipRequests) {
            super(screen, 0, 0, 10, 10);
            this.tooltipRequests = tooltipRequests;
        }

        @Override
        protected ITextComponent getTooltip() {
            tooltipRequests.incrementAndGet();
            return null;
        }
    }
}