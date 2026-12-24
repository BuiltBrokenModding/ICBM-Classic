package icbm.classic.lib.network.lambda.item;

import icbm.classic.lib.network.lambda.PacketCodexReg;
import io.netty.buffer.Unpooled;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PacketLambdaPlayerItemTest {

    private static final AtomicInteger decodedCharge = new AtomicInteger();
    private static final PacketCodexPlayerItem CODEX = createCodex();

    @BeforeAll
    static void registerCodex() {
        PacketCodexReg.register(CODEX);
    }

    @Test
    void encodeAndDecodePreservesSlotItemIdentityAndUpdate() {
        final PacketLambdaPlayerItem packet = new PacketLambdaPlayerItem();
        packet.setCodex(CODEX);
        packet.setSlot(12);
        packet.setItemKey(new ResourceLocation("icbm", "radar_gun"));
        packet.setWriters(CODEX.encodeAsWriters(ItemStack.EMPTY));
        final PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());

        packet.encode(buffer);

        final PacketLambdaPlayerItem decoded = PacketLambdaPlayerItem.decode(buffer);
        decoded.getSetters().forEach(setter -> setter.accept(ItemStack.EMPTY));
        assertEquals(12, decoded.getSlot());
        assertEquals(new ResourceLocation("icbm", "radar_gun"), decoded.getItemKey());
        assertEquals(64, decodedCharge.get());
    }

    private static PacketCodexPlayerItem createCodex() {
        final PacketCodexPlayerItem codex = new PacketCodexPlayerItem(
            new ResourceLocation("icbm_test", "packet"),
            new ResourceLocation("icbm_test", "item_data")
        );
        codex.nodeInt(stack -> 64, (stack, charge) -> decodedCharge.set(charge));
        return codex;
    }
}