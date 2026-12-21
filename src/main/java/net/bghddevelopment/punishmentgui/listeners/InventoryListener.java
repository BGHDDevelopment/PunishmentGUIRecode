package net.bghddevelopment.punishmentgui.listeners;

import lombok.RequiredArgsConstructor;
import net.bghddevelopment.punishmentgui.menu.MenuManager;
import net.bghddevelopment.punishmentgui.menu.menu.AquaMenu;
import net.bghddevelopment.punishmentgui.menu.slots.Slot;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;

@RequiredArgsConstructor
public final class InventoryListener implements Listener {
    private final MenuManager menus;

    @EventHandler(priority = EventPriority.HIGHEST)
    public void click(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        AquaMenu menu = menus.current(player);
        if (menu == null || !menu.owns(event.getInventory()) || event.isCancelled()) return;
        event.setCancelled(true);
        int index = event.getRawSlot();
        ClickType click = event.getClick();
        if (click != ClickType.LEFT && click != ClickType.RIGHT) return;
        if (index < 0 || index >= event.getInventory().getSize()) return;
        Slot slot = menu.getSlot(index);
        if (slot != null) menu.queue(player, () -> slot.onClick(player, index, click));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void drag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        AquaMenu menu = menus.current((Player) event.getWhoClicked());
        if (menu != null && menu.owns(event.getInventory())) event.setCancelled(true);
    }

    @EventHandler
    public void close(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        Player player = (Player) event.getPlayer();
        AquaMenu menu = menus.current(player);
        if (menu != null && menu.owns(event.getInventory())) menus.closed(player, menu);
    }

    @EventHandler
    public void quit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        AquaMenu menu = menus.current(player);
        if (menu != null) menus.closed(player, menu);
    }
}
