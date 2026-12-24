package icbm.classic.lib.network.packet;

import icbm.classic.ICBMClassic;
import icbm.classic.lib.network.netty.PacketDispatcher;
import icbm.classic.lib.network.netty.PacketManager;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PacketSpawnBlockExplosion {

    private int dimensionId;
    private double sourceX;
    private double sourceY;
    private double sourceZ;
    private double blastScale;
    private List<BlockPos> blockPositions;

    public void encode(PacketBuffer buffer) {
        buffer.writeInt(dimensionId);
        buffer.writeDouble(sourceX);
        buffer.writeDouble(sourceY);
        buffer.writeDouble(sourceZ);
        buffer.writeDouble(blastScale);
        buffer.writeInt(blockPositions.size());
        for (BlockPos blockPos : blockPositions) {
            buffer.writeInt(blockPos.getX());
            buffer.writeInt(blockPos.getY());
            buffer.writeInt(blockPos.getZ());
        }
    }

    public static PacketSpawnBlockExplosion decode(PacketBuffer buffer) {
        final int dimensionId = buffer.readInt();
        final double sourceX = buffer.readDouble();
        final double sourceY = buffer.readDouble();
        final double sourceZ = buffer.readDouble();
        final double blastScale = buffer.readDouble();
        final int count = buffer.readInt();
        if (count < 0 || count > buffer.readableBytes() / 12) {
            throw new IllegalArgumentException("Invalid block position count: " + count);
        }

        final List<BlockPos> blockPositions = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            blockPositions.add(new BlockPos(buffer.readInt(), buffer.readInt(), buffer.readInt()));
        }
        return new PacketSpawnBlockExplosion(dimensionId, sourceX, sourceY, sourceZ, blastScale, blockPositions);
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        PacketDispatcher.handle(contextSupplier, () -> {
            final World world = Minecraft.getInstance().world;
            if (world != null && world.dimension.getType().getId() == dimensionId) {
                for (BlockPos blockPos : blockPositions) {
                    ICBMClassic.proxy.spawnExplosionParticles(world, sourceX, sourceY, sourceZ, blastScale, blockPos);
                }
            }
        }, null);
    }

    public static void sendToAllClients(World world, double sourceX, double sourceY, double sourceZ, double blastScale, List<BlockPos> blockPositions) {
        if (world != null && blockPositions != null && !blockPositions.isEmpty()) {
            final int dimensionId = world.dimension.getType().getId();
            final PacketSpawnBlockExplosion packet = new PacketSpawnBlockExplosion(dimensionId, sourceX, sourceY, sourceZ, blastScale, new ArrayList<>(blockPositions));
            PacketManager.sendToAllAround(packet, world, sourceX, sourceY, sourceZ, 256 + blastScale);
        }
    }
}
