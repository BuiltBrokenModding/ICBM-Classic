package icbm.classic.content.blocks.generator.gui;

import icbm.classic.prefab.inventory.InventoryWithSlots;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.BATTERY_SLOT_START_INDEX;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.FUEL_SLOT_INDEX;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.PLAYER_INVENTORY_START_SLOT_INDEX;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.PLAYER_HOTBAR_START_SLOT_INDEX;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.createContainer;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.getPlayer;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.generatorInventory;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.cleanUp;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.setUp;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.tearDown;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneratorContainerInteractionTest {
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
    void shiftClickMovesFuelIntoAndOutOfTheGenerator() {
        final InventoryWithSlots inventory = generatorInventory();
        final PlayerEntity player = getPlayer();
        final ContainerGenerator container = createContainer(inventory);
        player.inventory.setInventorySlotContents(0, new ItemStack(Items.COAL, 3));

        container.transferStackInSlot(player, PLAYER_HOTBAR_START_SLOT_INDEX);

        assertEquals(3, inventory.getStackInSlot(FUEL_SLOT_INDEX).getCount());
        assertTrue(player.inventory.getStackInSlot(0).isEmpty());

        container.transferStackInSlot(player, FUEL_SLOT_INDEX);

        assertTrue(inventory.getStackInSlot(FUEL_SLOT_INDEX).isEmpty());
        assertEquals(3, container.getSlot(PLAYER_INVENTORY_START_SLOT_INDEX).getStack().getCount());
    }

    @Test
    void shiftClickMovesEnergyItemsIntoBatterySlots() {
        final InventoryWithSlots inventory = generatorInventory();
        final PlayerEntity player = getPlayer();
        final ContainerGenerator container = createContainer(inventory);
        player.inventory.setInventorySlotContents(0, new ItemStack(Items.DIAMOND));

        container.transferStackInSlot(player, PLAYER_HOTBAR_START_SLOT_INDEX);

        assertEquals(1, inventory.getStackInSlot(BATTERY_SLOT_START_INDEX).getCount());
        assertTrue(player.inventory.getStackInSlot(0).isEmpty());
    }

    @Test
    void shiftClickDoesNotInsertNonFuelItems() {
        final InventoryWithSlots inventory = generatorInventory();
        final PlayerEntity player = getPlayer();
        final ContainerGenerator container = createContainer(inventory);
        player.inventory.setInventorySlotContents(0, new ItemStack(Items.STONE));

        container.transferStackInSlot(player, PLAYER_HOTBAR_START_SLOT_INDEX);

        assertTrue(inventory.getStackInSlot(FUEL_SLOT_INDEX).isEmpty());
        assertEquals(1, player.inventory.getStackInSlot(0).getCount());
    }
}