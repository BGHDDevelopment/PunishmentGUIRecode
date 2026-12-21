package net.bghddevelopment.punishmentgui.utils;

import net.bghddevelopment.punishmentgui.PunishGUI;
import org.bukkit.entity.Player;

public final class PlaceholderAPI extends Manager {
    private boolean warned;

    public PlaceholderAPI(PunishGUI plugin) {
        super(plugin);
    }

    public String translate(Player player, String source) {
        String text = source.replace("|", "\u2503");
        if (text.contains("%") && plugin.getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                String expanded = Expansion.apply(player, text);
                if (expanded != null) text = expanded;
            } catch (RuntimeException | LinkageError ex) {
                if (!warned) plugin.getLogger().warning("PlaceholderAPI expansion failed - " + ex);
                warned = true;
            }
        }
        return Color.translate(text);
    }

    private static final class Expansion {
        static String apply(Player player, String text) {
            return me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, text);
        }
    }
}
