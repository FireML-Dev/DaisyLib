package uk.firedev.daisylib.plugin;

import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NonNull;
import uk.firedev.daisylib.DaisyLibPlugin;
import uk.firedev.daisylib.config.StaticConfig;

@ApiStatus.Internal
public class MainConfig extends StaticConfig {

    private static final MainConfig INSTANCE = new MainConfig();

    private MainConfig() {
        super("config.yml", "config.yml", DaisyLibPlugin.get());
    }

    public static @NonNull MainConfig get() {
        return INSTANCE;
    }

    public boolean isEnableTestingEconomy() {
        return getConfig().getBoolean("enable-test-economy", false);
    }

}
