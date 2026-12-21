package net.bghddevelopment.punishmentgui.menu.handler;

import lombok.Getter;
import net.bghddevelopment.punishmentgui.PunishGUI;
import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class CoreHandler {
    private final Map<String, CustomMenu> menus = new HashMap<>();
    @Getter private final CustomMenu root;

    public CoreHandler(PunishGUI plugin, ConfigurationSection settings, boolean firstLoad) {
        ConfigurationSection section = required(settings, "menus");
        for (String key : section.getKeys(false)) {
            ConfigurationSection menu = required(section, key);
            String name = menuName(menu.getString("name", key));
            String title = menu.getString("menu-title");
            int size = number(menu, "menu-size", -1, 9, 54);
            if (size % 9 != 0 || title == null) {
                throw new IllegalArgumentException("menus." + key + " requires a title and 9 to 54 slots in rows of 9");
            }
            ConfigItem filler = menu.getBoolean("fill-menu.enabled") ? new ConfigItem(required(menu, "fill-menu.item")) : null;
            Map<Integer, ConfigItem> items = readItems(plugin, menu, size, firstLoad);
            if (menus.put(name, new CustomMenu(title, size, items, filler)) != null) {
                throw new IllegalArgumentException("Duplicate menu name " + name);
            }
        }
        root = menus.get(menuName(settings.getString("Command", "")));
        if (root == null) throw new IllegalArgumentException("Command refers to a missing menu");
        for (CustomMenu menu : menus.values()) {
            for (ConfigItem item : menu.getItems().values()) {
                if (item.getSubmenu() != null && !menus.containsKey(item.getSubmenu())) {
                    throw new IllegalArgumentException(item.getPath() + ".action refers to missing menu " + item.getSubmenu());
                }
            }
        }
    }

    public CustomMenu find(String name) {
        return menus.get(name);
    }

    private static Map<Integer, ConfigItem> readItems(PunishGUI plugin, ConfigurationSection menu, int size, boolean firstLoad) {
        Map<Integer, ConfigItem> items = new LinkedHashMap<>();
        Set<Integer> blocked = new HashSet<>();
        if (!menu.contains("items") && menu.getBoolean("fill-menu.enabled")) return items;
        ConfigurationSection section = required(menu, "items");
        for (String key : section.getKeys(false)) {
            ConfigurationSection config = required(section, key);
            int index = number(config, "slot", -1, 1, size) - 1;
            if (blocked.contains(index)) continue;
            ConfigItem item = new ConfigItem(config);
            ConfigItem previous = items.put(index, item);
            if (previous != null) {
                String conflict = previous.getPath() + " and " + item.getPath() + " both use slot " + (index + 1);
                if (!firstLoad) throw new IllegalArgumentException(conflict);
                plugin.getLogger().warning(conflict + ". Disabled this slot until corrected.");
                items.remove(index);
                blocked.add(index);
            }
        }
        return items;
    }

    static String menuName(String value) {
        String name = value.trim().toLowerCase(Locale.ROOT);
        if (name.startsWith("{openmenu:") && name.endsWith("}")) name = name.substring(10, name.length() - 1).trim();
        if (name.isEmpty() || name.contains("{") || name.contains("}")) {
            throw new IllegalArgumentException("Invalid menu reference '" + value + "'");
        }
        return name;
    }

    static int number(ConfigurationSection section, String key, int fallback, int min, int max) {
        try {
            int value = Integer.parseInt(section.getString(key, String.valueOf(fallback)).trim());
            if (value >= min && value <= max) return value;
        } catch (NumberFormatException ignored) {
        }
        throw new IllegalArgumentException(section.getCurrentPath() + "." + key + " must be " + min + " to " + max);
    }

    private static ConfigurationSection required(ConfigurationSection parent, String key) {
        ConfigurationSection result = parent.getConfigurationSection(key);
        if (result == null) throw new IllegalArgumentException("Missing section " + (parent.getCurrentPath().isEmpty()
                ? "" : parent.getCurrentPath() + ".") + key);
        return result;
    }
}
