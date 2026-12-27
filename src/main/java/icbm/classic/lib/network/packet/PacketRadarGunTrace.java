package icbm.classic.lib.network.packet;

import icbm.classic.content.items.ItemRadarGun;
import icbm.classic.lib.network.netty.PacketDispatcher;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PacketRadarGunTrace {


    private Hand hand;
    private Vec3d hit;

    public void encode(PacketBuffer buffer) {
        buffer.writeEnumValue(hand);
        buffer.writeDouble(hit.x);
        buffer.writeDouble(hit.y);
        buffer.writeDouble(hit.z);
    }

    public static PacketRadarGunTrace decode(PacketBuffer buffer) {
        return new PacketRadarGunTrace(
            buffer.readEnumValue(Hand.class),
            new Vec3d(buffer.readDouble(), buffer.readDouble(), buffer.readDouble())
        );
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        PacketDispatcher.handle(contextSupplier, null, this::handleServerSide);
    }

    void handleServerSide(ServerPlayerEntity player) {
        if (hand == null || hit == null) {
            return;
        }

        final ItemStack stack = player.getHeldItem(hand);
        if (stack.getItem() instanceof ItemRadarGun && LaserTargetValidator.isValidTarget(player, hit, ItemRadarGun.MAX_RANGE)) {
            ((ItemRadarGun) stack.getItem()).onGpsData(hit, player, stack);
        }
    }
}