package icbm.classic.content.items;

import icbm.classic.content.entity.EntityGrenade;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.world.World;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ItemGrenadeTest {

    @BeforeAll
    static void initializeRegistries() {
        Bootstrap.register();
    }

    @Test
    void createsGrenadeEntityWithConfiguredTypeAndRenderStack() {
        final World world = mock(World.class);
        final EntityType<EntityGrenade> entityType = mockEntityType();
        final EntityGrenade grenade = mock(EntityGrenade.class);
        final ItemGrenade item = new ItemGrenade(() -> entityType, new Item.Properties());
        final ItemStack stack = new ItemStack(item);
        when(entityType.create(world)).thenReturn(grenade);

        assertSame(grenade, item.createGrenadeEntity(world, stack));

        verify(entityType).create(world);
        verify(grenade).setRenderItemStack(stack);
    }

    @Test
    void usesBowActionAndConfiguredChargeDuration() {
        final ItemGrenade item = createItem(mockEntityType());

        assertSame(UseAction.BOW, item.getUseAction(ItemStack.EMPTY));
        assertEquals(ItemGrenade.MAX_USE_DURATION, item.getUseDuration(ItemStack.EMPTY));
    }

    @Test
    void startsUsingHeldGrenade() {
        final World world = mock(World.class);
        final PlayerEntity player = mock(PlayerEntity.class);
        final ItemGrenade item = createItem(mockEntityType());
        final ItemStack stack = new ItemStack(item);
        when(player.getHeldItem(Hand.OFF_HAND)).thenReturn(stack);

        final ActionResult<ItemStack> result = item.onItemRightClick(world, player, Hand.OFF_HAND);

        assertSame(ActionResultType.SUCCESS, result.getType());
        assertSame(stack, result.getResult());
        verify(player).setActiveHand(Hand.OFF_HAND);
    }

    @Test
    void throwsOneItemWithAnIndependentRenderStackAfterSuccessfulSpawn() throws ReflectiveOperationException {
        final World world = createWorld(false);
        final EntityType<EntityGrenade> entityType = mockEntityType();
        final EntityGrenade grenade = mock(EntityGrenade.class);
        final LivingEntity thrower = mock(LivingEntity.class);
        final ItemGrenade item = new ItemGrenade(() -> entityType, new Item.Properties());
        final ItemStack stack = new ItemStack(item, 2);
        when(entityType.create(world)).thenReturn(grenade);
        when(world.addEntity(grenade)).thenReturn(true);

        item.onPlayerStoppedUsing(stack, world, thrower, ItemGrenade.MAX_USE_DURATION / 2);

        verify(grenade).initAimingPosition(thrower, 1.0F, 0.9F);
        verify(world).addEntity(grenade);
        final ArgumentCaptor<ItemStack> renderStack = ArgumentCaptor.forClass(ItemStack.class);
        verify(grenade).setRenderItemStack(renderStack.capture());
        assertNotSame(stack, renderStack.getValue());
        assertSame(item, renderStack.getValue().getItem());
        assertEquals(1, renderStack.getValue().getCount());
        assertEquals(1, stack.getCount());
    }

    @Test
    void doesNotConsumeGrenadeWhenSpawnIsRejected() throws ReflectiveOperationException {
        final World world = createWorld(false);
        final EntityType<EntityGrenade> entityType = mockEntityType();
        final EntityGrenade grenade = mock(EntityGrenade.class);
        final LivingEntity thrower = mock(LivingEntity.class);
        final ItemGrenade item = new ItemGrenade(() -> entityType, new Item.Properties());
        final ItemStack stack = new ItemStack(item, 2);
        when(entityType.create(world)).thenReturn(grenade);
        when(world.addEntity(grenade)).thenReturn(false);

        item.onPlayerStoppedUsing(stack, world, thrower, 0);

        assertEquals(2, stack.getCount());
        verify(world).addEntity(grenade);
    }

    @Test
    void creativePlayerCanThrowWithoutConsumingGrenade() throws ReflectiveOperationException {
        final World world = createWorld(false);
        final EntityType<EntityGrenade> entityType = mockEntityType();
        final EntityGrenade grenade = mock(EntityGrenade.class);
        final PlayerEntity player = mock(PlayerEntity.class);
        final ItemGrenade item = new ItemGrenade(() -> entityType, new Item.Properties());
        final ItemStack stack = new ItemStack(item, 2);
        when(entityType.create(world)).thenReturn(grenade);
        when(world.addEntity(grenade)).thenReturn(true);
        when(player.isCreative()).thenReturn(true);

        item.onPlayerStoppedUsing(stack, world, player, 0);

        assertEquals(2, stack.getCount());
        verify(world).addEntity(grenade);
    }

    @Test
    void doesNotCreateOrConsumeGrenadeOnClient() throws ReflectiveOperationException {
        final World world = createWorld(true);
        final EntityType<EntityGrenade> entityType = mockEntityType();
        final LivingEntity thrower = mock(LivingEntity.class);
        final ItemGrenade item = new ItemGrenade(() -> entityType, new Item.Properties());
        final ItemStack stack = new ItemStack(item, 2);

        item.onPlayerStoppedUsing(stack, world, thrower, 0);

        assertEquals(2, stack.getCount());
        verify(entityType, never()).create(world);
        verify(world, never()).addEntity(any());
    }

    private static ItemGrenade createItem(EntityType<EntityGrenade> entityType) {
        return new ItemGrenade(() -> entityType, new Item.Properties());
    }

    @SuppressWarnings("unchecked")
    private static EntityType<EntityGrenade> mockEntityType() {
        return (EntityType<EntityGrenade>) (EntityType<?>) mock(EntityType.class);
    }

    private static World createWorld(boolean remote) throws ReflectiveOperationException {
        final World world = mock(World.class);
        final Field remoteField = World.class.getDeclaredField("isRemote");
        remoteField.setAccessible(true);
        remoteField.setBoolean(world, remote);
        final Field randomField = World.class.getDeclaredField("rand");
        randomField.setAccessible(true);
        randomField.set(world, new Random(0));
        return world;
    }
}