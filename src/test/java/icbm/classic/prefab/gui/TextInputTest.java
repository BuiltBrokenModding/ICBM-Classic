package icbm.classic.prefab.gui;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.StringTextComponent;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class TextInputTest {

    @Test
    void reportsFocusGainAndLossToItsCommitHandler() {
        final List<Boolean> focusChanges = new ArrayList<>();
        final TextInput<String> field = new TextInput<>(fontRenderer(), 0, 0, 40, 12);
        field.setFocusChangedCallback(focusChanges::add);
        field.setSourceWatcher(() -> "");

        field.setFocused(true);
        field.setFocused(false);

        assertEquals(java.util.Arrays.asList(true, false), focusChanges);
    }

    @Test
    void doesNotNotifyForRepeatedFocusState() {
        final List<Boolean> focusChanges = new ArrayList<>();
        final TextInput<String> field = new TextInput<>(fontRenderer(), 0, 0, 40, 12);
        field.setFocusChangedCallback(focusChanges::add);
        field.setSourceWatcher(() -> "");

        field.setFocused(true);
        field.setFocused(true);
        field.setFocused(false);
        field.setFocused(false);

        assertEquals(java.util.Arrays.asList(true, false), focusChanges);
    }

    @Test
    void refreshesUnfocusedTextWhenItsSourceChanges() {
        final AtomicReference<String> source = new AtomicReference<>("initial");
        final TextInput<String> field = new TextInput<>(fontRenderer(), 0, 0, 40, 12);
        field.setSourceWatcher(source::get);

        field.update();
        assertEquals("initial", field.getText());

        field.setText("stale");
        source.set("updated");
        field.update();

        assertEquals("updated", field.getText());
    }

    @Test
    void refreshesTextAfterAnOlderServerSnapshotArrivesBeforeTheAcceptedValue() {
        final AtomicReference<String> source = new AtomicReference<>("initial");
        final TextInput<String> field = TextInput.textField(fontRenderer(), 0, 0, 40, 12,
            source::get, source::set, ignored -> { });
        field.update();
        field.setFocused(true);
        field.setText("submitted");

        field.setFocused(false);
        source.set("initial");
        field.update();
        source.set("submitted");
        field.update();

        assertEquals("submitted", field.getText());
    }

    @Test
    void preservesDraftTextWhileFocused() {
        final TextInput<String> field = new TextInput<>(fontRenderer(), 0, 0, 40, 12);
        field.setSourceWatcher(() -> "source");
        field.setFocused(true);
        field.setText("draft");

        field.update();

        assertEquals("draft", field.getText());
    }

    @Test
    void commitsValidIntegerAndNotifiesItsSourceListenerOnFocusLoss() {
        final AtomicInteger value = new AtomicInteger(4);
        final List<Integer> changes = new ArrayList<>();
        final TextInput<Integer> field = TextInput.intField(fontRenderer(), 0, 0, 40, 12,
            value::get, value::set, changes::add);
        field.setFocused(true);
        field.setText("17");

        field.setFocused(false);

        assertEquals(17, value.get());
        assertEquals(java.util.Collections.singletonList(17), changes);
        assertFalse(field.isErrored());
    }

    @Test
    void commitsValidIntegerOnceAfterTypingHasBeenIdle() {
        final AtomicInteger value = new AtomicInteger(4);
        final List<Integer> changes = new ArrayList<>();
        final TextInput<Integer> field = TextInput.intField(fontRenderer(), 0, 0, 40, 12,
            value::get, value::set, changes::add);
        field.update();
        field.setFocused(true);
        // Vanilla asks the game window about modifier keys, which does not exist in tests
        try (MockedStatic<Screen> ignored = mockStatic(Screen.class)) {
            assertTrue(field.keyPressed(259, 0, 0));
        }
        assertTrue(field.charTyped('1', 0));
        for(int tick = 0; tick < 5; tick++) {
            field.update();
        }
        assertTrue(field.charTyped('7', 0));

        assertEquals(4, value.get());
        assertEquals(java.util.Collections.emptyList(), changes);

        for(int tick = 0; tick < 9; tick++) {
            field.update();
        }
        assertEquals(4, value.get());
        assertEquals(java.util.Collections.emptyList(), changes);

        field.update();

        assertEquals(17, value.get());
        assertEquals(java.util.Collections.singletonList(17), changes);
        assertTrue(field.isFocused());
    }

    @Test
    void exposesValidationErrorWhenIntegerCannotBeParsed() {
        final AtomicInteger value = new AtomicInteger(4);
        final TextInput<Integer> field = TextInput.intField(fontRenderer(), 0, 0, 40, 12,
            value::get, value::set, ignored -> { });
        field.setFocused(true);
        field.setText("four");

        field.setFocused(false);

        assertEquals(4, value.get());
        assertTrue(field.isErrored());
        assertEquals("gui.icbm:error.format.number.int", field.getErrorFeedback().getUnformattedComponentText());
    }

    @Test
    void clearsValidationErrorAfterAValidEdit() {
        final AtomicInteger value = new AtomicInteger(4);
        final TextInput<Integer> field = TextInput.intField(fontRenderer(), 0, 0, 40, 12,
            value::get, value::set, ignored -> { });
        field.setFocused(true);
        field.setText("four");
        field.setFocused(false);
        assertTrue(field.isErrored());

        field.setFocused(true);
        field.setText("12");
        field.setFocused(false);

        assertEquals(12, value.get());
        assertFalse(field.isErrored());
    }

    @Test
    void doesNotNotifySourceListenerWhenCommittedValueIsUnchanged() {
        final AtomicInteger value = new AtomicInteger(4);
        final List<Integer> changes = new ArrayList<>();
        final TextInput<Integer> field = TextInput.intField(fontRenderer(), 0, 0, 40, 12,
            value::get, value::set, changes::add);
        field.update();
        field.setFocused(true);
        field.setFocused(false);

        assertEquals(java.util.Collections.emptyList(), changes);
    }

    @Test
    void acceptsCharacterInputOnlyWhileFocused() {
        final TextInput<String> field = new TextInput<>(fontRenderer(), 0, 0, 40, 12);

        assertFalse(field.charTyped('7', 0));

        field.setFocused(true);
        assertTrue(field.charTyped('7', 0));
        assertEquals("7", field.getText());
    }

    @Test
    void stringFieldCommitsTextAndSupportsExplicitErrorFeedback() {
        final AtomicReference<String> value = new AtomicReference<>("before");
        final TextInput<String> field = TextInput.textField(fontRenderer(), 0, 0, 40, 12,
            value::get, value::set, ignored -> { });
        field.setFocused(true);
        field.setText("after");
        field.setFocused(false);
        final StringTextComponent error = new StringTextComponent("invalid");

        field.setError(error);

        assertEquals("after", value.get());
        assertTrue(field.isErrored());
        assertEquals(error, field.getErrorFeedback());
    }

    private static FontRenderer fontRenderer() {
        final FontRenderer fontRenderer = mock(FontRenderer.class);
        when(fontRenderer.trimStringToWidth(anyString(), anyInt())).thenAnswer(invocation -> invocation.getArgument(0));
        when(fontRenderer.trimStringToWidth(anyString(), anyInt(), anyBoolean())).thenAnswer(invocation -> invocation.getArgument(0));
        return fontRenderer;
    }
}