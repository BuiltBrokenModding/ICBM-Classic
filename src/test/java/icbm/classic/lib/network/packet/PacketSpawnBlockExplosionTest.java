package icbm.classic.lib.network.packet;

import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PacketSpawnBlockExplosionTest {

    @Test
    void encodeAndDecodePreservesExplosionAndAllAffectedBlocks() {
        final PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());
        final PacketSpawnBlockExplosion packet = new PacketSpawnBlockExplosion(2, 1.25, 64.5, -12.75, 4.5,
            Arrays.asList(new BlockPos(1, 63, 2), new BlockPos(-4, 70, 8)));

        packet.encode(buffer);

        assertEquals(packet, PacketSpawnBlockExplosion.decode(buffer));
    }

    @Test
    void decodeRejectsBlockCountThatExceedsRemainingPayload() {
        final PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());
        buffer.writeInt(0);
        buffer.writeDouble(0);
        buffer.writeDouble(0);
        buffer.writeDouble(0);
        buffer.writeDouble(1);
        buffer.writeInt(1);

        assertThrows(IllegalArgumentException.class, () -> PacketSpawnBlockExplosion.decode(buffer));
    }

    @Test
    void decodeRejectsNegativeBlockCount() {
        final PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());
        buffer.writeInt(0);
        buffer.writeDouble(0);
        buffer.writeDouble(0);
        buffer.writeDouble(0);
        buffer.writeDouble(1);
        buffer.writeInt(-1);

        assertThrows(IllegalArgumentException.class, () -> PacketSpawnBlockExplosion.decode(buffer));
    }
}