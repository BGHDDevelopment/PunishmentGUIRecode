package net.bghddevelopment.punishmentgui.menu.handler;

import lombok.Getter;
import net.bghddevelopment.punishmentgui.utils.Heads;
import net.bghddevelopment.punishmentgui.utils.MenuItems;
import com.cryptomorin.xseries.profiles.objects.Profileable;
import java.util.concurrent.CompletableFuture;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Collections;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

public final class ConfigItem {
    @Getter private final String path;
    @Getter private final String submenu;
    @Getter private final List<String> commands;
    @Getter private final String message;
    @Getter private final boolean closeMenu;
    @Getter private final boolean dynamic;
    private final String name, owner, provider;
    private final List<String> lore;
    private final int amount, model;
    private final boolean glow, customData;
    private final ItemStack base;
    private boolean warned;

    public ConfigItem(ConfigurationSection config) {
        path = config.getCurrentPath();
        name = config.getString("name", " ");
        lore = config.getStringList("lore");
        owner = config.getString("skullOwner", "");
        provider = config.getBoolean("head-database") ? "HeadDatabase" : config.getBoolean("skulls") ? "Skulls" : null;
        amount = CoreHandler.number(config, "amount", 1, 1, 64);
        int data = CoreHandler.number(config, "durability", 0, 0, Short.MAX_VALUE);
        model = config.getInt("customModelData");
        customData = config.getBoolean("customData");
        glow = config.getBoolean("glow");
        closeMenu = config.getBoolean("close-inventory", true);
        String action = config.getString("action", "").trim();
        submenu = action.regionMatches(true, 0, "{openmenu:", 0, 10) ? CoreHandler.menuName(action) : null;
        message = config.getBoolean("message.enabled") ? config.getString("message.text", "") : null;
        if (config.getBoolean("command.enabled")) {
            String key = "command.execute";
            List<String> lines = config.isString(key)
                    ? Collections.singletonList(config.getString(key)) : config.getStringList(key);
            commands = lines.stream().map(String::trim).filter(line -> !line.isEmpty()).collect(Collectors.toList());
            if (commands.isEmpty() || commands.stream().anyMatch(line ->
                    line.replace("[Console]", "").trim().isEmpty() || line.contains("\n") || line.contains("\r"))) {
                throw new IllegalArgumentException(path + "." + key + " needs a valid command");
            }
        } else {
            commands = Collections.emptyList();
        }
        dynamic = changes(name) || changes(owner) || lore.stream().anyMatch(ConfigItem::changes);
        String material = config.getString("material", provider == null ? "" : "PLAYER_HEAD");
        ItemStack parsed = MenuItems.resolve(material, data);
        if (parsed == null) warn("Unsupported material '" + material + "', using REDSTONE_BLOCK");
        base = parsed == null ? new ItemStack(Material.REDSTONE_BLOCK) : parsed;
    }

    private static boolean changes(String text) {
        return text.contains("%") || text.contains("{executor}");
    }

    public ItemStack icon(String id) {
        ItemStack item = base.clone();
        try {
            if (provider != null) {
                ItemStack external = Heads.external(provider, id);
                if (external != null && MenuItems.usable(external.getType())) item = external.clone();
                else warn(provider + " unavailable or unknown ID, using configured material");
            } else if (!id.isEmpty() && item.getItemMeta() instanceof SkullMeta) {
                item.setItemMeta(Heads.apply((SkullMeta) item.getItemMeta(), id));
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            warn("Could not load head, using configured material (" + error + ")");
        }
        item.setAmount(amount);
        if (glow || customData) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                try {
                    if (customData) MenuItems.model(meta, model);
                    if (glow) MenuItems.glow(meta);
                    item.setItemMeta(meta);
                } catch (RuntimeException | LinkageError error) {
                    warn("Unsupported item metadata (" + error + ")");
                }
            }
        }
        return item;
    }

    CompletableFuture<Profileable> prepareSkin(String owner, ItemStack icon) {
        if (provider != null || owner.isEmpty() || !(icon.getItemMeta() instanceof SkullMeta)) return null;
        try {
            return Heads.prepareOffline(owner);
        } catch (RuntimeException | LinkageError ex) {
            warn("Could not prepare offline skin (" + ex + ")");
            return null;
        }
    }

    public String owner(UnaryOperator<String> expand) {
        return expand.apply(owner).trim();
    }

    public ItemStack render(ItemStack icon, UnaryOperator<String> expand) {
        ItemStack item = icon.clone();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(expand.apply(name));
            meta.setLore(lore.stream().map(expand).collect(Collectors.toList()));
            item.setItemMeta(meta);
        }
        return item;
    }

    void warn(String reason) {
        if (!warned) Bukkit.getLogger().warning("[PunishGUI] " + path + " - " + reason);
        warned = true;
    }
}
