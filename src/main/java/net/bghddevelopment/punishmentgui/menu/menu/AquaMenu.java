package net.bghddevelopment.punishmentgui.menu.menu;

import lombok.Getter;
import lombok.Setter;
import net.bghddevelopment.punishmentgui.PunishGUI;
import net.bghddevelopment.punishmentgui.menu.slots.Slot;
import net.bghddevelopment.punishmentgui.utils.Color;
import net.bghddevelopment.punishmentgui.utils.VersionCheck;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public abstract class AquaMenu {
    protected final PunishGUI plugin = PunishGUI.getInstance();
    private final Map<Integer, Slot> slots = new LinkedHashMap<>();
    private Inventory inventory;
    private boolean pending;
    @Getter @Setter private boolean updateInTask;

    public abstract List<Slot> getSlots(Player player);
    public abstract String getName(Player player);

    private int prepare(Player player) {
        slots.clear();
        for (Slot slot : getSlots(player)) {
            slots.put(slot.getSlot(), slot);
            if (slot.getSlots() != null) {
                for (int index : slot.getSlots()) slots.put(index, slot);
            }
        }
        int max = slots.keySet().stream().mapToInt(Integer::intValue).max().orElse(0);
        return (max / 9 + 1) * 9;
    }

    public void open(Player player) {
        int size = prepare(player);
        String title = Color.title(getName(player), VersionCheck.current());
        inventory = Bukkit.createInventory(null, size, title);
        slots.forEach((index, slot) -> inventory.setItem(index, slot.getItem(player)));
        if (player.openInventory(inventory) != null && isViewing(player)) {
            plugin.getMenuManager().opened(player, this);
            onOpen(player);
        }
    }

    public boolean owns(Inventory top) {
        return inventory != null && inventory.equals(top);
    }

    public boolean isViewing(Player player) {
        return inventory != null && inventory.getViewers().contains(player);
    }

    public void refresh(Player player) {
        if (!isViewing(player)) {
            plugin.getMenuManager().closed(player, this);
            return;
        }
        slots.forEach((index, slot) -> {
            if (slot.dynamic()) {
                ItemStack item = slot.getItem(player);
                if (!Objects.equals(inventory.getItem(index), item)) inventory.setItem(index, item);
            }
        });
        updateInTask = slots.values().stream().anyMatch(Slot::dynamic);
    }

    public void update(Player player) {
        if (plugin.getMenuManager().current(player) != this || !isViewing(player)) return;
        if (prepare(player) != inventory.getSize()) {
            open(player);
            return;
        }
        inventory.clear();
        slots.forEach((index, slot) -> inventory.setItem(index, slot.getItem(player)));
    }

    public Slot getSlot(int index) {
        return slots.get(index);
    }

    public void queue(Player player, Runnable click) {
        if (pending) return;
        pending = true;
        Bukkit.getScheduler().runTask(plugin, () -> {
            try {
                if (plugin.getMenuManager().current(player) == this && player.isOnline()
                        && isViewing(player) && player.hasPermission("punish.use")) click.run();
            } finally {
                pending = false;
            }
        });
    }

    public void onOpen(Player player) {}
    public void onClose(Player player) {}
}
