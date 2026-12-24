package icbm.classic.lib.network.packet;

import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PacketLaserDetonatorTest {

    @Test
    void encodeAndDecodePreservesDimensionTargetHandAndRadioChannel() {
        final PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());
        final PacketLaserDetonator packet = new PacketLaserDetonator(
            -1, new Vec3d(12.25, 70.5, -31.75), Hand.OFF_HAND, "legacy-channel-7"
        );

        packet.encode(buffer);

        assertEquals(packet, PacketLaserDetonator.decode(buffer));
    }
}