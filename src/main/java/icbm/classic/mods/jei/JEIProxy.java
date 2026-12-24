package icbm.classic.mods.jei;

import icbm.classic.ICBMConstants;
import icbm.classic.api.ICBMClassicAPI;
import icbm.classic.api.missiles.ICapabilityMissileStack;
import icbm.classic.api.missiles.projectile.IProjectileStack;
import icbm.classic.config.ConfigJEI;
import icbm.classic.config.missile.ConfigMissile;
import icbm.classic.content.cargo.CargoHolderHandler;
import icbm.classic.content.cargo.CargoProjectileData;
import icbm.classic.content.cargo.RecipeCargoData;
import icbm.classic.content.cluster.missile.CapabilityClusterMissileStack;
import icbm.classic.content.cluster.missile.ClusterMissileHandler;
import icbm.classic.content.cluster.missile.RecipeCluster;
import icbm.classic.content.missile.entity.itemstack.item.CapabilityHeldItemMissile;
import icbm.classic.content.reg.ItemReg;
import icbm.classic.lib.projectile.ProjectileStack;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaRecipeCategoryUid;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.subtypes.ISubtypeManager;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

@JeiPlugin
public class JEIProxy implements IModPlugin {

    private ISubtypeManager subtypeManager;

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(ICBMConstants.DOMAIN, "jei");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration subtypeRegistry) {
        if (ConfigJEI.DISABLED) {
            return;
        }
        subtypeRegistry.registerSubtypeInterpreter(ItemReg.PARACHUTE.get(), this::getCargoItemKey);
        subtypeRegistry.registerSubtypeInterpreter(ItemReg.BALLON.get(), this::getCargoItemKey);
        subtypeRegistry.registerSubtypeInterpreter(ItemReg.MISSILE_CLUSTER.get(), this::getClusterItemKey);
        subtypeRegistry.registerSubtypeInterpreter(ItemReg.MISSILE_HELD_ITEM.get(), this::getHeldItemMissileKey);
    }

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        subtypeManager = registration.getSubtypeManager();
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        if (ConfigJEI.DISABLED || ConfigJEI.DISABLE_PAYLOAD) {
            return;
        }
        registration.getCraftingCategory().addCategoryExtension(DynamicCraftingRecipe.class, DynamicCraftingRecipeExtension::new);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registry) {
        if (ConfigJEI.DISABLED || ConfigJEI.DISABLE_PAYLOAD) {
            return;
        }

        List<DynamicCraftingRecipe> recipes = new ArrayList<DynamicCraftingRecipe>();
        List<ItemStack> balloonPayloads = new ArrayList<ItemStack>();
        List<ItemStack> balloonOutputs = new ArrayList<ItemStack>();
        List<ItemStack> parachutePayloads = new ArrayList<ItemStack>();
        List<ItemStack> parachuteOutputs = new ArrayList<ItemStack>();
        List<ItemStack> clusterPayloads = new ArrayList<ItemStack>();
        List<ItemStack> clusterOutputs = new ArrayList<ItemStack>();
        for (ItemStack payload : registry.getIngredientManager().getAllIngredients(VanillaTypes.ITEM)) {
            if (isAllowedCargo(payload)) {
                addCargoOption(balloonPayloads, balloonOutputs, ItemReg.BALLON.get(), payload);
                addCargoOption(parachutePayloads, parachuteOutputs, ItemReg.PARACHUTE.get(), payload);
            }
            if (ClusterMissileHandler.isAllowed(payload) && ClusterMissileHandler.sizeOf(payload) <= ConfigMissile.CLUSTER_MISSILE.ITEM_SIZES.MAX_SIZE) {
                ItemStack output = RecipeCluster.createCraftingResult(
                    new ItemStack(ItemReg.MISSILE_CLUSTER.get()),
                    Collections.singletonList(payload)
                );
                addOption(clusterPayloads, clusterOutputs, payload, output);
            }
        }

        addRecipe(
            recipes,
            "balloon_cargo",
            ItemReg.BALLON.get(),
            balloonPayloads,
            balloonOutputs,
            this::getCargoItemKey
        );
        addRecipe(
            recipes,
            "parachute_cargo",
            ItemReg.PARACHUTE.get(),
            parachutePayloads,
            parachuteOutputs,
            this::getCargoItemKey
        );
        addRecipe(
            recipes,
            "cluster_missile_cargo",
            ItemReg.MISSILE_CLUSTER.get(),
            clusterPayloads,
            clusterOutputs,
            this::getClusterItemKey
        );
        registry.addRecipes(recipes, VanillaRecipeCategoryUid.CRAFTING);
    }

    private String getCargoItemKey(ItemStack itemStack) {
        IProjectileStack capability = itemStack.getCapability(ICBMClassicAPI.PROJECTILE_STACK_CAPABILITY).orElse(null);
        if (capability instanceof ProjectileStack && capability.getProjectileData() instanceof CargoProjectileData) {
            CargoProjectileData<?, ?> data = (CargoProjectileData<?, ?>) capability.getProjectileData();
            return JeiItemSubtypeKey.create(itemStack, Collections.singletonList(data.getHeldItem()), data.getParachuteMode().name(), this::getSubtypeInfo);
        }
        return JeiItemSubtypeKey.create(itemStack, Collections.<ItemStack>emptyList(), "", this::getSubtypeInfo);
    }

    private String getClusterItemKey(ItemStack itemStack) {
        ICapabilityMissileStack capability = itemStack.getCapability(ICBMClassicAPI.MISSILE_STACK_CAPABILITY).orElse(null);
        if (capability instanceof CapabilityClusterMissileStack) {
            return JeiItemSubtypeKey.create(
                itemStack,
                ((CapabilityClusterMissileStack) capability).getActionDataCluster().getClusterSpawnEntries(),
                "",
                this::getSubtypeInfo
            );
        }
        return JeiItemSubtypeKey.create(itemStack, Collections.<ItemStack>emptyList(), "", this::getSubtypeInfo);
    }

    private String getHeldItemMissileKey(ItemStack itemStack) {
        ICapabilityMissileStack capability = itemStack.getCapability(ICBMClassicAPI.MISSILE_STACK_CAPABILITY).orElse(null);
        if (capability instanceof CapabilityHeldItemMissile) {
            CapabilityHeldItemMissile heldItemCapability = (CapabilityHeldItemMissile) capability;
            return JeiItemSubtypeKey.create(
                itemStack,
                Collections.singletonList(heldItemCapability.getHeldItem()),
                heldItemCapability.getActionMode().name(),
                this::getSubtypeInfo
            );
        }
        return JeiItemSubtypeKey.create(itemStack, Collections.<ItemStack>emptyList(), "", this::getSubtypeInfo);
    }

    private String getSubtypeInfo(ItemStack stack) {
        return subtypeManager == null ? null : subtypeManager.getSubtypeInfo(stack);
    }

    private String getPayloadKey(ItemStack stack) {
        ResourceLocation itemId = stack.getItem().getRegistryName();
        String itemKey = itemId == null ? stack.getItem().toString() : itemId.toString();
        String subtype = getSubtypeInfo(stack);
        if (subtype == null || subtype.isEmpty()) {
            subtype = Integer.toString(stack.getDamage());
        }
        return itemKey + "|" + subtype;
    }

    private void addCargoOption(List<ItemStack> payloads, List<ItemStack> outputs, Item carrier, ItemStack cargo) {
        addOption(payloads, outputs, cargo, RecipeCargoData.createCraftingResult(new ItemStack(carrier), cargo));
    }

    private void addOption(List<ItemStack> payloads, List<ItemStack> outputs, ItemStack payload, ItemStack output) {
        if (!output.isEmpty()) {
            payloads.add(payload.copy());
            outputs.add(output);
        }
    }

    private void addRecipe(
        List<DynamicCraftingRecipe> recipes,
        String recipePath,
        Item baseItem,
        List<ItemStack> payloads,
        List<ItemStack> outputs,
        Function<ItemStack, String> outputKey
    ) {
        if (!payloads.isEmpty()) {
            ResourceLocation id = new ResourceLocation(ICBMConstants.DOMAIN, "jei/" + recipePath);
            recipes.add(JeiDynamicRecipeFactory.create(id, new ItemStack(baseItem), payloads, outputs, this::getPayloadKey, outputKey));
        }
    }

    private boolean isAllowedCargo(ItemStack stack) {
        return !stack.isEmpty()
            && stack.getItem() != ItemReg.MISSILE_CLUSTER.get()
            && stack.getItem() != ItemReg.MISSILE_HELD_ITEM.get()
            && CargoHolderHandler.isAllowed(stack);
    }
}