package icbm.classic.content.entity;

import icbm.classic.api.actions.IActionData;
import icbm.classic.content.missile.logic.source.cause.EntityCause;
import icbm.classic.lib.actions.PotentialAction;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.IPacket;
import net.minecraft.util.DamageSource;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EntityBombCartTest {

    @BeforeAll
    static void initializeRegistries() {
        Bootstrap.register();
    }

    @Test
    void createsForgeSpawnPacketForEntity() {
        final EntityBombCart cart = createCart(createWorld(), new ItemStack(Items.TNT_MINECART));
        final IPacket<?> packet = mock(IPacket.class);

        try (MockedStatic<NetworkHooks> networkHooks = mockStatic(NetworkHooks.class)) {
            networkHooks.when(() -> NetworkHooks.getEntitySpawningPacket(cart)).thenReturn(packet);

            assertSame(packet, cart.createSpawnPacket());

            networkHooks.verify(() -> NetworkHooks.getEntitySpawningPacket(cart));
        }
    }

    @Test
    void exposesConfiguredCartItemAndMimicBlock() {
        final ItemStack cartStack = new ItemStack(Items.TNT_MINECART);
        final BlockState mimicBlock = Blocks.OBSIDIAN.getDefaultState();
        final EntityBombCart cart = new EntityBombCart(entityType(), createWorld(), mock(IActionData.class),
            () -> mimicBlock, () -> cartStack);

        assertSame(cartStack, cart.getCartItem());
        assertSame(mimicBlock, cart.getDefaultDisplayTile());
    }

    @Test
    void returnsEmptyStackWhenCartItemOptionalIsInvalidated() throws ReflectiveOperationException {
        final EntityBombCart cart = createCart(createWorld(), new ItemStack(Items.TNT_MINECART));
        getLazyOptional(cart, "cartStack").invalidate();

        assertSame(ItemStack.EMPTY, cart.getCartItem());
    }

    @Test
    void requiresMimicBlockOptionalToRemainAvailable() throws ReflectiveOperationException {
        final EntityBombCart cart = createCart(createWorld(), new ItemStack(Items.TNT_MINECART));
        getLazyOptional(cart, "mimicBlock").invalidate();

        assertThrows(IllegalStateException.class, cart::getDefaultDisplayTile);
    }

    @Test
    void explodesAtEntityPositionWithEntityCauseAndRemovesCart() throws ReflectiveOperationException {
        final World world = mock(World.class);
        final EntityBombCart cart = spy(createCart(world, new ItemStack(Items.TNT_MINECART)));
        final PotentialAction explodeAction = mock(PotentialAction.class);
        final Field explodeActionField = EntityBombCart.class.getDeclaredField("explodeAction");
        explodeActionField.setAccessible(true);
        explodeActionField.set(cart, explodeAction);
        cart.setPosition(4.5D, 5.25D, -6.5D);

        cart.explodeCart(1.0D);

        final ArgumentCaptor<EntityCause> causeCaptor = ArgumentCaptor.forClass(EntityCause.class);
        verify(explodeAction).doAction(eq(world), eq(4.5D), eq(5.25D), eq(-6.5D), causeCaptor.capture());
        assertSame(cart, causeCaptor.getValue().getEntity());
        verify(cart).remove();
    }

    @Test
    void fireDamageTriggersExplosionInsteadOfDroppingCart() {
        final World world = mock(World.class);
        final EntityBombCart cart = createExplodingSpy(world);
        final DamageSource damageSource = mock(DamageSource.class);
        when(damageSource.isFireDamage()).thenReturn(true);

        cart.killMinecart(damageSource);

        verify(cart).explodeCart(0.0D);
        verify(cart, never()).entityDropItem(any(ItemStack.class), anyFloat());
    }

    @Test
    void explosionDamageTriggersExplosion() {
        final World world = mock(World.class);
        final EntityBombCart cart = createExplodingSpy(world);
        final DamageSource damageSource = mock(DamageSource.class);
        when(damageSource.isExplosion()).thenReturn(true);

        cart.killMinecart(damageSource);

        verify(cart).explodeCart(0.0D);
        verify(cart, never()).entityDropItem(any(ItemStack.class), anyFloat());
    }

    @Test
    void sufficientHorizontalVelocityTriggersExplosion() {
        final World world = mock(World.class);
        final EntityBombCart cart = createExplodingSpy(world);
        cart.setMotion(0.1D, 0.0D, 0.0D);

        cart.killMinecart(mock(DamageSource.class));

        verify(cart).explodeCart(0.010000000000000002D);
        verify(cart, never()).entityDropItem(any(ItemStack.class), anyFloat());
    }

    @Test
    void lowVelocityDamageDropsConfiguredCartItem() {
        final World world = mock(World.class);
        final ItemStack cartStack = new ItemStack(Items.TNT_MINECART);
        final EntityBombCart cart = spy(createCart(world, cartStack));
        doReturn(mock(ItemEntity.class)).when(cart).entityDropItem(cartStack, 0.0F);

        cart.killMinecart(mock(DamageSource.class));

        verify(cart).entityDropItem(cartStack, 0.0F);
        verify(cart, never()).explodeCart(anyDouble());
    }

    @Test
    void ignoresMinecartDamageOnClient() throws ReflectiveOperationException {
        final World world = mock(World.class);
        setWorldRemote(world, true);
        final EntityBombCart cart = createExplodingSpy(world);

        cart.killMinecart(mock(DamageSource.class));

        verify(cart, never()).remove();
        verify(cart, never()).explodeCart(anyDouble());
        verify(cart, never()).entityDropItem(any(ItemStack.class), anyFloat());
    }

    @Test
    void replacesTntItemDropWithConfiguredCartItem() {
        final EntityBombCart cart = createCart(mock(World.class), new ItemStack(Items.TNT_MINECART));

        final ItemEntity droppedItem = cart.entityDropItem(new ItemStack(Items.TNT), 0.0F);

        assertEquals(Items.TNT_MINECART, droppedItem.getItem().getItem());
    }

    @Test
    void keepsNonTntItemDropUnchanged() {
        final EntityBombCart cart = createCart(mock(World.class), new ItemStack(Items.TNT_MINECART));

        final ItemEntity droppedItem = cart.entityDropItem(new ItemStack(Items.STONE), 0.0F);

        assertEquals(Items.STONE, droppedItem.getItem().getItem());
    }

    private static EntityBombCart createExplodingSpy(World world) {
        final EntityBombCart cart = spy(createCart(world, new ItemStack(Items.TNT_MINECART)));
        doNothing().when(cart).explodeCart(anyDouble());
        return cart;
    }

    @SuppressWarnings("unchecked")
    private static EntityType<EntityBombCart> entityType() {
        return (EntityType<EntityBombCart>) (EntityType<?>) EntityType.TNT_MINECART;
    }

    private static EntityBombCart createCart(World world, ItemStack cartStack) {
        initializeWorldDimension(world);
        return new EntityBombCart(entityType(), world, mock(IActionData.class),
            () -> Blocks.TNT.getDefaultState(), () -> cartStack);
    }

    private static World createWorld() {
        final World world = mock(World.class);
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

    @SuppressWarnings("unchecked")
    private static <T> LazyOptional<T> getLazyOptional(EntityBombCart cart, String fieldName) throws ReflectiveOperationException {
        final Field field = EntityBombCart.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return (LazyOptional<T>) field.get(cart);
    }

    private static void setWorldRemote(World world, boolean remote) throws ReflectiveOperationException {
        final Field remoteField = World.class.getDeclaredField("isRemote");
        remoteField.setAccessible(true);
        remoteField.setBoolean(world, remote);
    }
}