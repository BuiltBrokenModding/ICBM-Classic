package icbm.classic.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Collections;

@Tag("unit")
@DisplayName("ConfigMain spec")
class ConfigMainTest
{
    @ParameterizedTest(name = "{0} defaults to {1}")
    @CsvSource({
        "use_energy, true",
        "protective_armor.min_chemical_gas_protection, 0.5",
        "protective_armor.min_viral_gas_protection, 0.8",
        "protective_armor.min_radiation_protection, 1.0",
        "protective_armor.min_debilitation_gas_protection, 0.1",
        "protective_armor.require_helmet, true",
    })
    @DisplayName("keeps the 1.12 keys and defaults")
    void keepsKeysAndDefaults(String path, String expected)
    {
        final CommentedConfig config = CommentedConfig.inMemory();

        ConfigMain.SPEC.correct(config);

        Assertions.assertEquals(expected, String.valueOf(config.<Object>get(path)));
    }

    @Test
    @DisplayName("defaults the item ratings to an empty list")
    void defaultsItemRatingsToEmptyList()
    {
        final CommentedConfig config = CommentedConfig.inMemory();

        ConfigMain.SPEC.correct(config);

        Assertions.assertEquals(Collections.emptyList(), config.<Object>get("protective_armor.item_ratings"));
    }

    @Test
    @DisplayName("limits protection percentages to one")
    void limitsProtectionPercentage()
    {
        final CommentedConfig config = CommentedConfig.inMemory();
        config.set("protective_armor.min_viral_gas_protection", 5.0);

        ConfigMain.SPEC.correct(config);

        Assertions.assertEquals(1.0, config.<Double>get("protective_armor.min_viral_gas_protection"));
    }
}
