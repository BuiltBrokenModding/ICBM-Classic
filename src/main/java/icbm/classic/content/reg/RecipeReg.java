package icbm.classic.content.reg;

import icbm.classic.ICBMConstants;
import icbm.classic.content.cargo.RecipeCargoData;
import icbm.classic.content.cluster.bomblet.RecipeBomblet;
import icbm.classic.content.cluster.missile.RecipeCluster;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.SpecialRecipeSerializer;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class RecipeReg {

    public static final DeferredRegister<IRecipeSerializer<?>> SERIALIZERS = new DeferredRegister<IRecipeSerializer<?>>(ForgeRegistries.RECIPE_SERIALIZERS, ICBMConstants.DOMAIN);

    public static final RegistryObject<SpecialRecipeSerializer<RecipeCargoData>> CARGO_HOLDER = SERIALIZERS.register("cargo_holder", () -> new SpecialRecipeSerializer<RecipeCargoData>(RecipeCargoData::new));
    public static final RegistryObject<SpecialRecipeSerializer<RecipeCluster>> CLUSTER_MISSILE = SERIALIZERS.register("cluster_missile", () -> new SpecialRecipeSerializer<RecipeCluster>(RecipeCluster::new));
    public static final RegistryObject<SpecialRecipeSerializer<RecipeBomblet>> BOMBLET = SERIALIZERS.register("bomblet", () -> new SpecialRecipeSerializer<RecipeBomblet>(RecipeBomblet::new));

    private RecipeReg() {
    }
}