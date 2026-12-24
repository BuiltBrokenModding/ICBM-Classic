package icbm.classic.lib.network.netty;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class PacketDispatcher {

    private static final Logger LOGGER = LogManager.getLogger();

    private PacketDispatcher() {
    }

    public static void handle(Supplier<NetworkEvent.Context> contextSupplier, Runnable clientHandler, Consumer<ServerPlayerEntity> serverHandler) {
        final NetworkEvent.Context context = contextSupplier.get();
        final NetworkDirection direction = context.getDirection();
        final ServerPlayerEntity sender = direction == NetworkDirection.PLAY_TO_SERVER ? context.getSender() : null;
        dispatch(direction, sender, context::enqueueWork, () -> context.setPacketHandled(true), clientHandler, serverHandler);
    }

    static void dispatch(NetworkDirection direction, ServerPlayerEntity sender, Consumer<Runnable> enqueueWork, Runnable markHandled, Runnable clientHandler, Consumer<ServerPlayerEntity> serverHandler) {
        switch (direction) {
            case PLAY_TO_CLIENT:
                if (clientHandler != null) {
                    enqueueWork.accept(clientHandler);
                }
                markHandled.run();
                break;
            case PLAY_TO_SERVER:
                if (sender != null) {
                    if (serverHandler != null) {
                        enqueueWork.accept(() -> serverHandler.accept(sender));
                    }
                } else {
                    LOGGER.error("Received packet with no sender.");
                }
                markHandled.run();
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + direction);
        }
    }
}