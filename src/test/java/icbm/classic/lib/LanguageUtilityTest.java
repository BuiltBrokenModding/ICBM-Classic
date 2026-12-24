package icbm.classic.lib;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class LanguageUtilityTest {

    @Test
    public void outputComponentsPassesFormattedLinesToConsumer() {
        List<ITextComponent> lines = new ArrayList<>();

        LanguageUtility.outputComponents(new StringTextComponent("Visible tooltip"), lines::add);

        Assertions.assertEquals(1, lines.size());
        Assertions.assertEquals("Visible tooltip", lines.get(0).getUnformattedComponentText());
    }
}