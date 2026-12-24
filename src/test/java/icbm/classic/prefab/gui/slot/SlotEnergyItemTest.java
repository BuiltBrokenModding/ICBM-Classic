package icbm.classic.prefab.gui.slot;

import icbm.classic.lib.energy.system.EnergySystem;
import icbm.classic.lib.energy.system.IEnergySystem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class SlotEnergyItemTest {

    @Test
    void acceptsItemsSupportedByAnEnergySystem() {
        final ItemStack stack = ItemStack.EMPTY;
        final IEnergySystem system = mock(IEnergySystem.class);
        when(system.canSupport(stack, null)).thenReturn(true);
        final SlotEnergyItem slot = new SlotEnergyItem(mock(IInventory.class), 0, 0, 0);

        try (MockedStatic<EnergySystem> energySystem = mockStatic(EnergySystem.class)) {
            energySystem.when(() -> EnergySystem.getSystem(stack, null)).thenReturn(system);

            assertTrue(slot.isItemValid(stack));
        }
    }

    @Test
    void rejectsItemsUnsupportedByAnEnergySystem() {
        final ItemStack stack = ItemStack.EMPTY;
        final IEnergySystem system = mock(IEnergySystem.class);
        when(system.canSupport(stack, null)).thenReturn(false);
        final SlotEnergyItem slot = new SlotEnergyItem(mock(IInventory.class), 0, 0, 0);

        try (MockedStatic<EnergySystem> energySystem = mockStatic(EnergySystem.class)) {
            energySystem.when(() -> EnergySystem.getSystem(stack, null)).thenReturn(system);

            assertFalse(slot.isItemValid(stack));
        }
    }
}