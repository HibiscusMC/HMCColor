package com.hibiscusmc.hmccolor.module;

import com.hibiscusmc.hmccolor.config.ConfigItem;
import com.hibiscusmc.hmccolor.config.Messages;
import com.hibiscusmc.hmccolor.config.Settings;
import com.hibiscusmc.hmccolor.config.SlotRange;
import com.hibiscusmc.hmccolor.config.adapter.ColorAdapter;
import com.hibiscusmc.hmccolor.config.adapter.ConfigItemAdapter;
import com.hibiscusmc.hmccolor.config.adapter.SlotRangeAdapter;
import com.hibiscusmc.hmccolor.util.Logger;
import org.bukkit.Color;
import org.bukkit.plugin.Plugin;
import team.hypox.config.core.ConfigException;
import team.hypox.config.core.ConfigHolder;
import team.hypox.config.core.ConfigLoader;
import team.hypox.config.yaml.YamlFormat;
import team.unnamed.inject.AbstractModule;
import team.unnamed.inject.key.TypeReference;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigModule extends AbstractModule {

    private final Plugin plugin;

    private ConfigLoader loader;

    public ConfigModule(Plugin plugin) {
        this.plugin = plugin;
    }

    public static ConfigLoader loader(Path directory) {
        return ConfigLoader.builder()
                .format(YamlFormat.create())
                .directory(directory)
                .adapters(adapters -> adapters
                        .register(Color.class, new ColorAdapter())
                        .register(SlotRange.class, new SlotRangeAdapter())
                        .register(ConfigItem.class, new ConfigItemAdapter())
                )
                .build();
    }

    @Override
    public void configure() {
        loader = loader(plugin.getDataPath());

        load(Settings.class, "config.yml");
        load(Messages.class, "messages.yml");
    }

    private <T> void load(Class<T> type, String file) {
        bind(TypeReference.<ConfigHolder<T>>of(ConfigHolder.class, type)).toInstance(open(type, file));
    }

    /**
     * Loads the file. A file that can't be read is moved aside and replaced with the defaults, so the plugin
     * still starts and reloading keeps working once the file is fixed.
     */
    private <T> ConfigHolder<T> open(Class<T> type, String file) {
        try {
            return loader.load(type, file);
        } catch (ConfigException e) {
            Path path = plugin.getDataPath().resolve(file);
            Path backup = path.resolveSibling(file + ".invalid-" + System.currentTimeMillis());

            Logger.error("Failed to load " + file + ", using the defaults instead. The broken file was moved to " + backup.getFileName(), e);

            try {
                Files.move(path, backup);
            } catch (IOException io) {
                throw new ConfigException("Could not move the broken " + file + " aside", io);
            }

            return loader.load(type, file);
        }
    }
}
