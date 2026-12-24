package icbm.classic.lib.network.packet;

import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketBuffer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PacketSpawnAirParticleTest {

    @Test
    void encodeAndDecodePreservesParticlePositionVelocityAppearanceAndLifetime() {
        final PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());
        final PacketSpawnAirParticle packet = new PacketSpawnAirParticle(
            12.25, 70.5, -31.75, 0.1, -0.2, 0.3, 0.4f, 0.5f, 0.6f, 1.25f, 80
        );

        packet.encode(buffer);

        assertEquals(packet, PacketSpawnAirParticle.decode(buffer));
    }
}