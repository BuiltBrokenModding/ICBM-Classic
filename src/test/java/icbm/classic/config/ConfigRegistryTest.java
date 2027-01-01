package icbm.classic.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import icbm.classic.content.gas.ProtectiveArmorHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Collections;

@Tag("integration")
@DisplayName("ConfigRegistry")
class ConfigRegistryTest
{
    @BeforeAll
    static void beforeAll()
    {
        Bootstrap.register();
    }

    @Test
    @DisplayName("loads armor ratings when the main config changes")
    void loadsArmorRatings()
    {
        // Arrange - a main config with one rated item
        final CommentedConfig config = CommentedConfig.inMemory();
        config.set("protective_armor.item_ratings", Collections.singletonList("minecraft:iron_helmet=0.5"));
        ConfigMain.SPEC.setConfig(config);

        // Act
        ConfigRegistry.onConfigChanged(ConfigMain.SPEC);

        // Assert
        Assertions.assertEquals(0.5f, ProtectiveArmorHandler.getValue(new ItemStack(Items.IRON_HELMET)));
    }
}
