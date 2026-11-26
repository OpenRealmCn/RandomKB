package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;
import eu.shifo.pvp.command.SubCommand;
import org.bukkit.command.CommandSender;

public class ReloadCommand extends SubCommand {
    public ReloadCommand() {
    }

    public String name() {
        return "reload";
    }

    public String usage() {
        return "/randomkb reload";
    }

    public boolean execute(CommandSender sender, String[] args) {
        try {
            RandomKB.getInstance().getConfigManager().load();
            sender.sendMessage(this.prefix() + "Configuration reloaded.");
        } catch (Exception e) {
            sender.sendMessage(this.prefix() + "Configuration reload failed.");
            e.printStackTrace();
        }
        return true;
    }
}
