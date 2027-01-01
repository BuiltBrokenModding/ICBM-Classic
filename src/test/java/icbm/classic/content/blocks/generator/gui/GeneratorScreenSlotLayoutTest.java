package icbm.classic.content.blocks.generator.gui;

import icbm.classic.prefab.inventory.InventoryWithSlots;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.assertPlayerInventory;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.assertSlot;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.BATTERY_SLOT_COUNT;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.BATTERY_SLOT_START_INDEX;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.cleanUp;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.createContainer;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.FUEL_SLOT_INDEX;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.generatorInventory;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.setUp;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.tearDown;

class GeneratorScreenSlotLayoutTest {
    private static final int FUEL_SLOT_X = 79;
    private static final int FUEL_SLOT_Y = 55;
    private static final int FIRST_BATTERY_SLOT_X = 43;
    private static final int BATTERY_SLOT_Y = 27;
    private static final int BATTERY_SLOT_X_SPACING = 18;
    private static final int PLAYER_INVENTORY_X = 7;
    private static final int PLAYER_INVENTORY_Y = 84;

    @BeforeAll
    static void initialize() {
        setUp();
    }

    @AfterEach
    void cleanUpTest() {
        cleanUp();
    }

    @AfterAll
    static void tearDownTests() {
        tearDown();
    }

    @Test
    void laysOutFuelAndFiveBatterySlotsAboveThePlayerInventory() {
        final InventoryWithSlots inventory = generatorInventory();
        final ContainerGenerator container = createContainer(inventory);

        assertSlot(container, FUEL_SLOT_INDEX, FUEL_SLOT_X, FUEL_SLOT_Y);
        for (int battery = 0; battery < BATTERY_SLOT_COUNT; battery++) {
            assertSlot(container, BATTERY_SLOT_START_INDEX + battery, FIRST_BATTERY_SLOT_X + battery * BATTERY_SLOT_X_SPACING, BATTERY_SLOT_Y);
        }
        assertPlayerInventory(container, PLAYER_INVENTORY_X, PLAYER_INVENTORY_Y);
    }
}