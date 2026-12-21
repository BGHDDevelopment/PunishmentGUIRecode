package net.bghddevelopment.punishmentgui.language;

import lombok.Getter;
import net.bghddevelopment.punishmentgui.utils.Color;
import net.bghddevelopment.punishmentgui.utils.ConfigFile;

@Getter
public enum Language {
    PUNISH_USAGE("PUNISH.USAGE", "&cUse Like: /punish <target>"),
    PUNISH_NAME_ERROR("PUNISH.NAME-ERROR", "&cThat player name is invalid!"),
    CONSOLE_ERROR("PUNISH.COMMAND-CONSOLE", "&cConsole cannot use this command!"),
    RELOADED("PUNISH.RELOAD", "&aPlugin files have been reloaded!"),
    RELOAD_FAILED("PUNISH.RELOAD-FAILED", "&cReload failed. Previous settings kept. Check the console."),
    MENU_ERROR("PUNISH.MENU-ERROR", "&cThe punishment menu is unavailable. Check the console.");

    private final String path;
    private final String value;
    private static ConfigFile config;

    Language(String path, String value) {
        this.path = path;
        this.value = value;
    }

    public static void setConfig(ConfigFile next) {
        config = next;
    }

    @Override
    public String toString() {
        String text = config == null ? value : config.getString(path, value);
        return Color.translate(text.replace("{0}", "\n").replace("|", "\u2503"));
    }
}
