package icbm.classic.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("unit")
@DisplayName("ConfigDebug spec")
class ConfigDebugTest
{
    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"debug_threads", "debug_explosives", "debug_missile_launches", "debug_missile_logic", "debug_missile_tracker"})
    @DisplayName("disables the 1.12 debug settings by default")
    void disablesDebugByDefault(String path)
    {
        final CommentedConfig config = CommentedConfig.inMemory();

        ConfigDebug.SPEC.correct(config);

        Assertions.assertEquals(Boolean.FALSE, config.<Boolean>get(path));
    }
}
