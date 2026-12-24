package icbm.classic.content.blocks.emptower;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

class TileEMPTowerTest {

    @Test
    void negativeRangeIsClampedToOneBlock() {
        final TileEMPTower tower = mock(TileEMPTower.class, CALLS_REAL_METHODS);
        doReturn(150).when(tower).getMaxRange();

        tower.setRange(-5);

        assertEquals(1, tower.getRange());
    }
}