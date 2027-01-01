package icbm.classic.content.blocks.generator.gui;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.cleanUp;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.createContainer;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.generatorInventory;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.getPlayer;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.setUp;
import static icbm.classic.content.blocks.generator.gui.GeneratorMenuTestHelper.tearDown;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GeneratorScreenTextureTest {
    private static final String TEXTURE_PATH = "textures/gui/gui_generator.png";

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
    void usesPackagedGeneratorTexture() {
        final PlayerEntity player = getPlayer();
        final ContainerGenerator container = createContainer(generatorInventory());
        final GuiGenerator screen = new GuiGenerator(container, player.inventory, player.getDisplayName());

        assertEquals(new ResourceLocation("icbm", TEXTURE_PATH), screen.getBackground());
        assertNotNull(getClass().getClassLoader().getResource("assets/icbm/" + TEXTURE_PATH));
    }
}
