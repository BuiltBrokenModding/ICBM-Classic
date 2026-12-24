package icbm.classic.lib.network.lambda.tile;

import icbm.classic.lib.network.lambda.PacketCodexReg;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PacketLambdaTileTest {

    private static final PacketCodexTile<TileEntity, Payload> CODEX = createCodex();

    @BeforeAll
    static void registerCodex() {
        PacketCodexReg.register(CODEX);
    }

    @Test
    void encodeAndDecodePreservesTileLocationAndUpdates() {
        final Payload source = new Payload();
        source.setRange(200);
        source.setChannel("legacy-radio-channel");
        final PacketLambdaTile<Payload> packet = new PacketLambdaTile<>();
        packet.setCodex(CODEX);
        packet.setDimensionId(-1);
        packet.setPos(new BlockPos(100, 64, -25));
        packet.setWriters(CODEX.encodeAsWriters(source));
        final PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());

        packet.encode(buffer);

        final PacketLambdaTile<Payload> decoded = PacketLambdaTile.decode(buffer);
        final Payload target = new Payload();
        decoded.getSetters().forEach(setter -> setter.accept(target));
        assertEquals(-1, decoded.getDimensionId());
        assertEquals(new BlockPos(100, 64, -25), decoded.getPos());
        assertEquals(200, target.getRange());
        assertEquals("legacy-radio-channel", target.getChannel());
    }

    private static PacketCodexTile<TileEntity, Payload> createCodex() {
        final PacketCodexTile<TileEntity, Payload> codex = new PacketCodexTile<>(
            new ResourceLocation("icbm_test", "packet"),
            new ResourceLocation("icbm_test", "tile_data"),
            tile -> new Payload()
        );
        codex.nodeInt(Payload::getRange, Payload::setRange);
        codex.nodeString(Payload::getChannel, Payload::setChannel);
        return codex;
    }

    private static class Payload {
        private int range;
        private String channel;

        int getRange() {
            return range;
        }

        void setRange(int range) {
            this.range = range;
        }

        String getChannel() {
            return channel;
        }

        void setChannel(String channel) {
            this.channel = channel;
        }
    }
}