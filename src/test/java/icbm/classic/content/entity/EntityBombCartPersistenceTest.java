package icbm.classic.content.entity;

import icbm.classic.api.actions.IActionData;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.DimensionType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EntityBombCartPersistenceTest {

    @BeforeAll
    static void initializeRegistries() {
        Bootstrap.register();
    }

    @Test
    void preservesTntFuseAndEntityDataAcrossSaveAndLoad() throws ReflectiveOperationException {
        final World world = createWorld();
        final EntityBombCart original = createCart(world);
        original.setCustomName(new StringTextComponent("saved cart"));
        original.setPosition(4.5D, 5.25D, -6.5D);
        original.onActivatorRailPass(0, 0, 0, true);
        final CompoundNBT savedCart = new CompoundNBT();

        assertTrue(original.writeUnlessPassenger(savedCart));
        assertTrue(savedCart.contains("TNTFuse"));

        final EntityBombCart loaded = createCart(world);
        loaded.read(savedCart);
        final CompoundNBT savedAgain = new CompoundNBT();
        assertTrue(loaded.writeUnlessPassenger(savedAgain));

        assertEquals("saved cart", loaded.getCustomName().getString());
        assertEquals(4.5D, loaded.posX);
        assertEquals(5.25D, loaded.posY);
        assertEquals(-6.5D, loaded.posZ);
        assertEquals(savedCart.get("TNTFuse"), savedAgain.get("TNTFuse"));
    }

    @SuppressWarnings("unchecked")
    private static EntityBombCart createCart(World world) {
        final EntityType<EntityBombCart> entityType = (EntityType<EntityBombCart>) (EntityType<?>) EntityType.TNT_MINECART;
        return new EntityBombCart(entityType, world, mock(IActionData.class),
            () -> Blocks.TNT.getDefaultState(), () -> new ItemStack(Items.TNT_MINECART));
    }

    private static World createWorld() throws ReflectiveOperationException {
        final World world = mock(World.class);
        final Field dimensionField = World.class.getDeclaredField("dimension");
        dimensionField.setAccessible(true);
        final Dimension dimension = mock(Dimension.class);
        when(dimension.getType()).thenReturn(DimensionType.OVERWORLD);
        dimensionField.set(world, dimension);
        return world;
    }
}