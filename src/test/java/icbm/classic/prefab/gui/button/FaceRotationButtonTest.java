package icbm.classic.prefab.gui.button;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Direction;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mockStatic;

class FaceRotationButtonTest {

    @Test
    void rotatesClockwiseAndSendsUpdateWhenPressed() {
        final AtomicReference<Direction> rotation = new AtomicReference<>(Direction.NORTH);
        final AtomicInteger networkCalls = new AtomicInteger();
        final FaceRotationButton button = new FaceRotationButton(0, 0, () -> Direction.UP,
            rotation::get, rotation::set, networkCalls::incrementAndGet);

        try (MockedStatic<Screen> shiftState = mockStatic(Screen.class)) {
            shiftState.when(Screen::hasShiftDown).thenReturn(false);

            button.onPress();
        }

        assertEquals(Direction.EAST, rotation.get());
        assertEquals(1, networkCalls.get());
    }

    @Test
    void rotatesCounterClockwiseWhenShiftIsHeld() {
        final AtomicReference<Direction> rotation = new AtomicReference<>(Direction.NORTH);
        final AtomicInteger networkCalls = new AtomicInteger();
        final FaceRotationButton button = new FaceRotationButton(0, 0, () -> Direction.UP,
            rotation::get, rotation::set, networkCalls::incrementAndGet);

        try (MockedStatic<Screen> shiftState = mockStatic(Screen.class)) {
            shiftState.when(Screen::hasShiftDown).thenReturn(true);
            button.onPress();
        }

        assertEquals(Direction.WEST, rotation.get());
        assertEquals(1, networkCalls.get());
    }
}