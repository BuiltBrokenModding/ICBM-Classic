package icbm.classic.content.cluster.bomblet;

import icbm.classic.content.reg.BlockReg;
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
import java.util.function.Supplier;

public class RecipeBomblet extends SpecialRecipe {

    public static final String RECIPE_ID = "bomblet_condensed";
    static final int OUTPUT_COUNT = 4;

    private final Supplier<Item> emptyBombletItem;
    private final Supplier<Item> explosiveItem;
    private final Supplier<Item> outputItem;

    public RecipeBomblet(ResourceLocation id) {
        this(id, ItemReg.BOMBLET_EMPTY::get, () -> BlockReg.EXPLOSIVE_CONDENSED.get().asItem(), ItemReg.BOMBLET_CONDENSED::get);
    }

    RecipeBomblet(ResourceLocation id, Supplier<Item> emptyBombletItem, Supplier<Item> explosiveItem, Supplier<Item> outputItem) {
        super(id);
        this.emptyBombletItem = emptyBombletItem;
        this.explosiveItem = explosiveItem;
        this.outputItem = outputItem;
    }

    @Override
    public boolean matches(CraftingInventory inventory, World world) {
        return findInput(inventory) != null;
    }

    @Override
    public ItemStack getCraftingResult(CraftingInventory inventory) {
        return findInput(inventory) == null ? ItemStack.EMPTY : createOutputStack(outputItem.get());
    }

    static ItemStack createOutputStack(Item item) {
        return new ItemStack(item, OUTPUT_COUNT);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInventory inventory) {
        return NonNullList.withSize(inventory.getSizeInventory(), ItemStack.EMPTY);
    }

    @Override
    public boolean canFit(int width, int height) {
        return width >= 2 && height >= 1;
    }

    @Override
    public IRecipeSerializer<?> getSerializer() {
        return RecipeReg.BOMBLET.get();
    }

    static RecipeInput findInput(Iterable<ItemStack> stacks, int width, int height, Item emptyBomblet, Item explosive) {
        if (width < 2 || height < 1) {
            return null;
        }

        List<ItemStack> slots = new ArrayList<ItemStack>();
        for (ItemStack stack : stacks) {
            slots.add(stack);
        }
        if (slots.size() != width * height) {
            return null;
        }

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width - 1; column++) {
                int emptySlot = row * width + column;
                int explosiveSlot = emptySlot + 1;
                ItemStack emptyStack = slots.get(emptySlot);
                ItemStack explosiveStack = slots.get(explosiveSlot);
                if (isItem(emptyStack, emptyBomblet) && isItem(explosiveStack, explosive)) {
                    for (int slot = 0; slot < slots.size(); slot++) {
                        if (slot != emptySlot && slot != explosiveSlot && !isEmpty(slots.get(slot))) {
                            return null;
                        }
                    }
                    return new RecipeInput(emptyStack, explosiveStack);
                }
            }
        }
        return null;
    }

    private RecipeInput findInput(CraftingInventory inventory) {
        List<ItemStack> stacks = new ArrayList<ItemStack>(inventory.getSizeInventory());
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            stacks.add(inventory.getStackInSlot(slot));
        }
        return findInput(stacks, inventory.getWidth(), inventory.getHeight(), emptyBombletItem.get(), explosiveItem.get());
    }

    private static boolean isItem(ItemStack stack, Item item) {
        return !isEmpty(stack) && stack.getItem() == item;
    }

    private static boolean isEmpty(ItemStack stack) {
        return stack == null || stack.isEmpty();
    }

    static final class RecipeInput {
        final ItemStack emptyBomblet;
        final ItemStack explosive;

        RecipeInput(ItemStack emptyBomblet, ItemStack explosive) {
            this.emptyBomblet = emptyBomblet;
            this.explosive = explosive;
        }
    }
}