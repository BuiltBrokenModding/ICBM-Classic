package icbm.classic.prefab.item;

import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ItemStackCapProviderTest {

    @Test
    public void serializesEmptyProviderWithoutCapabilityData() {
        ItemStackCapProvider provider = new ItemStackCapProvider(ItemStack.EMPTY);
        Assertions.assertTrue(provider.serializeNBT().isEmpty());
    }
}