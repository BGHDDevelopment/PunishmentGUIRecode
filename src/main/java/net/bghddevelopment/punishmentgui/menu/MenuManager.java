package net.bghddevelopment.punishmentgui.menu;

import net.bghddevelopment.punishmentgui.menu.menu.AquaMenu;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class MenuManager {
    private final Map<UUID, AquaMenu> open = new HashMap<>();

    public AquaMenu current(Player player) {
        return open.get(player.getUniqueId());
    }

    public void opened(Player player, AquaMenu menu) {
        open.put(player.getUniqueId(), menu);
    }

    public void closed(Player player, AquaMenu menu) {
        if (open.remove(player.getUniqueId(), menu)) menu.onClose(player);
    }

    public void refresh() {
        for (UUID id : new ArrayList<>(open.keySet())) {
            AquaMenu menu = open.get(id);
            if (menu == null || !menu.isUpdateInTask()) continue;
            Player player = Bukkit.getPlayer(id);
            if (player == null) open.remove(id);
            else menu.refresh(player);
        }
    }

    public void closeAll() {
        for (UUID id : new ArrayList<>(open.keySet())) {
            Player player = Bukkit.getPlayer(id);
            AquaMenu menu = open.get(id);
            if (player != null && menu != null && menu.isViewing(player)) player.closeInventory();
        }
        open.clear();
    }
}
