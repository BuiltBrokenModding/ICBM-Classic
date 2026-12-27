package icbm.classic.lib.network.packet;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Re-checks a client supplied laser target on the server, the client is never trusted to have traced it honestly.
 */
final class LaserTargetValidator {

    /** Extra distance allowed for client/server position drift */
    static final double RANGE_TOLERANCE = 2.0;
    /** How far the server trace may land from the claimed hit and still count as the same point */
    static final double HIT_TOLERANCE = 1.0;

    private LaserTargetValidator() {
    }

    /**
     * @param player  firing the laser
     * @param target  claimed block hit position
     * @param maxRange of the laser item
     * @return true if the player could have hit the target with a laser of the given range
     */
    static boolean isValidTarget(ServerPlayerEntity player, Vec3d target, double maxRange) {
        if (target == null || !isFinite(target.x) || !isFinite(target.y) || !isFinite(target.z)) {
            return false;
        }

        final Vec3d eye = player.getEyePosition(1.0F);
        final double distance = eye.distanceTo(target);
        if (distance > maxRange + RANGE_TOLERANCE) {
            return false;
        }

        final World world = player.world;
        if (!world.isBlockLoaded(new BlockPos(target))) {
            return false;
        }

        // Trace slightly past the claimed point so a hit exactly on a block surface is not lost to rounding
        final Vec3d end = distance > 0 ? target.add(target.subtract(eye).scale(1.0 / distance)) : target;
        final BlockRayTraceResult result = world.rayTraceBlocks(new RayTraceContext(
            eye, end,
            RayTraceContext.BlockMode.OUTLINE,
            RayTraceContext.FluidMode.NONE,
            player
        ));
        return result != null
            && result.getType() == RayTraceResult.Type.BLOCK
            && result.getHitVec().distanceTo(target) <= HIT_TOLERANCE;
    }

    private static boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }
}
