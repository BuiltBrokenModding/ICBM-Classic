package icbm.classic.content.blocks.radarstation.gui;

import icbm.classic.content.blocks.radarstation.TileRadarStation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RadarComponentTest {

    @Test
    void scalesMeterSpacingWithDetectionRange() {
        final GuiRadarStation screen = mock(GuiRadarStation.class);
        final ContainerRadarStation container = mock(ContainerRadarStation.class);
        final TileRadarStation station = mock(TileRadarStation.class);
        when(screen.getContainer()).thenReturn(container);
        when(container.getHost()).thenReturn(station);
        when(station.getDetectionRange()).thenReturn(3, 100, 150);
        final RadarComponent component = new RadarComponent(screen, 5, 18);

        component.update();
        assertEquals(1, component.meterSpacing);

        component.update();
        assertEquals(40, component.meterSpacing);

        component.update();
        assertEquals(60, component.meterSpacing);
    }
}