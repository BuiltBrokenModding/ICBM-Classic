package icbm.classic.lib.network.packet;

import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PacketRadarGunTraceTest {

    @Test
    void encodeAndDecodePreservesHandAndHitPosition() {
        final PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());
        final PacketRadarGunTrace packet = new PacketRadarGunTrace(Hand.OFF_HAND, new Vec3d(12.5, 64.0, -30.25));

        packet.encode(buffer);

        assertEquals(packet, PacketRadarGunTrace.decode(buffer));
    }
}