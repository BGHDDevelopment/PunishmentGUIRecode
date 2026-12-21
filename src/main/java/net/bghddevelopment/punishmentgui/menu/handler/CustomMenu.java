package net.bghddevelopment.punishmentgui.menu.handler;

import com.cryptomorin.xseries.profiles.objects.Profileable;
import net.bghddevelopment.punishmentgui.utils.Heads;
import java.util.concurrent.CompletableFuture;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.bghddevelopment.punishmentgui.menu.menu.AquaMenu;
import net.bghddevelopment.punishmentgui.menu.slots.Slot;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

@RequiredArgsConstructor
public final class CustomMenu {
    private final String title;
    private final int size;
    @Getter private final Map<Integer, ConfigItem> items;
    private final ConfigItem filler;

    public AquaMenu getMenu(String target) {
        return new Session(target);
    }

    private final class Session extends AquaMenu {
        private final String target;

        private Session(String target) {
            this.target = target;
            setUpdateInTask(items.values().stream().anyMatch(ConfigItem::isDynamic)
                    || (filler != null && filler.isDynamic()));
        }

        private String display(Player player, String text) {
            return plugin.getPlaceholderAPI().translate(player, text.replace("{player}", target)
                    .replace("{target}", target).replace("{executor}", player.getDisplayName()));
        }

        @Override public String getName(Player player) {
            return display(player, title);
        }

        @Override public List<Slot> getSlots(Player player) {
            List<Slot> result = new ArrayList<>();
            for (int index = 0; index < size; index++) {
                ConfigItem item = items.getOrDefault(index, filler);
                if (item != null || index == size - 1) result.add(new MenuSlot(index, item));
            }
            return result;
        }

        @RequiredArgsConstructor
        private final class MenuSlot extends Slot {
            @Getter private final int slot;
            private final ConfigItem item;
            private String owner;
            private ItemStack icon;
            private CompletableFuture<Profileable> skin;

            @Override public boolean dynamic() {
                return skin != null || (item != null && item.isDynamic());
            }

            @Override public ItemStack getItem(Player viewer) {
                if (item == null) return null;
                UnaryOperator<String> expand = text -> display(viewer, text);
                String id = item.owner(expand);
                if (!id.equals(owner)) {
                    icon = item.icon(id);
                    owner = id;
                    skin = item.prepareSkin(id, icon);
                    if (skin != null) setUpdateInTask(true);
                }
                if (skin != null && skin.isDone()) {
                    try {
                        Heads.finish(icon, skin);
                    } catch (RuntimeException | LinkageError ex) {
                        item.warn("Could not apply skin (" + ex + ")");
                    }
                    skin = null;
                }
                return item.render(icon, expand);
            }

            @Override public void onClick(Player player, int index, ClickType type) {
                if (item == null || item == filler) return;
                boolean console = plugin.getSettingsFile().getBoolean("ConsoleRunsCommands");
                for (String line : item.getCommands()) {
                    boolean asConsole = console || line.contains("[Console]");
                    String command = line.replace("[Console]", "").trim()
                            .replace("{player}", target).replace("{target}", target)
                            .replace("{executor}", player.getName());
                    if (asConsole) Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
                    else player.performCommand(command);
                }
                if (item.getMessage() != null) {
                    player.sendMessage(display(player, item.getMessage().replace("{player}", player.getName())));
                }
                if (plugin.getMenuManager().current(player) != Session.this || !isViewing(player)) return;
                if (item.getSubmenu() != null) {
                    plugin.getCoreHandler().find(item.getSubmenu()).getMenu(target).open(player);
                } else if (item.isCloseMenu()) {
                    player.closeInventory();
                }
            }
        }
    }
}
