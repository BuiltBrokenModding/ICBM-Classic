package icbm.classic.prefab.gui.button;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class GuiButtonBaseTest {

    @Test
    void invokesConfiguredActionWhenPressed() {
        final AtomicInteger pressCount = new AtomicInteger();
        final TestButton button = new TestButton();

        assertSame(button, button.setAction(pressCount::incrementAndGet));
        button.onPress();
        button.onPress();

        assertEquals(2, pressCount.get());
    }

    @Test
    void pressingButtonWithoutActionIsSafe() {
        new TestButton().onPress();
    }

    private static final class TestButton extends GuiButtonBase<TestButton> {
        private TestButton() {
            super(0, 0, 10, 10, "");
        }
    }
}