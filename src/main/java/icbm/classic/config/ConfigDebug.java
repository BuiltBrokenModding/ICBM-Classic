package icbm.classic.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 *
 * Created by Dark(DarkGuardsman, Robin) on 4/10/2018.
 */
public class ConfigDebug
{
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue DEBUG_THREADS;
    public static final ForgeConfigSpec.BooleanValue DEBUG_EXPLOSIVES;
    public static final ForgeConfigSpec.BooleanValue DEBUG_MISSILE_LAUNCHES;
    public static final ForgeConfigSpec.BooleanValue DEBUG_MISSILE_LOGIC;
    public static final ForgeConfigSpec.BooleanValue DEBUG_MISSILE_TRACKER;

    static
    {
        final ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        DEBUG_THREADS = builder
            .comment("Enables extra console output to check the state of the explosive threads.")
            .define("debug_threads", false);
        DEBUG_EXPLOSIVES = builder
            .comment("Enables extra console output to check the state of the explosive logic.")
            .define("debug_explosives", false);
        DEBUG_MISSILE_LAUNCHES = builder
            .comment("When enabled, all missile launches are logged, including target and origin coordinates.")
            .define("debug_missile_launches", false);
        DEBUG_MISSILE_LOGIC = builder
            .comment("When enabled, missile logic will be logged, including flight steps and target changes.")
            .define("debug_missile_logic", false);
        DEBUG_MISSILE_TRACKER = builder
            .comment("When enabled, additional debug output is written to the console regarding the missile tracker.")
            .define("debug_missile_tracker", false);

        SPEC = builder.build();
    }
}
