package icbm.classic.prefab.gui;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GuiFormatHelpersTest {

    @Test
    void parsesIntegerAndTrimsWhitespace() {
        final List<Integer> values = new ArrayList<>();

        assertNull(GuiFormatHelpers.parseInt(" -42 ", values::add));

        assertEquals(java.util.Collections.singletonList(-42), values);
    }

    @Test
    void reportsNullAndInvalidIntegerInput() {
        assertEquals("gui.icbm:error.null", GuiFormatHelpers.parseInt(null, ignored -> { }));
        assertEquals("gui.icbm:error.format.number.int", GuiFormatHelpers.parseInt("1.5", ignored -> { }));
    }

    @Test
    void parsesThreeDimensionalVectorWithWhitespace() {
        final List<Vec3d> values = new ArrayList<>();

        assertNull(GuiFormatHelpers.parseVec3d(" 1.5, -2, 3 ", values::add));

        assertEquals(1, values.size());
        assertEquals(1.5, values.get(0).x, 0.00001);
        assertEquals(-2.0, values.get(0).y, 0.00001);
        assertEquals(3.0, values.get(0).z, 0.00001);
    }

    @Test
    void reportsNullMalformedAndNonNumericVectorInput() {
        assertEquals("gui.icbm:error.null", GuiFormatHelpers.parseVec3d(null, ignored -> { }));
        assertEquals("gui.icbm:error.format.vector.3d", GuiFormatHelpers.parseVec3d("1,2", ignored -> { }));
        assertEquals("gui.icbm:error.format.vector.3d", GuiFormatHelpers.parseVec3d("1, two, 3", ignored -> { }));
    }
}