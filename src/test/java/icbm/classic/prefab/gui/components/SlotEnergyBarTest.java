package icbm.classic.prefab.gui.components;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TranslationTextComponent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mockStatic;

class SlotEnergyBarTest {

    private static final ResourceLocation TEXTURE = new ResourceLocation("icbm", "textures/gui/test.png");

    @ParameterizedTest
    @CsvSource({
        "0, gui.icbmclassic:energy",
        "5, gui.icbmclassic:energy.withCost",
        "0, gui.icbmclassic:energy.withAction",
        "5, gui.icbmclassic:energy.withCostAndAction"
    })
    void selectsTooltipVariantBasedOnConfiguredCosts(int tickingCost, String expectedKey) throws ReflectiveOperationException {
        final int actionCost = expectedKey.endsWith("withAction") || expectedKey.endsWith("withCostAndAction") ? 7 : 0;
        final SlotEnergyBar bar = new SlotEnergyBar(0, 0, () -> 100, () -> 1000, TEXTURE);
        if (tickingCost > 0) {
            bar.withTickingCost(() -> tickingCost);
        }
        if (actionCost > 0) {
            bar.withActionCost(() -> actionCost);
        }

        try (MockedStatic<Screen> screen = mockStatic(Screen.class)) {
            screen.when(Screen::hasShiftDown).thenReturn(false);
            bar.update();
        }

        assertEquals(expectedKey, getTooltip(bar).getKey());
    }

    @ParameterizedTest
    @CsvSource({
        "999, 999",
        "1000, 1k",
        "1000000, 1M",
        "1000000000, 1G",
        "-1000, -1k"
    })
    void formatsEnergyWithExpectedUnit(int energy, String formattedEnergy) throws ReflectiveOperationException {
        final SlotEnergyBar bar = new SlotEnergyBar(0, 0, () -> energy, () -> 2_000_000_000, TEXTURE);

        try (MockedStatic<Screen> screen = mockStatic(Screen.class)) {
            screen.when(Screen::hasShiftDown).thenReturn(false);
            bar.update();
        }

        assertEquals(formattedEnergy, getTooltip(bar).getFormatArgs()[0]);
    }

    @Test
    void showsRawEnergyValuesWhileShiftIsHeld() throws ReflectiveOperationException {
        final SlotEnergyBar bar = new SlotEnergyBar(0, 0, () -> 900, () -> 2000, TEXTURE)
            .withTickingCost(() -> 80)
            .withActionCost(() -> 200);

        try (MockedStatic<Screen> screen = mockStatic(Screen.class)) {
            screen.when(Screen::hasShiftDown).thenReturn(true);
            bar.update();
        }

        final Object[] formatArgs = getTooltip(bar).getFormatArgs();
        assertEquals(900, formatArgs[0]);
        assertEquals(2000, formatArgs[1]);
        assertEquals(-80, formatArgs[2]);
        assertEquals(-200, formatArgs[3]);
    }

    @Test
    void refreshesTooltipWhenEnergyCostChangesWithoutEnergyChanging() throws ReflectiveOperationException {
        final AtomicInteger tickingCost = new AtomicInteger(10);
        final SlotEnergyBar bar = new SlotEnergyBar(0, 0, () -> 100, () -> 1000, TEXTURE)
            .withTickingCost(tickingCost::get);

        try (MockedStatic<Screen> screen = mockStatic(Screen.class)) {
            screen.when(Screen::hasShiftDown).thenReturn(false);
            bar.update();
            assertEquals("-10", getTooltip(bar).getFormatArgs()[2]);

            tickingCost.set(20);
            bar.update();
        }

        assertEquals("-20", getTooltip(bar).getFormatArgs()[2]);
    }

    private static TranslationTextComponent getTooltip(SlotEnergyBar bar) throws ReflectiveOperationException {
        final Field tooltipField = SlotEnergyBar.class.getDeclaredField("tooltip");
        tooltipField.setAccessible(true);
        return assertInstanceOf(TranslationTextComponent.class, tooltipField.get(bar));
    }
}