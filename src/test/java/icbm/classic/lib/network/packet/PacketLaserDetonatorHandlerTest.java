package icbm.classic.lib.network.packet;

import icbm.classic.content.items.ItemLaserDetonator;
import icbm.classic.lib.radio.RadioRegistry;
import icbm.classic.lib.radio.messages.TriggerActionTargetMessage;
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
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.DimensionType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

@Tag("unit")
@DisplayName("PacketLaserDetonator server handler")
class PacketLaserDetonatorHandlerTest {

    private static final Vec3d EYE = new Vec3d(0, 64, 0);
    private static final String HELD_CHANNEL = "held-channel";

    private ServerPlayerEntity player;
    private World world;
    private ItemLaserDetonator detonator;
    private MockedStatic<RadioRegistry> radio;
    private int dimId;

    @BeforeAll
    static void initializeRegistries() {
        Bootstrap.register();
    }

    @BeforeEach
    void setUp() {
        world = Mockito.mock(World.class);
        player = Mockito.mock(ServerPlayerEntity.class);
        player.world = world;
        detonator = Mockito.mock(ItemLaserDetonator.class);
        radio = Mockito.mockStatic(RadioRegistry.class);

        final Dimension dimension = Mockito.mock(Dimension.class);
        when(dimension.getType()).thenReturn(DimensionType.OVERWORLD);
        when(world.getDimension()).thenReturn(dimension);
        dimId = DimensionType.OVERWORLD.getId();

        when(player.getEyePosition(1.0F)).thenReturn(EYE);
        when(player.getBoundingBox()).thenReturn(new AxisAlignedBB(-0.3, 63, -0.3, 0.3, 64.8, 0.3));
        // RayTraceContext builds an entity selection context that reads the main hand item
        when(player.getHeldItemMainhand()).thenReturn(ItemStack.EMPTY);
        when(world.isBlockLoaded(any(BlockPos.class))).thenReturn(true);
        when(detonator.getRadioChannel(any(ItemStack.class))).thenReturn(HELD_CHANNEL);
        holding(Hand.MAIN_HAND, detonator);
    }

    @AfterEach
    void tearDown() {
        radio.close();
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

    private PacketLaserDetonator packet(Vec3d target) {
        return new PacketLaserDetonator(dimId, target, Hand.MAIN_HAND, HELD_CHANNEL);
    }

    private void verifyBroadcast(String channel, Vec3d target) {
        radio.verify(() -> RadioRegistry.popMessage(eq(world), any(), eq(new TriggerActionTargetMessage(channel, target))));
    }

    private void verifyNothingBroadcast() {
        radio.verify(() -> RadioRegistry.popMessage(any(), any(), any()), never());
    }

    @Nested
    @DisplayName("when the request is legitimate")
    class LegitimateRequest {

        @Test
        @DisplayName("broadcasts the target for a visible position in range")
        void broadcastsVisibleTargetInRange() {
            // Arrange
            final Vec3d target = new Vec3d(100, 64, 0);
            rayTraceHitsBlockAt(target);

            // Act
            packet(target).handleServerSide(player);

            // Assert
            verifyBroadcast(HELD_CHANNEL, target);
        }

        @Test
        @DisplayName("broadcasts the target when the detonator is in the off hand")
        void broadcastsForOffHand() {
            // Arrange
            holding(Hand.MAIN_HAND, Mockito.mock(Item.class));
            holding(Hand.OFF_HAND, detonator);
            final Vec3d target = new Vec3d(0, 64, 30);
            rayTraceHitsBlockAt(target);

            // Act
            new PacketLaserDetonator(dimId, target, Hand.OFF_HAND, HELD_CHANNEL).handleServerSide(player);

            // Assert
            verifyBroadcast(HELD_CHANNEL, target);
        }

        @Test
        @DisplayName("broadcasts the target exactly at maximum range")
        void broadcastsAtMaximumRange() {
            // Arrange
            final Vec3d target = new Vec3d(ItemLaserDetonator.RANGE, 64, 0);
            rayTraceHitsBlockAt(target);

            // Act
            packet(target).handleServerSide(player);

            // Assert
            verifyBroadcast(HELD_CHANNEL, target);
        }
    }

    @Nested
    @DisplayName("when the player context is wrong")
    class WrongContext {

        @Test
        @DisplayName("ignores the packet when the requested hand holds another item")
        void ignoresWhenRequestedHandHoldsOtherItem() {
            // Arrange
            holding(Hand.OFF_HAND, Mockito.mock(Item.class));
            final Vec3d target = new Vec3d(10, 64, 0);
            rayTraceHitsBlockAt(target);

            // Act
            new PacketLaserDetonator(dimId, target, Hand.OFF_HAND, HELD_CHANNEL).handleServerSide(player);

            // Assert
            verifyNothingBroadcast();
        }

        @Test
        @DisplayName("ignores the packet when the dimension does not match the player")
        void ignoresWhenDimensionDiffers() {
            // Arrange
            final Vec3d target = new Vec3d(10, 64, 0);
            rayTraceHitsBlockAt(target);

            // Act
            new PacketLaserDetonator(dimId + 1, target, Hand.MAIN_HAND, HELD_CHANNEL).handleServerSide(player);

            // Assert
            verifyNothingBroadcast();
        }
    }

    @Nested
    @DisplayName("when the requested target is not trustworthy")
    class UntrustedTarget {

        @Test
        @DisplayName("rejects a target far beyond maximum range")
        void rejectsTargetBeyondMaximumRange() {
            // Arrange - client lies about reaching 5000 blocks away
            final Vec3d target = new Vec3d(5000, 64, 0);
            rayTraceHitsBlockAt(target);

            // Act
            packet(target).handleServerSide(player);

            // Assert
            verifyNothingBroadcast();
        }

        @Test
        @DisplayName("rejects a target just past maximum range")
        void rejectsTargetJustPastMaximumRange() {
            // Arrange
            final Vec3d target = new Vec3d(ItemLaserDetonator.RANGE + 5, 64, 0);
            rayTraceHitsBlockAt(target);

            // Act
            packet(target).handleServerSide(player);

            // Assert
            verifyNothingBroadcast();
        }

        @Test
        @DisplayName("rejects a target in an unloaded chunk")
        void rejectsTargetInUnloadedChunk() {
            // Arrange
            final Vec3d target = new Vec3d(50, 64, 0);
            rayTraceHitsBlockAt(target);
            when(world.isBlockLoaded(any(BlockPos.class))).thenReturn(false);

            // Act
            packet(target).handleServerSide(player);

            // Assert
            verifyNothingBroadcast();
        }

        @Test
        @DisplayName("rejects a target floating in the air with no block along the line of sight")
        void rejectsTargetWithNoBlockOnLineOfSight() {
            // Arrange
            rayTraceMisses();

            // Act
            packet(new Vec3d(50, 64, 0)).handleServerSide(player);

            // Assert
            verifyNothingBroadcast();
        }

        @Test
        @DisplayName("rejects a target hidden behind a nearer block")
        void rejectsTargetBehindNearerBlock() {
            // Arrange - wall at x=5 blocks the claimed target at x=50
            rayTraceHitsBlockAt(new Vec3d(5, 64, 0));

            // Act
            packet(new Vec3d(50, 64, 0)).handleServerSide(player);

            // Assert
            verifyNothingBroadcast();
        }

        @ParameterizedTest(name = "rejects non-finite coordinate {0}")
        @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
        @DisplayName("rejects non-finite coordinates")
        void rejectsNonFiniteCoordinates(double value) {
            // Arrange
            rayTraceHitsBlockAt(new Vec3d(50, 64, 0));

            // Act
            packet(new Vec3d(value, 64, 0)).handleServerSide(player);

            // Assert
            verifyNothingBroadcast();
        }
    }

    @Nested
    @DisplayName("when the packet is malformed")
    class MalformedPacket {

        @Test
        @DisplayName("ignores a packet without a target instead of throwing")
        void ignoresNullTarget() {
            // Arrange
            rayTraceHitsBlockAt(new Vec3d(50, 64, 0));

            // Act + Assert
            assertDoesNotThrow(() -> packet(null).handleServerSide(player));
            verifyNothingBroadcast();
        }

        @Test
        @DisplayName("ignores a packet without a hand instead of throwing")
        void ignoresNullHand() {
            // Arrange
            final Vec3d target = new Vec3d(50, 64, 0);
            rayTraceHitsBlockAt(target);

            // Act + Assert
            assertDoesNotThrow(() -> new PacketLaserDetonator(dimId, target, null, HELD_CHANNEL).handleServerSide(player));
            verifyNothingBroadcast();
        }
    }

    @Nested
    @DisplayName("when choosing the radio channel")
    class RadioChannel {

        @Test
        @DisplayName("uses the channel tuned on the held item, not the one in the packet")
        void usesChannelFromHeldItem() {
            // Arrange - modified client names a channel the player never tuned to
            final Vec3d target = new Vec3d(50, 64, 0);
            rayTraceHitsBlockAt(target);

            // Act
            new PacketLaserDetonator(dimId, target, Hand.MAIN_HAND, "someone-elses-channel").handleServerSide(player);

            // Assert
            verifyBroadcast(HELD_CHANNEL, target);
        }

        @Test
        @DisplayName("does not need a channel in the packet")
        void ignoresMissingPacketChannel() {
            // Arrange
            final Vec3d target = new Vec3d(50, 64, 0);
            rayTraceHitsBlockAt(target);

            // Act + Assert
            assertDoesNotThrow(() -> new PacketLaserDetonator(dimId, target, Hand.MAIN_HAND, null).handleServerSide(player));
            verifyBroadcast(HELD_CHANNEL, target);
        }
    }
}
