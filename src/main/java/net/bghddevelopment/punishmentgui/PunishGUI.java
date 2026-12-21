package net.bghddevelopment.punishmentgui;

import co.aikar.commands.BukkitCommandManager;
import co.aikar.commands.ConditionFailedException;
import lombok.Getter;
import net.bghddevelopment.punishmentgui.commands.PunishmentCommand;
import net.bghddevelopment.punishmentgui.commands.PunishmentGUIReloadCommand;
import net.bghddevelopment.punishmentgui.language.Language;
import net.bghddevelopment.punishmentgui.listeners.InventoryListener;
import net.bghddevelopment.punishmentgui.menu.MenuManager;
import net.bghddevelopment.punishmentgui.menu.handler.CoreHandler;
import net.bghddevelopment.punishmentgui.utils.*;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public final class PunishGUI extends JavaPlugin {
    @Getter private static PunishGUI instance;
    private ConfigFile settingsFile;
    private CoreHandler coreHandler;
    private final MenuManager menuManager = new MenuManager();
    private final PlaceholderAPI placeholderAPI = new PlaceholderAPI(this);
    private BukkitCommandManager commands;

    @Override
    public void onEnable() {
        instance = this;
        VersionCheck server = VersionCheck.current();
        if (!server.supported()) getLogger().warning("Minecraft " + server
                + " is a preview or outside the supported range 1.8–26.4.1. Using available features.");
        reloadMenus();
        commands = new BukkitCommandManager(this);
        commands.getCommandConditions().addCondition("noconsole", context -> {
            if (!context.getIssuer().isPlayer()) throw new ConditionFailedException(Language.CONSOLE_ERROR.toString());
        });
        commands.registerCommand(new PunishmentCommand());
        commands.registerCommand(new PunishmentGUIReloadCommand());
        getServer().getPluginManager().registerEvents(new InventoryListener(menuManager), this);
        Bukkit.getScheduler().runTaskTimer(this, menuManager::refresh, 20L, 20L);
        new Metrics(this, 5694);
        if (settingsFile != null && settingsFile.getBoolean("CheckForUpdates")) UpdateChecker.check(this);
    }

    public boolean reloadMenus() {
        ConfigFile settings, language;
        CoreHandler menus;
        try {
            settings = new ConfigFile(this, "settings.yml");
            language = new ConfigFile(this, "language.yml");
            for (Language key : Language.values()) {
                if (language.contains(key.getPath()) && !language.isString(key.getPath())) {
                    throw new IllegalArgumentException("language.yml - invalid text at " + key.getPath());
                }
            }
            menus = new CoreHandler(this, settings, coreHandler == null);
        } catch (RuntimeException ex) {
            getLogger().severe("Unable to load PunishGUI configuration - " + ex.getMessage());
            return false;
        }
        menuManager.closeAll();
        settingsFile = settings;
        Language.setConfig(language);
        coreHandler = menus;
        getLogger().info("Loaded punishment menus.");
        return true;
    }

    @Override
    public void onDisable() {
        menuManager.closeAll();
        if (commands != null) commands.unregisterCommands();
        Language.setConfig(null);
        instance = null;
    }
}
