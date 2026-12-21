package net.bghddevelopment.punishmentgui.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import net.bghddevelopment.punishmentgui.PunishGUI;
import net.bghddevelopment.punishmentgui.language.Language;
import org.bukkit.command.CommandSender;

@CommandAlias("punishreload|reloadpunish")
@CommandPermission("punish.admin")
@Description("Reloads the PunishGUI menu.")
public class PunishmentGUIReloadCommand extends BaseCommand {
    @Dependency private PunishGUI plugin;

    @Default
    public void onDefault(CommandSender sender) {
        sender.sendMessage((plugin.reloadMenus() ? Language.RELOADED : Language.RELOAD_FAILED).toString());
    }
}
