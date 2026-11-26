package eu.shifo.pvp;

import eu.shifo.pvp.command.CommandManager;
import eu.shifo.pvp.config.ConfigManager;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Random;

@Getter
public class RandomKB extends JavaPlugin implements TabCompleter {
    @Getter
    private static RandomKB instance;

    private CommandManager commandManager;
    private ConfigManager configManager;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager();
        try {
            this.configManager.load();
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.commandManager = new CommandManager();
        PluginCommand randomkb = this.getCommand("randomkb");
        if (randomkb != null) {
            randomkb.setTabCompleter(this);
        }
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return this.commandManager.handle(sender, args);
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return this.commandManager.complete(sender, args);
    }
}
