package icbm.classic.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Client only settings
 */
public class ConfigClient
{
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue MISSILE_ENGINE_SMOKE;
    public static final ForgeConfigSpec.BooleanValue MISSILE_LAUNCH_SMOKE;

    static
    {
        final ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        MISSILE_ENGINE_SMOKE = builder
            .comment("Enables engine smoke effect for missiles")
            .define("missile_engine_smoke", true);
        MISSILE_LAUNCH_SMOKE = builder
            .comment("Enables smoke effect for launched missiles")
            .define("missile_launch_smoke", true);

        SPEC = builder.build();
    }
}
