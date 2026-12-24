package icbm.classic.content.blocks.radarstation;

import icbm.classic.config.machines.ConfigRadar;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;

class TileRadarStationTest {

    @Test
    void detectionRangeStaysWithinSupportedBounds() {
        final TileRadarStation station = mock(TileRadarStation.class, CALLS_REAL_METHODS);

        station.setDetectionRange(1);
        assertEquals(3, station.getDetectionRange());

        station.setDetectionRange(ConfigRadar.MAX_RANGE + 1);
        assertEquals(ConfigRadar.MAX_RANGE, station.getDetectionRange());
    }

    @Test
    void triggerRangeStaysWithinDetectionRange() {
        final TileRadarStation station = mock(TileRadarStation.class, CALLS_REAL_METHODS);
        station.setDetectionRange(100);

        station.setTriggerRange(-1);
        assertEquals(0, station.getTriggerRange());

        station.setTriggerRange(101);
        assertEquals(100, station.getTriggerRange());
    }

    @Test
    void reducingDetectionRangeReducesTheTriggerRange() {
        final TileRadarStation station = mock(TileRadarStation.class, CALLS_REAL_METHODS);
        station.setDetectionRange(100);
        station.setTriggerRange(80);

        station.setDetectionRange(50);

        assertEquals(50, station.getTriggerRange());
    }
}