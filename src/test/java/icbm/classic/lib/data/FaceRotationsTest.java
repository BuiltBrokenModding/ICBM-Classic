package icbm.classic.lib.data;

import net.minecraft.util.Direction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FaceRotationsTest {

    private static final Direction[][] FACE_CYCLES = {
        {Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST},
        {Direction.DOWN, Direction.NORTH, Direction.WEST, Direction.SOUTH, Direction.EAST},
        {Direction.NORTH, Direction.UP, Direction.WEST, Direction.DOWN, Direction.EAST},
        {Direction.SOUTH, Direction.UP, Direction.EAST, Direction.DOWN, Direction.WEST},
        {Direction.WEST, Direction.UP, Direction.SOUTH, Direction.DOWN, Direction.NORTH},
        {Direction.EAST, Direction.UP, Direction.NORTH, Direction.DOWN, Direction.SOUTH}
    };

    @Test
    void clockwiseAndCounterClockwiseFollowEachFaceCycle() {
        for (Direction[] faceCycle : FACE_CYCLES) {
            final Direction face = faceCycle[0];
            for (int i = 1; i < faceCycle.length; i++) {
                final Direction current = faceCycle[i];
                final Direction next = faceCycle[i % (faceCycle.length - 1) + 1];

                assertEquals(next, FaceRotations.rotateRight(face, current));
                assertEquals(current, FaceRotations.rotateLeft(face, next));
            }
        }
    }
}