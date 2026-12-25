package icbm.classic.content.cluster.missile;

import icbm.classic.api.ICBMClassicAPI;
import icbm.classic.api.missiles.ICapabilityMissileStack;
import icbm.classic.config.missile.ConfigMissile;
import icbm.classic.content.cluster.action.ActionDataCluster;
import icbm.classic.content.reg.ItemReg;
import icbm.classic.content.reg.RecipeReg;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.SpecialRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class RecipeCluster extends SpecialRecipe {

    public static final String RECIPE_ID = "cluster_missile_cargo";

    private final Supplier<Item> clusterItem;

    public RecipeCluster(ResourceLocation id) {
        this(id, ItemReg.MISSILE_CLUSTER::get);
    }

    RecipeCluster(ResourceLocation id, Supplier<Item> clusterItem) {
        super(id);
        this.clusterItem = clusterItem;
    }

    @Override
    public boolean matches(CraftingInventory inventory, World world) {
        RecipeInput input = findInput(inventory, clusterItem.get());
        return input != null && isWithinCapacity(input);
    }

    @Override
    public ItemStack getCraftingResult(CraftingInventory inventory) {
        RecipeInput input = findInput(inventory, clusterItem.get());
        if (input == null || !isWithinCapacity(input)) {
            return ItemStack.EMPTY;
        }

        return createCraftingResult(input.cluster, input.payloads, clusterItem.get());
    }

    public static ItemStack createCraftingResult(ItemStack cluster, Iterable<ItemStack> payloads) {
        return createCraftingResult(cluster, payloads, ItemReg.MISSILE_CLUSTER.get());
    }

    private static ItemStack createCraftingResult(ItemStack cluster, Iterable<ItemStack> payloads, Item clusterItem) {
        if (cluster == null || cluster.isEmpty() || cluster.getItem() != clusterItem) {
            return ItemStack.EMPTY;
        }

        ItemStack output = cluster.copy();
        output.setCount(1);
        CapabilityClusterMissileStack sourceCapability = getCapability(cluster);
        CapabilityClusterMissileStack outputCapability = getCapability(output);
        if (sourceCapability == null || outputCapability == null) {
            return ItemStack.EMPTY;
        }
        copyClusterContents(sourceCapability.getActionDataCluster(), outputCapability.getActionDataCluster());
        outputCapability.getActionDataCluster().getClusterSpawnEntries().addAll(copyPayloads(payloads));
        return output;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInventory inventory) {
        return NonNullList.withSize(inventory.getSizeInventory(), ItemStack.EMPTY);
    }

    @Override
    public boolean canFit(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public IRecipeSerializer<?> getSerializer() {
        return RecipeReg.CLUSTER_MISSILE.get();
    }

    static RecipeInput findInput(Iterable<ItemStack> stacks, Item clusterItem, Predicate<ItemStack> validCluster, Predicate<ItemStack> allowedPayload) {
        ItemStack cluster = null;
        List<ItemStack> payloads = new ArrayList<ItemStack>();
        for (ItemStack stack : stacks) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() == clusterItem) {
                if (cluster != null || !validCluster.test(stack)) {
                    return null;
                }
                cluster = stack;
            } else {
                if (!allowedPayload.test(stack)) {
                    return null;
                }
                payloads.add(stack);
            }
        }
        return cluster != null && !payloads.isEmpty() ? new RecipeInput(cluster, payloads) : null;
    }

    static boolean fitsCapacity(Iterable<ItemStack> existing, Iterable<ItemStack> additions, ToIntFunction<ItemStack> sizeOf, int maxSize) {
        long totalSize = 0;
        for (ItemStack stack : existing) {
            if (stack != null && !stack.isEmpty()) {
                totalSize += sizeOf.applyAsInt(stack);
            }
        }
        boolean hasAddition = false;
        for (ItemStack stack : additions) {
            if (stack != null && !stack.isEmpty()) {
                hasAddition = true;
                totalSize += sizeOf.applyAsInt(stack);
                if (totalSize > maxSize) {
                    return false;
                }
            }
        }
        return hasAddition && totalSize <= maxSize;
    }

    static List<ItemStack> copyPayloads(Iterable<ItemStack> payloads) {
        List<ItemStack> copies = new ArrayList<ItemStack>();
        for (ItemStack payload : payloads) {
            ItemStack copy = payload.copy();
            copy.setCount(1);
            copies.add(copy);
        }
        return copies;
    }

    static void copyClusterContents(ActionDataCluster source, ActionDataCluster destination) {
        destination.deserializeNBT(source.serializeNBT());
    }

    private RecipeInput findInput(CraftingInventory inventory, Item clusterItem) {
        List<ItemStack> stacks = new ArrayList<ItemStack>(inventory.getSizeInventory());
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            stacks.add(inventory.getStackInSlot(slot));
        }
        return findInput(stacks, clusterItem, this::hasClusterCapability, ClusterMissileHandler::isAllowed);
    }

    private boolean hasClusterCapability(ItemStack stack) {
        return getCapability(stack) != null;
    }

    private static CapabilityClusterMissileStack getCapability(ItemStack stack) {
        ICapabilityMissileStack capability = stack.getCapability(ICBMClassicAPI.MISSILE_STACK_CAPABILITY).orElse(null);
        return capability instanceof CapabilityClusterMissileStack ? (CapabilityClusterMissileStack) capability : null;
    }

    private boolean isWithinCapacity(RecipeInput input) {
        CapabilityClusterMissileStack capability = getCapability(input.cluster);
        return capability != null && fitsCapacity(
            capability.getActionDataCluster().getClusterSpawnEntries(),
            input.payloads,
            ClusterMissileHandler::sizeOf,
            ConfigMissile.CLUSTER_MISSILE.ITEM_SIZES.MAX_SIZE
        );
    }

    static final class RecipeInput {
        final ItemStack cluster;
        final List<ItemStack> payloads;

        RecipeInput(ItemStack cluster, List<ItemStack> payloads) {
            this.cluster = cluster;
            this.payloads = payloads;
        }
    }
}
