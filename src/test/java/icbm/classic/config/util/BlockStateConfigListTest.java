package icbm.classic.config.util;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

class BlockStateConfigListTest {

    @BeforeAll
    static void beforeAll() {
        Bootstrap.register();
    }

    @Test
    void uppercaseBlockPropertyIdentifierIsNormalizedAndWarned() {
        final TestContainsCheck configList = new TestContainsCheck("test", (config) -> {});

        Assertions.assertTrue(configList.handleEntry("test", "MINECRAFT:OAK_LOG[axis:y]=true", 0));

        Assertions.assertTrue(configList.isAllowed(Blocks.OAK_LOG.getDefaultState()));
        Assertions.assertEquals(Collections.singletonList("Resource identifier 'MINECRAFT:OAK_LOG' normalized to 'minecraft:oak_log'"), configList.warnings);
    }

    @Test
    void uppercaseReplacementIdentifierIsNormalizedAndWarned() {
        final TestBlockOut configList = new TestBlockOut("test", (config) -> {});

        Assertions.assertEquals(Blocks.STONE.getDefaultState(), configList.parseReplacement("MINECRAFT:STONE"));
        Assertions.assertEquals(Collections.singletonList("Resource identifier 'MINECRAFT:STONE' normalized to 'minecraft:stone'"), configList.warnings);
    }

    @Test
    void fuzzyContainsEntryMatchesRegisteredBlocks() {
        final TestContainsCheck configList = new TestContainsCheck("test", (config) -> {});

        Assertions.assertTrue(configList.handleEntry("test", "minecraft:~log~", 0));

        Assertions.assertEquals(Boolean.TRUE, configList.getValue(Blocks.OAK_LOG.getDefaultState()));
        Assertions.assertNull(configList.getValue(Blocks.STONE.getDefaultState()));
    }

    private static class TestContainsCheck extends BlockStateConfigList.ContainsCheck {
        private final List<String> warnings = new ArrayList<>();

        private TestContainsCheck(String name, Consumer<BlockStateConfigList<Boolean>> reloadCallback) {
            super(name, reloadCallback);
        }

        @Override
        protected void issue(String source, String entry, String message, boolean isError) {
            Assertions.assertFalse(isError);
            warnings.add(message);
        }
    }

    private static class TestBlockOut extends BlockStateConfigList.BlockOut {
        private final List<String> warnings = new ArrayList<>();

        private TestBlockOut(String name, Consumer<BlockStateConfigList<BlockState>> reloadCallback) {
            super(name, reloadCallback);
        }

        private BlockState parseReplacement(String value) {
            return super.parseBlockState("test", value, value);
        }

        @Override
        protected void issue(String source, String entry, String message, boolean isError) {
            Assertions.assertFalse(isError);
            warnings.add(message);
        }
    }
}