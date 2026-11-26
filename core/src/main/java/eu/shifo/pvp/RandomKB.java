package eu.shifo.pvp;

import eu.shifo.pvp.command.CommandManager;
import eu.shifo.pvp.config.ConfigManager;
import eu.shifo.pvp.v1_8_R3.KnockbackEvent;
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
        
        if (Bukkit.getVersion().contains("1.8")) {
            Bukkit.getPluginManager().registerEvents(new KnockbackEvent(), this);
        } else if (Bukkit.getVersion().contains("1.9")) {
            Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_9_R2.KnockbackEvent(), this);
        } else if (Bukkit.getVersion().contains("1.10")) {
            Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_10_R1.KnockbackEvent(), this);
        } else if (Bukkit.getVersion().contains("1.11")) {
            Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_11_R1.KnockbackEvent(), this);
        } else if (Bukkit.getVersion().contains("1.12")) {
            Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_12_R1.KnockbackEvent(), this);
        } else if (Bukkit.getVersion().contains("1.13")) {
            Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_13_R2.KnockbackEvent(), this);
        } else if (Bukkit.getVersion().contains("1.14")) {
            Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_14_R1.KnockbackEvent(), this);
        } else if (Bukkit.getVersion().contains("1.15")) {
            Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_15_R1.KnockbackEvent(), this);
        } else if (Bukkit.getVersion().contains("1.16")) {
            Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_16_R3.KnockbackEvent(), this);
        } else if (Bukkit.getVersion().contains("1.17")) {
            Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_17_R1.KnockbackEvent(), this);
        } else if (Bukkit.getVersion().contains("1.18")) {
            Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_18_R2.KnockbackEvent(), this);
        } else if (Bukkit.getVersion().contains("1.19")) {
            Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_19_R1.KnockbackEvent(), this);
        }
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return this.commandManager.handle(sender, args);
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return this.commandManager.complete(sender, args);
    }
}
