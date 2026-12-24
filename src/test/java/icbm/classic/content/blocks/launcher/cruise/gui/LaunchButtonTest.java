package icbm.classic.content.blocks.launcher.cruise.gui;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LaunchButtonTest {

    @Test
    void updatesActiveStateFromConfiguredCheck() {
        final AtomicBoolean enabled = new AtomicBoolean(true);
        final LaunchButton button = new LaunchButton(0, 0);

        assertSame(button, button.setEnabledCheck(enabled::get));
        button.update();
        assertTrue(button.active);

        enabled.set(false);
        button.update();
        assertFalse(button.active);
    }

    @Test
    void leavesDefaultActiveStateAloneWithoutCheck() {
        final LaunchButton button = new LaunchButton(0, 0);

        button.update();

        assertTrue(button.active);
    }
}