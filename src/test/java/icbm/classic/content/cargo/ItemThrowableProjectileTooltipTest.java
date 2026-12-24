package icbm.classic.content.cargo;

import icbm.classic.api.ICBMClassicAPI;
import icbm.classic.api.missiles.projectile.IProjectileDataRegistry;
import icbm.classic.content.cargo.parachute.ParachuteProjectileData;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.util.text.ITextComponent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class ItemThrowableProjectileTooltipTest {

    @BeforeAll
    public static void registerItems() {
        Bootstrap.register();
    }

    @Test
    public void emptyCargoProjectileShowsBasicTooltip() {
        ItemThrowableProjectile item = new ItemThrowableProjectile(new Item.Properties()) {
            @Override
            public String getTranslationKey(ItemStack stack) {
                return "item.icbm.parachute";
            }
        };
        List<ITextComponent> lines = new ArrayList<>();

        item.addInformation(new ItemStack(item), null, lines, ITooltipFlag.TooltipFlags.NORMAL);

        Assertions.assertFalse(lines.isEmpty());
    }

    @Test
    public void parachuteTooltipDoesNotRequireProjectileRegistryInitialization() {
        final IProjectileDataRegistry previousRegistry = ICBMClassicAPI.PROJECTILE_DATA_REGISTRY;
        try {
            ICBMClassicAPI.PROJECTILE_DATA_REGISTRY = null;

            final ParachuteProjectileData data = new ParachuteProjectileData(() -> null);
            Assertions.assertEquals("projectile.icbm.holder.parachute", data.getTranslationKey());
            Assertions.assertNotNull(data.getTooltip());
        }
        finally {
            ICBMClassicAPI.PROJECTILE_DATA_REGISTRY = previousRegistry;
        }
    }
}