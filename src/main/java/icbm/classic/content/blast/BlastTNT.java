package icbm.classic.content.blast;

import icbm.classic.lib.NBTConstants;
import icbm.classic.lib.network.packet.PacketSpawnBlockExplosion;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootParameters;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.ExplosionEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom version of Minecraft TNT style blast for use
 * in basic explosives.
 */
public class BlastTNT extends Blast
{
    private PushType pushType = PushType.NO_PUSH;
    /** Do destroy items */
    private boolean destroyItem = false;

    /** Amount of damage to do to an entity */
    @Setter @Accessors(chain = true)
    public float damageToEntities = 10F;

    /** Number of rays (or steps) to use for blast per axis (x, y, z) */
    public int raysPerAxis = 16;

    public BlastTNT()
    {
        super();
    }

    /**
     * Sets push type, defaults to damage entity
     *
     * @param type
     * @return this
     */
    public BlastTNT setPushType(PushType type)
    {
        this.pushType = type;
        return this;
    }

    /**
     * Sets items to be destroyed
     *
     * @return this
     */
    public BlastTNT setDestroyItems()
    {
        this.destroyItem = true;
        return this;
    }

    @Override
    protected void clientRunBlast()
    {

    }

    @Override
    public boolean doExplode(int callCount)
    {
        calculateDamage(); //TODO add listener(s) to control block break and placement

        if (!(this.size < 2.0F)) {
            this.world.addParticle(ParticleTypes.EXPLOSION_EMITTER, this.x, this.y, this.z, 1.0D, 0.0D, 0.0D);
        } else {
            this.world.addParticle(ParticleTypes.EXPLOSION, this.x, this.y, this.z, 1.0D, 0.0D, 0.0D);
        }

        this.getWorld().playSound(null,
            getPosition().x, getPosition().y, getPosition().z,
            SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.BLOCKS,
            4.0F, (1.0F + (getWorld().rand.nextFloat() - getWorld().rand.nextFloat()) * 0.2F) * 0.7F
        );

        //TODO collect entities before applying effects, this way event can override
        if (this.pushType == PushType.NO_PUSH)
        {
            this.doDamageEntities(this.getBlastRadius(), damageToEntities, this.destroyItem);
        }
        else
        {
            this.pushEntities(12, this.getBlastRadius() * 4, this.pushType);
        }

        //Fire event to allow blocking explosion damage
        MinecraftForge.EVENT_BUS.post(new ExplosionEvent.Detonate(world, this, new ArrayList()));

        //Destroy blocks
        doDestroyBlocks(); //TODO add listener(s) to control block break and placement
        return true;
    }

    /**
     * Pre-calculates all blocks to be destroyed
     */
    protected void calculateDamage() //TODO thread
    {
        //TODO fix, alg seems to be making non-semetric shapes in harder blocks.
        //      TnT vanilla will do 3x3
        //      Condensed will do a 2x4 shaft with a few offshoots but doesn't scale correctly
        if (!getWorld().isRemote)
        {
            for (int xs = 0; xs < this.raysPerAxis; ++xs)
            {
                for (int ys = 0; ys < this.raysPerAxis; ++ys)
                {
                    for (int zs = 0; zs < this.raysPerAxis; ++zs)
                    {
                        //Only run on edges of the cube
                        if (xs == 0 || xs == this.raysPerAxis - 1 || ys == 0 || ys == this.raysPerAxis - 1 || zs == 0 || zs == this.raysPerAxis - 1)
                        {
                            //Delta distance
                            double xStep = xs / (this.raysPerAxis - 1.0F) * 2.0F - 1.0F;
                            double yStep = ys / (this.raysPerAxis - 1.0F) * 2.0F - 1.0F;
                            double zStep = zs / (this.raysPerAxis - 1.0F) * 2.0F - 1.0F;

                            //Distance
                            final double diagonalDistance = Math.sqrt(xStep * xStep + yStep * yStep + zStep * zStep);

                            //normalize
                            xStep /= diagonalDistance;
                            yStep /= diagonalDistance;
                            zStep /= diagonalDistance;

                            //Get energy
                            float radialEnergy = this.getBlastRadius() * (0.7F + getWorld().rand.nextFloat() * 0.6F);

                            //Get starting point for ray
                            double x = getPosition().x;
                            double y = getPosition().y;
                            double z = getPosition().z;

                            for (float step = 0.3F; radialEnergy > 0.0F; radialEnergy -= step * 0.75F)
                            {
                                //Convert position to int
                                int xi = MathHelper.floor(x);
                                int yi = MathHelper.floor(y);
                                int zi = MathHelper.floor(z);

                                //Get block
                                BlockPos blockPos = new BlockPos(xi, yi, zi);
                                BlockState blockState = world.getBlockState(blockPos);
                                Block block = blockState.getBlock();

                                //Only act on non-air blocks
                                if (blockState.getMaterial() != Material.AIR)
                                {
                                    //Decrease energy based on resistance
                                    radialEnergy -= (block.getExplosionResistance(blockState, getWorld(), blockPos, this.exploder, this) + 0.3F) * step;

                                    //Track blocks to destroy
                                    if (radialEnergy > 0.0F)
                                    {
                                        if (!getAffectedBlockPositions().contains(blockPos))
                                        {
                                            getAffectedBlockPositions().add(blockPos);
                                        }
                                    }
                                }

                                //Iterate location
                                x += xStep * step;
                                y += yStep * step;
                                z += zStep * step;
                            }
                        }
                    }
                }
            }

        }
    }

    /**
     * Removes the blocks from the world
     */
    protected void doDestroyBlocks() //TODO convert to change action
    {
        if (!getWorld().isRemote)
        {
            final List<BlockPos> destroyedBlocks = new ArrayList<>();
            for (BlockPos blockDestroyedPos : getAffectedBlockPositions()) //TODO convert block positions to block edits to track prev and current blocks
            {
                //Get block
                final BlockState blockState = getWorld().getBlockState(blockDestroyedPos);

                //Only edit block if not air
                if (blockState.getMaterial() != Material.AIR)
                {
                    destroyedBlocks.add(blockDestroyedPos);
                    try
                    {
                        //Do drops
                        if (this.world instanceof ServerWorld && blockState.canDropFromExplosion(this.world, blockDestroyedPos, this)) {
                            TileEntity tileentity = blockState.hasTileEntity() ? this.world.getTileEntity(blockDestroyedPos) : null;
                            LootContext.Builder lootcontext$builder = (new LootContext.Builder((ServerWorld)this.world)).withRandom(this.world.rand)
                                .withParameter(LootParameters.POSITION, blockDestroyedPos)
                                .withParameter(LootParameters.TOOL, ItemStack.EMPTY)
                                .withNullableParameter(LootParameters.BLOCK_ENTITY, tileentity);
                            lootcontext$builder.withParameter(LootParameters.EXPLOSION_RADIUS, this.size);

                            Block.spawnDrops(blockState, lootcontext$builder);
                        }

                        //Break block
                        blockState.getBlock().onBlockExploded(blockState, getWorld(), blockDestroyedPos, this);
                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
                    }
                }
            }
            if (!destroyedBlocks.isEmpty()) {
                PacketSpawnBlockExplosion.sendToAllClients(world, x, y, z, getBlastRadius(), destroyedBlocks);
            }
        }
    }

    public void pushEntities(float radius, float force, PushType type) //TODO convert to delay action
    {
        List<Entity> entities = world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(
            getPosition().x - radius - 1, getPosition().y - radius - 1, getPosition().z - radius - 1,
            getPosition().x + radius + 1, getPosition().y + radius + 1, getPosition().z + radius + 1));

        for (Entity entity : entities)
        {
            double distanceScale = Math.sqrt(entity.getDistanceSq(getPosition().x, getPosition().y, getPosition().z)) / radius;

            if (distanceScale <= 1.0D)
            {
                //Get delta
                double xDifference = entity.posX - getPosition().x;
                double yDifference = entity.posY - getPosition().y;
                double zDifference = entity.posZ - getPosition().z;

                //Get magnitude
                double mag = MathHelper.sqrt(xDifference * xDifference + yDifference * yDifference + zDifference * zDifference);

                //Normalize difference
                xDifference /= mag;
                yDifference /= mag;
                zDifference /= mag;

                if (type == PushType.ATTRACT)
                {
                    double modifier = distanceScale * force * (entity instanceof PlayerEntity ? 0.5 : 1);
                    entity.addVelocity(-xDifference * modifier, -yDifference * modifier, -zDifference * modifier);
                }
                else if (type == PushType.REPEL)
                {
                    double modifier = (1.0D - distanceScale) * force * (entity instanceof PlayerEntity ? 0.5 : 1);
                    entity.addVelocity(xDifference * modifier, yDifference * modifier, zDifference * modifier);
                }
            }
        }
    }

    @Override
    public void load(CompoundNBT nbt)
    {
        super.load(nbt);
        this.pushType = PushType.values()[nbt.getInt(NBTConstants.PUSH_TYPE)];
        this.destroyItem = nbt.getBoolean(NBTConstants.DESTROY_ITEM);
    }

    @Override
    public void save(CompoundNBT nbt)
    {
        super.save(nbt);
        nbt.putInt(NBTConstants.PUSH_TYPE, this.pushType.ordinal());
        nbt.putBoolean(NBTConstants.DESTROY_ITEM, this.destroyItem);
    }

    public static enum PushType
    {
        NO_PUSH, ATTRACT, REPEL;
    }
}
