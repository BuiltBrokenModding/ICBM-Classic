package icbm.classic.prefab.gui;

import net.minecraft.client.gui.FontRenderer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class TextInputTest {

    @Test
    void reportsFocusGainAndLossToItsCommitHandler() {
        final List<Boolean> focusChanges = new ArrayList<>();
        final TextInput<String> field = new TextInput<>(mock(FontRenderer.class), 0, 0, 40, 12);
        field.setFocusChangedCallback(focusChanges::add);
        field.setSourceWatcher(() -> "");

        field.setFocused(true);
        field.setFocused(false);

        assertEquals(java.util.Arrays.asList(true, false), focusChanges);
    }
}