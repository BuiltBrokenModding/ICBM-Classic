package icbm.classic.content.cargo;

import icbm.classic.api.ICBMClassicAPI;
import icbm.classic.api.missiles.projectile.IProjectileData;
import icbm.classic.api.missiles.projectile.IProjectileStack;
import icbm.classic.content.cargo.balloon.BalloonProjectileData;
import icbm.classic.content.cargo.parachute.ParachuteProjectileData;
import icbm.classic.content.reg.EntityReg;
import icbm.classic.content.reg.ItemReg;
import icbm.classic.content.reg.RecipeReg;
import icbm.classic.lib.projectile.ProjectileStack;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.SpecialRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class RecipeCargoData extends SpecialRecipe {

    public static final String PARACHUTE_RECIPE_ID = "parachute_cargo";
    public static final String BALLOON_RECIPE_ID = "balloon_cargo";

    public RecipeCargoData(ResourceLocation id) {
        super(id);
    }

    @Override
    public boolean matches(CraftingInventory inventory, World world) {
        Item carrierItem = getCarrierItem();
        if (carrierItem == null) {
            return false;
        }

        List<ItemStack> stacks = new ArrayList<ItemStack>(inventory.getSizeInventory());
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            stacks.add(inventory.getStackInSlot(slot));
        }
        return findInput(stacks, carrierItem, this::isValidProjectileStack, this::isAllowedCargo) != null;
    }

    @Override
    public ItemStack getCraftingResult(CraftingInventory inventory) {
        Item carrierItem = getCarrierItem();
        if (carrierItem == null) {
            return ItemStack.EMPTY;
        }

        List<ItemStack> stacks = new ArrayList<ItemStack>(inventory.getSizeInventory());
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            stacks.add(inventory.getStackInSlot(slot));
        }

        RecipeInput input = findInput(stacks, carrierItem, this::isValidProjectileStack, this::isAllowedCargo);
        if (input == null) {
            return ItemStack.EMPTY;
        }

        return createCraftingResult(input.carrier, input.cargo);
    }

    public static ItemStack createCraftingResult(ItemStack carrier, ItemStack cargo) {
        Item carrierItem = carrier.getItem();
        if (carrierItem != ItemReg.PARACHUTE.get() && carrierItem != ItemReg.BALLON.get()) {
            return ItemStack.EMPTY;
        }

        ItemStack output = carrier.copy();
        output.setCount(1);
        ProjectileStack projectileStack = getProjectileStack(output);
        if (projectileStack == null) {
            return ItemStack.EMPTY;
        }

        CargoProjectileData<?, ?> cargoData = attachCargo(projectileStack, cargo, createCargoData(carrierItem));
        if (cargoData == null) {
            return ItemStack.EMPTY;
        }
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
    public net.minecraft.item.crafting.IRecipeSerializer<?> getSerializer() {
        return RecipeReg.CARGO_HOLDER.get();
    }

    static RecipeInput findInput(Iterable<ItemStack> stacks, Item carrierItem, Predicate<ItemStack> validCarrier, Predicate<ItemStack> allowedCargo) {
        ItemStack carrier = null;
        ItemStack cargo = null;
        for (ItemStack stack : stacks) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() == carrierItem) {
                if (carrier != null || !validCarrier.test(stack)) {
                    return null;
                }
                carrier = stack;
            } else {
                if (cargo != null || !allowedCargo.test(stack)) {
                    return null;
                }
                cargo = stack;
            }
        }
        return carrier != null && cargo != null ? new RecipeInput(carrier, cargo) : null;
    }

    static CargoProjectileData<?, ?> attachCargo(ProjectileStack projectileStack, ItemStack cargo, CargoProjectileData<?, ?> defaultData) {
        IProjectileData<?> data = projectileStack.getProjectileData();
        CargoProjectileData<?, ?> cargoData = data instanceof CargoProjectileData
            ? (CargoProjectileData<?, ?>) data
            : defaultData;
        if (cargoData == null) {
            return null;
        }

        ItemStack cargoCopy = cargo.copy();
        cargoCopy.setCount(1);
        cargoData.setHeldItem(cargoCopy);
        projectileStack.setProjectileData(cargoData);
        return cargoData;
    }

    private Item getCarrierItem() {
        if (PARACHUTE_RECIPE_ID.equals(getId().getPath())) {
            return ItemReg.PARACHUTE.get();
        }
        if (BALLOON_RECIPE_ID.equals(getId().getPath())) {
            return ItemReg.BALLON.get();
        }
        return null;
    }

    private static ProjectileStack getProjectileStack(ItemStack stack) {
        IProjectileStack<?> capability = stack.getCapability(ICBMClassicAPI.PROJECTILE_STACK_CAPABILITY).orElse(null);
        return capability instanceof ProjectileStack ? (ProjectileStack) capability : null;
    }

    private boolean isValidProjectileStack(ItemStack stack) {
        ProjectileStack projectileStack = getProjectileStack(stack);
        if (projectileStack == null) {
            return false;
        }
        IProjectileData<?> data = projectileStack.getProjectileData();
        return data == null || data instanceof CargoProjectileData;
    }

    private boolean isAllowedCargo(ItemStack stack) {
        return stack.getItem() != ItemReg.MISSILE_CLUSTER.get()
            && stack.getItem() != ItemReg.MISSILE_HELD_ITEM.get()
            && CargoHolderHandler.isAllowed(stack);
    }

    private static CargoProjectileData<?, ?> createCargoData(Item carrierItem) {
        if (carrierItem == ItemReg.PARACHUTE.get()) {
            return new ParachuteProjectileData(EntityReg.CARGO_PARACHUTE_SIZE_1::get);
        }
        if (carrierItem == ItemReg.BALLON.get()) {
            return new BalloonProjectileData(EntityReg.CARGO_BALLOON::get);
        }
        return null;
    }

    static final class RecipeInput {
        final ItemStack carrier;
        final ItemStack cargo;

        RecipeInput(ItemStack carrier, ItemStack cargo) {
            this.carrier = carrier;
            this.cargo = cargo;
        }
    }
}
