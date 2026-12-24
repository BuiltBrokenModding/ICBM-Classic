package icbm.classic.content.entity;

import icbm.classic.api.actions.IActionData;
import icbm.classic.api.actions.cause.IActionCause;
import icbm.classic.api.actions.status.ActionStatusTypes;
import icbm.classic.api.actions.status.IActionStatus;
import icbm.classic.content.missile.logic.source.cause.EntityCause;
import icbm.classic.lib.actions.PotentialAction;
import icbm.classic.lib.projectile.EntityProjectile;
import icbm.classic.lib.projectile.InGroundData;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.IPacket;
import net.minecraft.profiler.Profiler;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.world.World;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.DimensionType;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.network.NetworkHooks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EntityGrenadeTest {

    @BeforeAll
    static void initializeRegistries() {
        Bootstrap.register();
    }

    @Test
    void createsForgeSpawnPacketForEntity() {
        final EntityGrenade grenade = createGrenade(createWorld(false), new ItemStack(Items.TNT));
        final IPacket<?> packet = mock(IPacket.class);

        try (MockedStatic<NetworkHooks> networkHooks = mockStatic(NetworkHooks.class)) {
            networkHooks.when(() -> NetworkHooks.getEntitySpawningPacket(grenade)).thenReturn(packet);

            assertSame(packet, grenade.createSpawnPacket());

            networkHooks.verify(() -> NetworkHooks.getEntitySpawningPacket(grenade));
        }
    }

    @Test
    void exposesConfiguredRenderStackAndCanReplaceIt() {
        final ItemStack initialStack = new ItemStack(Items.TNT);
        final ItemStack replacementStack = new ItemStack(Items.GUNPOWDER);
        final EntityGrenade grenade = createGrenade(createWorld(false), initialStack);

        assertSame(initialStack, grenade.renderItemStack());

        grenade.setRenderItemStack(replacementStack);

        assertSame(replacementStack, grenade.renderItemStack());
    }

    @Test
    void returnsEmptyRenderStackWhenOptionalIsInvalidated() throws ReflectiveOperationException {
        final EntityGrenade grenade = createGrenade(createWorld(false), new ItemStack(Items.TNT));
        getLazyOptional(grenade).invalidate();

        assertSame(ItemStack.EMPTY, grenade.renderItemStack());
    }

    @Test
    void waitsForFuseBeforeTriggeringExplosion() throws ReflectiveOperationException {
        final World world = createWorld(false);
        final EntityGrenade grenade = spy(createGrenade(world, new ItemStack(Items.TNT)));
        final PotentialAction explodeAction = mock(PotentialAction.class);
        setExplodeAction(grenade, explodeAction);
        prepareInGroundTick(grenade, world, 99);

        grenade.tick();

        verify(explodeAction, never()).doAction(any(), anyDouble(), anyDouble(), anyDouble(), any());
    }

    @Test
    void explodesAtFusedPositionAndRemovesGrenade() throws ReflectiveOperationException {
        final World world = createWorld(false);
        final EntityGrenade grenade = spy(createGrenade(world, new ItemStack(Items.TNT)));
        final PotentialAction explodeAction = mock(PotentialAction.class);
        final IActionStatus status = mock(IActionStatus.class);
        setExplodeAction(grenade, explodeAction);
        prepareInGroundTick(grenade, world, 101);
        grenade.setPosition(4.5D, 5.25D, -6.5D);
        when(explodeAction.doAction(eq(world), eq(4.5D), eq(5.25D + 0.3F), eq(-6.5D), any(EntityCause.class))).thenReturn(status);
        when(status.isType(ActionStatusTypes.GREEN)).thenReturn(true);

        grenade.tick();

        final ArgumentCaptor<EntityCause> causeCaptor = ArgumentCaptor.forClass(EntityCause.class);
        verify(explodeAction).doAction(eq(world), eq(4.5D), eq(5.25D + 0.3F), eq(-6.5D), causeCaptor.capture());
        assertSame(grenade, causeCaptor.getValue().getEntity());
        verify(grenade).remove();
        verify(world, never()).addEntity(any(Entity.class));
    }

    @Test
    void dropsConfiguredStackWhenExplosionActionFails() throws ReflectiveOperationException {
        final World world = createWorld(false);
        final ItemStack renderStack = new ItemStack(Items.TNT);
        final EntityGrenade grenade = spy(createGrenade(world, renderStack));
        final PotentialAction explodeAction = mock(PotentialAction.class);
        final IActionStatus status = mock(IActionStatus.class);
        setExplodeAction(grenade, explodeAction);
        prepareInGroundTick(grenade, world, 101);
        when(explodeAction.doAction(any(), anyDouble(), anyDouble(), anyDouble(), any(IActionCause.class))).thenReturn(status);
        when(status.isType(ActionStatusTypes.GREEN)).thenReturn(false);

        grenade.tick();

        final ArgumentCaptor<Entity> droppedEntity = ArgumentCaptor.forClass(Entity.class);
        verify(world).addEntity(droppedEntity.capture());
        assertTrue(droppedEntity.getValue() instanceof ItemEntity);
        assertSame(renderStack, ((ItemEntity) droppedEntity.getValue()).getItem());
        verify(grenade).remove();
    }

    @Test
    void doesNotTriggerFuseActionOnClient() throws ReflectiveOperationException {
        final World world = createWorld(true);
        final EntityGrenade grenade = spy(createGrenade(world, new ItemStack(Items.TNT)));
        final PotentialAction explodeAction = mock(PotentialAction.class);
        setExplodeAction(grenade, explodeAction);
        prepareInGroundTick(grenade, world, 101);

        grenade.tick();

        verify(explodeAction, never()).doAction(any(), anyDouble(), anyDouble(), anyDouble(), any());
        verify(grenade, never()).remove();
    }

    @Test
    void impactDoesNotTriggerExplosionOrRemoveGrenade() throws ReflectiveOperationException {
        final EntityGrenade grenade = createGrenade(createWorld(false), new ItemStack(Items.TNT));
        final Method onImpact = EntityGrenade.class.getDeclaredMethod("onImpact", RayTraceResult.class);
        onImpact.setAccessible(true);

        onImpact.invoke(grenade, mock(RayTraceResult.class));

        assertTrue(grenade.isAlive());
    }

    @SuppressWarnings("unchecked")
    private static EntityType<EntityGrenade> entityType() {
        return (EntityType<EntityGrenade>) (EntityType<?>) EntityType.TNT;
    }

    private static EntityGrenade createGrenade(World world, ItemStack renderStack) {
        initializeWorldDimension(world);
        return new EntityGrenade(entityType(), world, mock(IActionData.class), () -> renderStack);
    }

    private static World createWorld(boolean remote) {
        final World world = mock(World.class);
        try {
            final Field remoteField = World.class.getDeclaredField("isRemote");
            remoteField.setAccessible(true);
            remoteField.setBoolean(world, remote);
            when(world.getProfiler()).thenReturn(mock(Profiler.class));
        }
        catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        initializeWorldDimension(world);
        return world;
    }

    private static void initializeWorldDimension(World world) {
        try {
            final Field dimensionField = World.class.getDeclaredField("dimension");
            dimensionField.setAccessible(true);
            final Dimension dimension = mock(Dimension.class);
            when(dimension.getType()).thenReturn(DimensionType.OVERWORLD);
            dimensionField.set(world, dimension);
        }
        catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void prepareInGroundTick(EntityGrenade grenade, World world, int ticksExisted) throws ReflectiveOperationException {
        final BlockPos position = new BlockPos(0, 0, 0);
        final BlockState state = Blocks.STONE.getDefaultState();
        when(world.getBlockState(position)).thenReturn(state);
        final Field inGroundDataField = EntityProjectile.class.getDeclaredField("inGroundData");
        inGroundDataField.setAccessible(true);
        inGroundDataField.set(grenade, new InGroundData(position, Direction.UP, state));
        final Field ticksExistedField = net.minecraft.entity.Entity.class.getDeclaredField("ticksExisted");
        ticksExistedField.setAccessible(true);
        ticksExistedField.setInt(grenade, ticksExisted);
    }

    private static void setExplodeAction(EntityGrenade grenade, PotentialAction explodeAction) throws ReflectiveOperationException {
        final Field explodeActionField = EntityGrenade.class.getDeclaredField("explodeAction");
        explodeActionField.setAccessible(true);
        explodeActionField.set(grenade, explodeAction);
    }

    @SuppressWarnings("unchecked")
    private static LazyOptional<ItemStack> getLazyOptional(EntityGrenade grenade) throws ReflectiveOperationException {
        final Field field = EntityGrenade.class.getDeclaredField("itemstack");
        field.setAccessible(true);
        return (LazyOptional<ItemStack>) field.get(grenade);
    }
}