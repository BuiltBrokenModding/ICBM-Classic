package icbm.classic.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;

/**
 * Settings class for various configuration settings.
 *
 * @author Calclavia, DarkCow
 */
public class ConfigMain
{
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue REQUIRES_POWER;

    // Protection support on armor items
    public static final ForgeConfigSpec.DoubleValue MIN_CHEMICAL_GAS_PROTECTION;
    public static final ForgeConfigSpec.DoubleValue MIN_VIRAL_GAS_PROTECTION;
    public static final ForgeConfigSpec.DoubleValue MIN_RADIATION_PROTECTION;
    public static final ForgeConfigSpec.DoubleValue MIN_DEBILITATION_GAS_PROTECTION;
    public static final ForgeConfigSpec.BooleanValue REQUIRE_HELMET;
    //TODO once on latest MC rethinking gas protection to be per weapon system.
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ITEM_RATINGS;

    static
    {
        final ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        REQUIRES_POWER = builder
            .comment("Do machines require power to operate")
            .define("use_energy", true);

        builder.comment("Settings for setting protection support on armor items").push("protective_armor");
        MIN_CHEMICAL_GAS_PROTECTION = builder
            .comment("Minimal percentage of protection required to start guarding from chemical attacks")
            .defineInRange("min_chemical_gas_protection", 0.5, 0, 1);
        MIN_VIRAL_GAS_PROTECTION = builder
            .comment("Minimal percentage of protection required to start guarding from viral attacks")
            .defineInRange("min_viral_gas_protection", 0.8, 0, 1);
        MIN_RADIATION_PROTECTION = builder
            .comment("Minimal percentage of protection required to start guarding from radiation attacks")
            .defineInRange("min_radiation_protection", 1.0, 0, 1);
        MIN_DEBILITATION_GAS_PROTECTION = builder
            .comment("Minimal percentage of protection required to start guarding from debilitation attacks")
            .defineInRange("min_debilitation_gas_protection", 0.1, 0, 1);
        REQUIRE_HELMET = builder
            .comment("Is head slot required to count as protection")
            .define("require_helmet", true);
        ITEM_RATINGS = builder
            .comment("Item/ItemStack to percentage protection between 0.0 to 1.0 'domain:resource=floating_point', ex: 'minecraft:iron_helmet=0.02'")
            .defineList("item_ratings", new ArrayList<String>(), entry -> entry instanceof String);
        builder.pop();

        SPEC = builder.build();
    }
}
