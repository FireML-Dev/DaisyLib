package uk.firedev.daisylib.config;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import uk.firedev.daisylib.DaisyLib;
import uk.firedev.daisylib.config.wrapper.PaperConfigWrapper;
import uk.firedev.daisylib.logging.Logging;
import uk.firedev.daisylib.messages.message.Message;
import uk.firedev.daisylib.utils.FileUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Optional;

@NullMarked
public abstract class ConfigBase extends PaperConfigWrapper {

    protected final Logging logging;
    protected final boolean preventIO;
    protected final @Nullable String resourceName;
    protected final Plugin plugin;

    protected final YamlConfiguration yamlConfig;
    protected final YamlConfiguration defaultConfig = new YamlConfiguration();
    protected final PaperConfigWrapper defaultsWrapper;

    protected @Nullable File file = null;

    public ConfigBase(File file, @Nullable String resourceName, Plugin plugin) {
        super(file, new YamlConfiguration());
        this.yamlConfig = (YamlConfiguration) config;
        this.defaultsWrapper = new PaperConfigWrapper(null, defaultConfig);
        this.preventIO = false;
        this.resourceName = resourceName;
        this.plugin = plugin;
        this.logging = Logging.logging(plugin);
        reload(file);
        update();
    }

    public ConfigBase(String fileName, @Nullable String resourceName, Plugin plugin) {
        this(
            new File(plugin.getDataFolder(), fileName),
            resourceName,
            plugin
        );
    }

    protected ConfigBase() {
        super(null, new YamlConfiguration());
        this.yamlConfig = (YamlConfiguration) config;
        this.defaultsWrapper = new PaperConfigWrapper(null, defaultConfig);
        this.preventIO = true;
        this.resourceName = null;
        this.plugin = DaisyLib.get().getPlugin();
        this.logging = Logging.logging(plugin);
    }

    /**
     * Creates an instance of ConfigBase with no file. This disables all I/O methods.
     * <p>
     * Uses the plugin that initialized DaisyLib.
     */
    public static ConfigBase empty() {
        return new ConfigBase() {
            @Override
            public void update() {}
        };
    }

    public void reload(File configFile) {
        if (preventIO) {
            return;
        }
        FileUtils.loadFile(configFile, resourceName, plugin);
        try {
            this.yamlConfig.load(configFile);
            this.file = configFile;
        } catch (IOException | InvalidConfigurationException exception) {
            logging.warn("Failed to load file " + configFile, exception);
        }
        if (resourceName == null) {
            return;
        }

        // Load default config
        try (InputStreamReader reader = fetchResource()) {
            if (reader == null) {
                throw new IllegalStateException("Could not find resource: " + resourceName);
            }
            this.defaultConfig.load(reader);
        } catch (IOException | InvalidConfigurationException exception) {
            throw new RuntimeException("Failed to load resource: " + resourceName, exception);
        }
    }

    public final void reload() {
        if (preventIO || file == null) {
            return;
        }
        reload(this.file);
    }

    public final YamlConfiguration getConfig() {
        return this.yamlConfig;
    }

    public final @Nullable File getFile() { return this.file; }

    public final Plugin getPlugin() { return this.plugin; }

    public final @Nullable String getResourceName() { return this.resourceName; }

    public final void save() {
        if (preventIO || this.file == null) {
            return;
        }
        try {
            getConfig().save(this.file);
        } catch (IOException exception) {
            logging.warn("Failed to save " + this.file.getName(), exception);
        }
    }

    /**
     * Custom update logic.
     */
    public abstract void update();

    @Override
    public Message<?, ?> getMessage(String path) {
        return getMessage(path, "<red>Unknown Message: <yellow>" + path);
    }

    public @Nullable String getFileName() {
        return Optional.ofNullable(file).map(File::getName).orElse(null);
    }

    public String getFileName(String def) {
        return Optional.ofNullable(file).map(File::getName).orElse(def);
    }

    // Private Methods

    private @Nullable InputStreamReader fetchResource() {
        if (resourceName == null) {
            return null;
        }
        InputStream resource = plugin.getResource(resourceName);
        if (resource == null) {
            return null;
        }
        return new InputStreamReader(resource);
    }

}
