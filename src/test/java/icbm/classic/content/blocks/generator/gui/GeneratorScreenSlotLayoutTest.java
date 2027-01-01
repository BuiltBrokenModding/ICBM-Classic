package icbm.classic.content.blocks.generator.gui;

import icbm.classic.prefab.inventory.InventoryWithSlots;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.assertPlayerInventory;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.assertSlot;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.cleanUp;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.createContainer;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.fuelInventory;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.setUp;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.tearDown;

class GeneratorScreenSlotLayoutTest {
    private static final int FUEL_SLOT_X = 79;
    private static final int FUEL_SLOT_Y = 55;
    private static final int PLAYER_INVENTORY_X = 8;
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
    void laysOutOneFuelSlotAboveThePlayerInventory() {
        final InventoryWithSlots inventory = fuelInventory();
        final ContainerGenerator container = createContainer(inventory);

        assertSlot(container, 0, FUEL_SLOT_X, FUEL_SLOT_Y);
        assertPlayerInventory(container, PLAYER_INVENTORY_X, PLAYER_INVENTORY_Y);
    }
}