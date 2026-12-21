package net.bghddevelopment.punishmentgui;

import net.bghddevelopment.punishmentgui.commands.PunishmentCommand;
import net.bghddevelopment.punishmentgui.language.Language;
import net.bghddevelopment.punishmentgui.listeners.InventoryListener;
import net.bghddevelopment.punishmentgui.menu.MenuManager;
import net.bghddevelopment.punishmentgui.menu.handler.*;
import net.bghddevelopment.punishmentgui.menu.menu.AquaMenu;
import net.bghddevelopment.punishmentgui.utils.PlaceholderAPI;
import net.bghddevelopment.punishmentgui.utils.ServerFixture;
import org.bukkit.*;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitScheduler;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MenuTest {
    @TempDir Path dir;
    private MockedStatic<Bukkit> bukkit;
    private MockedStatic<PunishGUI> instance;
    private PunishGUI plugin;
    private final MenuManager menus = new MenuManager();
    private final InventoryListener listener = new InventoryListener(menus);
    private final Queue<Runnable> scheduled = new ArrayDeque<>();
    private final PunishmentCommand command = new PunishmentCommand();
    private final List<String> labels = new ArrayList<>();
    private final List<List<String>> lore = new ArrayList<>();
    private Inventory top;
    private Player staff;
    private String defaults;

    private static void set(Object object, String key, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(key);
        field.setAccessible(true);
        field.set(object, value);
    }

    @BeforeEach void setup() throws Exception {
        bukkit = ServerFixture.start();
        plugin = mock(PunishGUI.class, CALLS_REAL_METHODS);
        instance = mockStatic(PunishGUI.class);
        instance.when(PunishGUI::getInstance).thenReturn(plugin);
        set(plugin, "menuManager", menus);
        set(plugin, "placeholderAPI", new PlaceholderAPI(plugin));
        set(command, "plugin", plugin);
        doReturn(dir.toFile()).when(plugin).getDataFolder();
        doReturn(Logger.getLogger("MenuTest")).when(plugin).getLogger();
        bukkit.when(Bukkit::getLogger).thenReturn(Logger.getLogger("MenuTest"));
        BukkitScheduler scheduler = mock(BukkitScheduler.class);
        when(scheduler.runTask(eq(plugin), any(Runnable.class))).thenAnswer(call -> {
            scheduled.add(call.getArgument(1));
            return null;
        });
        bukkit.when(Bukkit::getScheduler).thenReturn(scheduler);
        ItemFactory factory = mock(ItemFactory.class);
        when(factory.getItemMeta(any(Material.class))).thenAnswer(call -> {
            ItemMeta meta = mock(ItemMeta.class);
            when(meta.clone()).thenReturn(meta);
            doAnswer(a -> labels.add(a.getArgument(0))).when(meta).setDisplayName(anyString());
            doAnswer(a -> lore.add(a.getArgument(0))).when(meta).setLore(anyList());
            return meta;
        });
        when(factory.isApplicable(any(ItemMeta.class), any(Material.class))).thenReturn(true);
        when(factory.asMetaFor(any(ItemMeta.class), any(Material.class))).thenAnswer(call -> call.getArgument(0));
        bukkit.when(Bukkit::getItemFactory).thenReturn(factory);
        bukkit.when(() -> Bukkit.createInventory(isNull(), anyInt(), anyString())).thenAnswer(call -> {
            Inventory inventory = mock(Inventory.class);
            int size = call.getArgument(1);
            when(inventory.getSize()).thenReturn(size);
            return inventory;
        });
        staff = viewer("Moderator");
        defaults = new String(Files.readAllBytes(new File("src/main/resources/settings.yml").toPath()), StandardCharsets.UTF_8);
        write("settings.yml", defaults);
        write("language.yml", "PUNISH:\n  USAGE: 'Custom usage'\n");
        assertTrue(plugin.reloadMenus());
    }

    private Player viewer(String name) {
        Player viewer = mock(Player.class);
        UUID id = UUID.randomUUID();
        when(viewer.getUniqueId()).thenReturn(id);
        when(viewer.getName()).thenReturn(name);
        when(viewer.getDisplayName()).thenReturn(name + "Display");
        when(viewer.isOnline()).thenReturn(true);
        when(viewer.hasPermission("punish.use")).thenReturn(true);
        bukkit.when(() -> Bukkit.getPlayer(id)).thenReturn(viewer);
        when(viewer.openInventory(any(Inventory.class))).thenAnswer(call -> {
            top = call.getArgument(0);
            when(top.getViewers()).thenReturn(Collections.singletonList(viewer));
            return mock(InventoryView.class);
        });
        doAnswer(call -> {
            AquaMenu menu = menus.current(viewer);
            if (menu != null) menus.closed(viewer, menu);
            return null;
        }).when(viewer).closeInventory();
        return viewer;
    }

    private void write(String file, String contents) throws Exception {
        Files.write(dir.resolve(file), contents.getBytes(StandardCharsets.UTF_8));
    }

    private InventoryClickEvent click(int slot, ClickType type) {
        InventoryClickEvent event = mock(InventoryClickEvent.class);
        when(event.getWhoClicked()).thenReturn(staff);
        when(event.getInventory()).thenReturn(top);
        when(event.getRawSlot()).thenReturn(slot - 1);
        when(event.getClick()).thenReturn(type);
        listener.click(event);
        return event;
    }

    @AfterEach void teardown() {
        Language.setConfig(null);
        if (instance != null) instance.close();
        if (bukkit != null) bukkit.close();
    }

    @Test void existingIpConflictNeverReassignsEitherSlot() throws Exception {
        String original = defaults.replace("slot: 8\n", "slot: 7\n");
        write("settings.yml", original);
        YamlConfiguration config = new YamlConfiguration();
        config.load(dir.resolve("settings.yml").toFile());
        CoreHandler first = new CoreHandler(plugin, config, true);
        assertFalse(first.getRoot().getItems().containsKey(6));
        assertFalse(first.getRoot().getItems().containsKey(7));
        assertEquals(7, config.getInt("menus.main-menu.items.IPBanItem.slot"));
        assertEquals(7, config.getInt("menus.main-menu.items.IPMuteItem.slot"));
        set(plugin, "coreHandler", first);
        assertFalse(plugin.reloadMenus());
        assertSame(first, plugin.getCoreHandler());
        assertArrayEquals(original.getBytes(StandardCharsets.UTF_8), Files.readAllBytes(dir.resolve("settings.yml")));
    }

    @Test void newDefaultsDispatchEachIpActionOnce() {
        command.onDefault(staff, new String[]{"First"});
        verify(click(8, ClickType.LEFT)).setCancelled(true);
        click(8, ClickType.LEFT);
        assertEquals(1, scheduled.size());
        scheduled.remove().run();
        verify(staff).performCommand("ipban First IPBAN -s");
        assertNull(menus.current(staff));
        command.onDefault(staff, new String[]{"Second"});
        click(7, ClickType.RIGHT);
        scheduled.remove().run();
        verify(staff).performCommand("ipmute Second IPMUTE -s");
        verify(staff, times(2)).performCommand(anyString());
    }

    @Test void failureRetainsOpenSessionBothFilesAndPreviousMenu() throws Exception {
        command.onDefault(staff, new String[]{"Target"});
        AquaMenu before = menus.current(staff);
        CoreHandler original = plugin.getCoreHandler();
        for (String invalid : Arrays.asList("menus: [", defaults.replace("slot: 8\n", "slot: 12\n"),
                defaults.replace("menu-size: 54", "menu-size: 55"), defaults.replace("slot: 14", "slot: 0"),
                defaults.replace("amount: 1", "amount: 0"), defaults.replace("{openmenu:main-menu}", "{openmenu:missing}"),
                defaults.replace("action: \"\"", "action: \"{openmenu:missing}\""))) {
            write("settings.yml", invalid);
            write("language.yml", "PUNISH:\n  USAGE: 'New usage'\n");
            assertFalse(plugin.reloadMenus());
            assertSame(before, menus.current(staff));
            assertSame(original, plugin.getCoreHandler());
            assertEquals("Custom usage", Language.PUNISH_USAGE.toString());
        }
        write("settings.yml", defaults);
        write("language.yml", "broken: [");
        assertFalse(plugin.reloadMenus());
        assertSame(original, plugin.getCoreHandler());
        write("language.yml", "PUNISH:\n  USAGE: 'New usage'\n");
        assertTrue(plugin.reloadMenus());
        assertNull(menus.current(staff));
        assertEquals("New usage", Language.PUNISH_USAGE.toString());
    }

    @Test void otherConflictsDisableOnlyTheAmbiguousSlotOnFirstLoad() throws Exception {
        YamlConfiguration config = new YamlConfiguration();
        config.loadFromString(defaults.replace("slot: 8\n", "slot: 12\n"));
        CoreHandler first = new CoreHandler(plugin, config, true);
        assertFalse(first.getRoot().getItems().containsKey(11));
        assertTrue(first.getRoot().getItems().containsKey(6));
    }

    @Test void cancelsDragAndUnsafeClicksAndIgnoresUnrelatedInventories() {
        command.onDefault(staff, new String[]{"Target"});
        for (ClickType type : Arrays.asList(ClickType.SHIFT_LEFT, ClickType.NUMBER_KEY, ClickType.DOUBLE_CLICK, ClickType.DROP)) {
            verify(click(7, type)).setCancelled(true);
        }
        verify(click(55, ClickType.LEFT)).setCancelled(true);
        InventoryDragEvent drag = mock(InventoryDragEvent.class);
        when(drag.getWhoClicked()).thenReturn(staff);
        when(drag.getInventory()).thenReturn(top);
        listener.drag(drag);
        verify(drag).setCancelled(true);
        top = mock(Inventory.class);
        verify(click(7, ClickType.LEFT), never()).setCancelled(anyBoolean());
        assertTrue(scheduled.isEmpty());
    }

    @Test void invalidArgumentsAndStaleClicksNeverReassignOrExecute() {
        command.onDefault(staff, new String[]{"First"});
        click(7, ClickType.LEFT);
        command.onDefault(staff, new String[]{"Second"});
        scheduled.remove().run();
        for (String[] args : new String[][]{{"a","b"}, {}, {"bad name"}, {"abcdefghijklmnopq"}}) {
            command.onDefault(staff, args);
        }
        verify(staff, times(2)).openInventory(any(Inventory.class));
        verify(staff, times(2)).sendMessage("Custom usage");
        click(7, ClickType.LEFT);
        when(staff.hasPermission("punish.use")).thenReturn(false);
        scheduled.remove().run();
        verify(staff, never()).performCommand(anyString());
    }

    @Test void independentlyRendersNamesLoreAndTargets() throws Exception {
        String config = defaults.replace("&a&lIP Mute", "{target} {executor}").replace("&cIP MUTE", "{player}");
        write("settings.yml", config);
        assertTrue(plugin.reloadMenus());
        Player other = viewer("Other");
        command.onDefault(staff, new String[]{"Alice"});
        click(7, ClickType.LEFT);
        command.onDefault(other, new String[]{"Bob"});
        scheduled.remove().run();
        verify(staff).performCommand("ipmute Alice IPMUTE -s");
        assertTrue(labels.contains("Alice ModeratorDisplay"));
        assertTrue(labels.contains("Bob OtherDisplay"));
        assertTrue(lore.stream().anyMatch(lines -> lines.contains("Alice")));
        assertTrue(lore.stream().anyMatch(lines -> lines.contains("Bob")));
    }

    @Test void consoleOverridesAndSubmenusKeepTarget() throws Exception {
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);
        bukkit.when(Bukkit::getConsoleSender).thenReturn(console);
        String config = defaults.replace("ipmute {player} IPMUTE -s", "[Console] warn {target} {executor}")
                .replace("action: \"\"", "action: \"{openmenu:second}\"")
                + "\n  second:\n    name: second\n    menu-title: '{target}'\n    menu-size: 9\n    items:\n"
                + "      one:\n        slot: 1\n        material: PAPER\n        command:\n          enabled: true\n          execute: ['warn {player}']\n";
        write("settings.yml", config);
        assertTrue(plugin.reloadMenus());
        command.onDefault(staff, new String[]{"Alice"});
        click(7, ClickType.LEFT);
        scheduled.remove().run();
        bukkit.verify(() -> Bukkit.dispatchCommand(console, "warn Alice Moderator"));
        assertEquals(9, top.getSize());
        click(1, ClickType.LEFT);
        scheduled.remove().run();
        verify(staff).performCommand("warn Alice");
        write("settings.yml", defaults.replace("ConsoleRunsCommands: false", "ConsoleRunsCommands: true"));
        assertTrue(plugin.reloadMenus());
        command.onDefault(staff, new String[]{"Bob"});
        click(8, ClickType.RIGHT);
        scheduled.remove().run();
        bukkit.verify(() -> Bukkit.dispatchCommand(console, "ipban Bob IPBAN -s"));
    }
}
