package net.bghddevelopment.punishmentgui.utils;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

public final class ConfigFile extends YamlConfiguration {
    public ConfigFile(JavaPlugin plugin, String name) {
        File file = new File(plugin.getDataFolder(), name);
        if (!file.exists()) plugin.saveResource(name, false);
        try {
            load(file);
        } catch (IOException | InvalidConfigurationException ex) {
            throw new IllegalArgumentException(name + " - " + ex.getMessage(), ex);
        }
    }
}
