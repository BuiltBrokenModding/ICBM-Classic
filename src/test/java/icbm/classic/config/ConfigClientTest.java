package icbm.classic.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("unit")
@DisplayName("ConfigClient spec")
class ConfigClientTest
{
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"missile_engine_smoke", "missile_launch_smoke"})
    @DisplayName("enables the 1.12 smoke settings by default")
    void enablesSmokeByDefault(String path)
    {
        final CommentedConfig config = CommentedConfig.inMemory();

        ConfigClient.SPEC.correct(config);

        Assertions.assertEquals(Boolean.TRUE, config.<Boolean>get(path));
    }
}
