package icbm.classic.prefab.gui;

import net.minecraft.client.gui.widget.Widget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class GuiContainerBaseTest {

    @Test
    void ticksOnlyChildrenThatImplementTickingWidget() {
        final TestScreen screen = new TestScreen();
        final CountingWidget tickingWidget = new CountingWidget();
        final PlainWidget plainWidget = new PlainWidget();
        screen.add(tickingWidget);
        screen.add(plainWidget);

        screen.updateWidgets();

        assertEquals(1, tickingWidget.updates);
        assertEquals(0, plainWidget.updates);
    }

    private static final class TestScreen extends GuiContainerBase<Container> {
        private TestScreen() {
            super(mock(Container.class), mock(PlayerInventory.class), new StringTextComponent("title"));
        }

        @Override
        public ResourceLocation getBackground() {
            return null;
        }

        private void add(Widget widget) {
            children.add(widget);
        }
    }

    private static final class CountingWidget extends Widget implements ITickingWidget {
        private int updates;

        private CountingWidget() {
            super(0, 0, 10, 10, "");
        }

        @Override
        public void update() {
            updates++;
        }

        @Override
        public void renderButton(int mouseX, int mouseY, float partialTicks) {
        }
    }

    private static final class PlainWidget extends Widget {
        private int updates;

        private PlainWidget() {
            super(0, 0, 10, 10, "");
        }

        private void update() {
            updates++;
        }

        @Override
        public void renderButton(int mouseX, int mouseY, float partialTicks) {
        }
    }
}