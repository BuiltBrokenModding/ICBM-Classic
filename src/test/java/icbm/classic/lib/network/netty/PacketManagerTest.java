package icbm.classic.lib.network.netty;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PacketManagerTest {

    @Test
    void dispatchesClientHandlerOnQueuedWorkAndHandlesPacket() {
        final AtomicBoolean clientHandled = new AtomicBoolean();
        final AtomicBoolean serverHandled = new AtomicBoolean();
        final AtomicBoolean packetHandled = new AtomicBoolean();
        final List<Runnable> queuedWork = new ArrayList<>();

        PacketDispatcher.dispatch(NetworkDirection.PLAY_TO_CLIENT, null, queuedWork::add, () -> packetHandled.set(true),
            () -> clientHandled.set(true), player -> serverHandled.set(true));

        assertFalse(clientHandled.get());
        assertFalse(serverHandled.get());
        assertTrue(packetHandled.get());
        assertEquals(1, queuedWork.size());
        queuedWork.get(0).run();
        assertTrue(clientHandled.get());
    }

    @Test
    void dispatchesServerHandlerWithCapturedSenderAndHandlesPacket() {
        final ServerPlayerEntity sender = Mockito.mock(ServerPlayerEntity.class);
        final AtomicBoolean clientHandled = new AtomicBoolean();
        final AtomicBoolean serverHandled = new AtomicBoolean();
        final AtomicBoolean packetHandled = new AtomicBoolean();
        final AtomicInteger senderRequests = new AtomicInteger();
        final List<Runnable> queuedWork = new ArrayList<>();

        PacketDispatcher.dispatch(NetworkDirection.PLAY_TO_SERVER, sender, queuedWork::add, () -> packetHandled.set(true),
            () -> clientHandled.set(true), player -> {
            senderRequests.incrementAndGet();
            serverHandled.set(player == sender);
        });

        assertFalse(clientHandled.get());
        assertFalse(serverHandled.get());
        assertTrue(packetHandled.get());
        assertEquals(1, queuedWork.size());
        queuedWork.get(0).run();
        assertTrue(serverHandled.get());
        assertEquals(1, senderRequests.get());
    }

    @Test
    void handlesServerPacketWithoutSender() {
        final NetworkEvent.Context context = Mockito.mock(NetworkEvent.Context.class);
        when(context.getDirection()).thenReturn(NetworkDirection.PLAY_TO_SERVER);
        final AtomicBoolean serverHandled = new AtomicBoolean();
        final AtomicInteger contextRequests = new AtomicInteger();

        PacketDispatcher.handle(() -> {
            contextRequests.incrementAndGet();
            return context;
        }, null, player -> serverHandled.set(true));

        assertFalse(serverHandled.get());
        assertEquals(1, contextRequests.get());
        verify(context, never()).enqueueWork(any(Runnable.class));
        verify(context).setPacketHandled(true);
    }
}