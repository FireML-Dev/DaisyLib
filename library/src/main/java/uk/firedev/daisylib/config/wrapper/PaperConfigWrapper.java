package uk.firedev.daisylib.config.wrapper;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import uk.firedev.daisylib.DaisyLib;
import uk.firedev.daisylib.messages.message.Message;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

@NullMarked
public class PaperConfigWrapper implements ConfigWrapper<ConfigurationSection> {

    protected final @Nullable File sourceFile;
    protected final ConfigurationSection config;

    public PaperConfigWrapper(@Nullable File sourceFile, ConfigurationSection config) {
        this.sourceFile = sourceFile;
        this.config = config;
    }

    @Override
    public @Nullable Object getObject(String path) {
        return config.get(path);
    }

    @Override
    public Object getObject(String path, Object def) {
        return config.get(path, def);
    }

    @Override
    public @Nullable String getString(String path) {
        return config.getString(path);
    }

    @Override
    public String getString(String path, String def) {
        return config.getString(path, def);
    }

    @Override
    public @Unmodifiable <R> List<R> getList(String path, Class<R> clazz) {
        return getList(path, clazz, List.of());
    }

    @Override
    public @Unmodifiable <R> List<R> getList(String path, Class<R> clazz, List<R> def) {
        List<?> list = config.getList(path);
        if (list == null || list.isEmpty()) {
            return def;
        }
        return list.stream()
            .filter(clazz::isInstance)
            .map(clazz::cast)
            .toList();
    }

    @Unmodifiable
    @Override
    public List<String> getStringList(String path) {
        return config.getStringList(path);
    }

    @Unmodifiable
    @Override
    public List<String> getStringList(String path, List<String> def) {
        List<String> list = config.getStringList(path);
        return list.isEmpty() ? List.of() : list;
    }

    @Override
    public boolean isList(String path) {
        return config.isList(path);
    }

    @Unmodifiable
    @Override
    public List<Map<?, ?>> getMapList(String path) {
        return config.getMapList(path);
    }

    @Unmodifiable
    @Override
    public List<Map<?, ?>> getMapList(String path, List<Map<?, ?>> def) {
        List<Map<?, ?>> list = config.getMapList(path);
        return list.isEmpty() ? List.of() : list;
    }

    @Override
    public Set<String> getKeys(boolean deep) {
        return config.getKeys(deep);
    }

    @Override
    public @Nullable Number getNumber(String path) {
        return config.getObject(path, Number.class);
    }

    @Override
    public Number getNumber(String path, Number def) {
        return config.getObject(path, Number.class, def);
    }

    @Override
    public @Nullable Message<?, ?> getMessage(String path) {
        return Message.message(this, path);
    }

    @Override
    public Message<?, ?> getMessage(String path, Object def) {
        return Message.message(this, path, def);
    }

    @Override
    public void save() {
        if (sourceFile == null) {
            return;
        }
        if (!(config.getRoot() instanceof YamlConfiguration yaml)) {
            return;
        }
        try {
            yaml.save(sourceFile);
        } catch (IOException exception) {
            DaisyLib.get().getLogging().warn("Failed to save config for " + sourceFile.getName());
        }
    }

    @Override
    public void set(String path, Object value) {
        config.set(path, value);
    }

    @Override
    public void remove(String path) {
        config.set(path, null);
    }

    @Override
    public void move(String path, String otherPath) {
        Object value = config.get(path);
        config.set(path, null);
        if (value != null) {
            config.set(otherPath, value);
        }
    }

    @Override
    public void copy(String path, String otherPath) {
        Object value = config.get(path);
        if (value != null) {
            config.set(otherPath, value);
        }
    }

    @Override
    public @Nullable PaperConfigWrapper getSection(String path) {
        ConfigurationSection section = config.getConfigurationSection(path);
        return section == null ? null : new PaperConfigWrapper(sourceFile, section);
    }

    @Override
    public ConfigWrapper<ConfigurationSection> getOrCreateSection(String path) {
        ConfigurationSection section = config.getConfigurationSection(path);
        if (section == null) {
            section = config.createSection(path);
        }
        return new PaperConfigWrapper(sourceFile, section);
    }

    @Override
    public ConfigurationSection getConfig() {
        return config;
    }

}
