package icbm.classic.config;

import icbm.classic.content.gas.ProtectiveArmorHandler;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

/**
 * Registers the mod's config files and applies changes to data built from them
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ConfigRegistry
{
    // Forge 1.14 does not create sub folders for config files, so names are flat
    private static final String MAIN_FILE = "icbmclassic-main.toml";
    private static final String CLIENT_FILE = "icbmclassic-client.toml";
    private static final String DEBUG_FILE = "icbmclassic-debug.toml";

    public static void register(final IEventBus modBus)
    {
        final ModLoadingContext context = ModLoadingContext.get();
        context.registerConfig(ModConfig.Type.SERVER, ConfigMain.SPEC, MAIN_FILE);
        context.registerConfig(ModConfig.Type.CLIENT, ConfigClient.SPEC, CLIENT_FILE);
        context.registerConfig(ModConfig.Type.SERVER, ConfigDebug.SPEC, DEBUG_FILE);

        modBus.addListener(ConfigRegistry::onLoading);
        modBus.addListener(ConfigRegistry::onReloading);
    }

    private static void onLoading(final ModConfig.Loading event)
    {
        onConfigChanged(event.getConfig().getSpec());
    }

    private static void onReloading(final ModConfig.ConfigReloading event)
    {
        onConfigChanged(event.getConfig().getSpec());
    }

    static void onConfigChanged(final ForgeConfigSpec spec)
    {
        if (spec == ConfigMain.SPEC)
        {
            ProtectiveArmorHandler.loadFromConfig();
        }
    }
}
