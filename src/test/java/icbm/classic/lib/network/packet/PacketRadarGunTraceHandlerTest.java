package icbm.classic.lib.network.packet;

import icbm.classic.content.items.ItemRadarGun;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.world.World;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@DisplayName("PacketRadarGunTrace server handler")
class PacketRadarGunTraceHandlerTest {

    private static final Vec3d EYE = new Vec3d(0, 64, 0);

    private ServerPlayerEntity player;
    private World world;
    private ItemRadarGun radarGun;

    @BeforeAll
    static void initializeRegistries() {
        Bootstrap.register();
    }

    @BeforeEach
    void setUp() {
        world = Mockito.mock(World.class);
        player = Mockito.mock(ServerPlayerEntity.class);
        player.world = world;
        radarGun = Mockito.mock(ItemRadarGun.class);

        when(player.getEyePosition(1.0F)).thenReturn(EYE);
        when(player.getBoundingBox()).thenReturn(new AxisAlignedBB(-0.3, 63, -0.3, 0.3, 64.8, 0.3));
        // RayTraceContext builds an entity selection context that reads the main hand item
        when(player.getHeldItemMainhand()).thenReturn(ItemStack.EMPTY);
        when(world.isBlockLoaded(any(BlockPos.class))).thenReturn(true);
        holding(Hand.MAIN_HAND, radarGun);
    }

    private void holding(Hand hand, Item item) {
        final ItemStack stack = Mockito.mock(ItemStack.class);
        when(stack.getItem()).thenReturn(item);
        when(player.getHeldItem(hand)).thenReturn(stack);
    }

    /** Server-side ray trace from the player's eye reaches a block surface at the given point. */
    private void rayTraceHitsBlockAt(Vec3d hitPoint) {
        when(world.rayTraceBlocks(any(RayTraceContext.class))).thenReturn(
            new BlockRayTraceResult(hitPoint, Direction.UP, new BlockPos(hitPoint), false));
    }

    private void rayTraceMisses() {
        when(world.rayTraceBlocks(any(RayTraceContext.class))).thenReturn(
            BlockRayTraceResult.createMiss(new Vec3d(0, 64, 0), Direction.UP, BlockPos.ZERO));
    }

    private void verifyGpsStored(Vec3d hit) {
        verify(radarGun).onGpsData(eq(hit), eq(player), any(ItemStack.class));
    }

    private void verifyNothingStored() {
        verify(radarGun, never()).onGpsData(any(Vec3d.class), any(), any(ItemStack.class));
    }

    @Nested
    @DisplayName("when the request is legitimate")
    class LegitimateRequest {

        @Test
        @DisplayName("stores the hit position for a visible target in range")
        void storesPositionForVisibleTargetInRange() {
            // Arrange - target 50 blocks away with a clear line of sight
            final Vec3d hit = new Vec3d(50, 64, 0);
            rayTraceHitsBlockAt(hit);

            // Act
            new PacketRadarGunTrace(Hand.MAIN_HAND, hit).handleServerSide(player);

            // Assert
            verifyGpsStored(hit);
        }

        @Test
        @DisplayName("stores the hit position when the radar gun is in the off hand")
        void storesPositionForOffHand() {
            // Arrange
            holding(Hand.MAIN_HAND, Mockito.mock(Item.class));
            holding(Hand.OFF_HAND, radarGun);
            final Vec3d hit = new Vec3d(0, 64, 30);
            rayTraceHitsBlockAt(hit);

            // Act
            new PacketRadarGunTrace(Hand.OFF_HAND, hit).handleServerSide(player);

            // Assert
            verifyGpsStored(hit);
        }

        @Test
        @DisplayName("stores the hit position exactly at maximum range")
        void storesPositionAtMaximumRange() {
            // Arrange
            final Vec3d hit = new Vec3d(ItemRadarGun.MAX_RANGE, 64, 0);
            rayTraceHitsBlockAt(hit);

            // Act
            new PacketRadarGunTrace(Hand.MAIN_HAND, hit).handleServerSide(player);

            // Assert
            verifyGpsStored(hit);
        }
    }

    @Nested
    @DisplayName("when the held item is wrong")
    class WrongItem {

        @Test
        @DisplayName("ignores the packet when the requested hand holds another item")
        void ignoresWhenRequestedHandHoldsOtherItem() {
            // Arrange - radar gun is in the main hand, packet claims the off hand
            holding(Hand.OFF_HAND, Mockito.mock(Item.class));
            final Vec3d hit = new Vec3d(10, 64, 0);
            rayTraceHitsBlockAt(hit);

            // Act
            new PacketRadarGunTrace(Hand.OFF_HAND, hit).handleServerSide(player);

            // Assert
            verifyNothingStored();
        }
    }

    @Nested
    @DisplayName("when the requested position is not trustworthy")
    class UntrustedPosition {

        @Test
        @DisplayName("rejects a position beyond maximum range")
        void rejectsPositionBeyondMaximumRange() {
            // Arrange - client lies about reaching 5000 blocks away
            final Vec3d hit = new Vec3d(5000, 64, 0);
            rayTraceHitsBlockAt(hit);

            // Act
            new PacketRadarGunTrace(Hand.MAIN_HAND, hit).handleServerSide(player);

            // Assert
            verifyNothingStored();
        }

        @Test
        @DisplayName("rejects a position just past maximum range")
        void rejectsPositionJustPastMaximumRange() {
            // Arrange
            final Vec3d hit = new Vec3d(ItemRadarGun.MAX_RANGE + 5, 64, 0);
            rayTraceHitsBlockAt(hit);

            // Act
            new PacketRadarGunTrace(Hand.MAIN_HAND, hit).handleServerSide(player);

            // Assert
            verifyNothingStored();
        }

        @Test
        @DisplayName("rejects a position in an unloaded chunk")
        void rejectsPositionInUnloadedChunk() {
            // Arrange
            final Vec3d hit = new Vec3d(50, 64, 0);
            rayTraceHitsBlockAt(hit);
            when(world.isBlockLoaded(any(BlockPos.class))).thenReturn(false);

            // Act
            new PacketRadarGunTrace(Hand.MAIN_HAND, hit).handleServerSide(player);

            // Assert
            verifyNothingStored();
        }

        @Test
        @DisplayName("rejects a position floating in the air with no block along the line of sight")
        void rejectsPositionWithNoBlockOnLineOfSight() {
            // Arrange
            rayTraceMisses();
            final Vec3d hit = new Vec3d(50, 64, 0);

            // Act
            new PacketRadarGunTrace(Hand.MAIN_HAND, hit).handleServerSide(player);

            // Assert
            verifyNothingStored();
        }

        @Test
        @DisplayName("rejects a position hidden behind a nearer block")
        void rejectsPositionBehindNearerBlock() {
            // Arrange - wall at x=5 blocks the claimed hit at x=50
            rayTraceHitsBlockAt(new Vec3d(5, 64, 0));
            final Vec3d hit = new Vec3d(50, 64, 0);

            // Act
            new PacketRadarGunTrace(Hand.MAIN_HAND, hit).handleServerSide(player);

            // Assert
            verifyNothingStored();
        }

        @ParameterizedTest(name = "rejects non-finite coordinate {0}")
        @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
        @DisplayName("rejects non-finite coordinates")
        void rejectsNonFiniteCoordinates(double value) {
            // Arrange
            final Vec3d hit = new Vec3d(value, 64, 0);
            rayTraceHitsBlockAt(new Vec3d(50, 64, 0));

            // Act
            new PacketRadarGunTrace(Hand.MAIN_HAND, hit).handleServerSide(player);

            // Assert
            verifyNothingStored();
        }
    }
}
