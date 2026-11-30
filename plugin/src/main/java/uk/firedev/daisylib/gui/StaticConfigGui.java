package uk.firedev.daisylib.gui;

import de.themoep.inventorygui.config.ConfigGui;
import de.themoep.inventorygui.config.PaperConfigSupplier;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import uk.firedev.daisylib.config.StaticConfig;
import uk.firedev.daisylib.item.ItemBuilder;
import uk.firedev.daisylib.messages.replacer.Replacer;

/// Configures a {@link ConfigGui} from the given {@link StaticConfig}.
@NullMarked
public abstract class StaticConfigGui extends ConfigGui<ConfigurationSection> {

    private final StaticConfig config;

    /// Creates a new {@link StaticConfigGui} with the given {@link StaticConfig}.
    public StaticConfigGui(HumanEntity human, StaticConfig config, Plugin plugin) {
        super(human, plugin, new PaperConfigSupplier(config.getConfig()));
        this.config = config;
    }

    /// Creates a new {@link StaticConfigGui} with the given file path.
    /// @param filePath The path of the file, including the extension. This path is also used as the resource path.
    public StaticConfigGui(HumanEntity human, String filePath, Plugin plugin) {
        this(human, filePath, filePath, plugin);
    }

    /// Creates a new {@link StaticConfigGui} with the given file path.
    /// @param filePath The path of the file, including the extension.
    /// @param resourcePath The path of your resource. Can be null if no resource file is required.
    public StaticConfigGui(HumanEntity human, String filePath, @Nullable String resourcePath, Plugin plugin) {
        StaticConfig config = new StaticConfig(filePath, resourcePath, plugin);
        this(human, config, plugin);
    }

    @Override
    public Component getTitle() {
        return config.getMessage("title")
            .toSingleMessage()
            .replace(getReplacer())
            .get();
    }

    public Replacer getReplacer() {
        return Replacer.component().addReplacements(replacements);
    }

    @Override
    protected ItemStack buildItem(ConfigurationSection section) {
        return ItemBuilder.itemBuilder(section).build(player, getReplacer());
    }

}
