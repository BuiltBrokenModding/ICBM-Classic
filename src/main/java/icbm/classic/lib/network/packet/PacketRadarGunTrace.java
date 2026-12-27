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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PacketRadarGunTrace {

    /** Extra distance allowed for client/server position drift */
    private static final double RANGE_TOLERANCE = 2.0;
    /** How far the server trace may land from the claimed hit and still count as the same point */
    private static final double HIT_TOLERANCE = 1.0;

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
        if (stack.getItem() instanceof ItemRadarGun && isValidTarget(player)) {
            ((ItemRadarGun) stack.getItem()).onGpsData(hit, player, stack);
        }
    }

    /**
     * Re-checks the client supplied hit position, the client is never trusted to have traced it honestly.
     */
    private boolean isValidTarget(ServerPlayerEntity player) {
        if (!isFinite(hit.x) || !isFinite(hit.y) || !isFinite(hit.z)) {
            return false;
        }

        final Vec3d eye = player.getEyePosition(1.0F);
        final double distance = eye.distanceTo(hit);
        if (distance > ItemRadarGun.MAX_RANGE + RANGE_TOLERANCE) {
            return false;
        }

        final World world = player.world;
        if (!world.isBlockLoaded(new BlockPos(hit))) {
            return false;
        }

        // Trace slightly past the claimed point so a hit exactly on a block surface is not lost to rounding
        final Vec3d end = distance > 0 ? hit.add(hit.subtract(eye).scale(1.0 / distance)) : hit;
        final BlockRayTraceResult result = world.rayTraceBlocks(new RayTraceContext(
            eye, end,
            RayTraceContext.BlockMode.OUTLINE,
            RayTraceContext.FluidMode.NONE,
            player
        ));
        return result != null
            && result.getType() == RayTraceResult.Type.BLOCK
            && result.getHitVec().distanceTo(hit) <= HIT_TOLERANCE;
    }

    private static boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }
}