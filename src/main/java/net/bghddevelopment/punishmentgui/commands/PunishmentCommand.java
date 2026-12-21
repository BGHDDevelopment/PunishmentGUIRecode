package net.bghddevelopment.punishmentgui.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import net.bghddevelopment.punishmentgui.PunishGUI;
import net.bghddevelopment.punishmentgui.language.Language;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("punish|punishment")
@CommandPermission("punish.use")
@Description("Opens the punish menu for a specified player.")
@Conditions("noconsole")
public class PunishmentCommand extends BaseCommand {
    @Dependency private PunishGUI plugin;

    @Default
    @CommandCompletion("@players")
    public void onDefault(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Language.CONSOLE_ERROR.toString());
            return;
        }
        Player player = (Player) sender;
        if (args.length != 1) {
            player.sendMessage(plugin.getPlaceholderAPI().translate(player, Language.PUNISH_USAGE.toString()));
            return;
        }
        if (!args[0].matches("[A-Za-z0-9_.][A-Za-z0-9_.-]{0,15}")) {
            player.sendMessage(plugin.getPlaceholderAPI().translate(player, Language.PUNISH_NAME_ERROR.toString()));
            return;
        }
        if (plugin.getCoreHandler() == null) {
            player.sendMessage(Language.MENU_ERROR.toString());
            return;
        }
        plugin.getCoreHandler().getRoot().getMenu(args[0]).open(player);
    }
}
