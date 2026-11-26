package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;
import eu.shifo.pvp.command.CommandManager;
import eu.shifo.pvp.command.SubCommand;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;

/**
 * {@code /randomkb distancekb <enable or disable>}.
 *
 * <p>Deliberately does not error on an unrecognized value: the original
 * implementation only flipped the flag for {@code enable}/{@code disable} and
 * still reported the resulting state, so {@code /randomkb distancekb foo} says
 * "disabled" rather than showing usage. That behavior is preserved.
 */
public class DistanceKbCommand extends SubCommand {
   public DistanceKbCommand(RandomKB plugin) {
      super(plugin);
   }

   public String name() {
      return "distancekb";
   }

   public String usage() {
      return "/randomkb distancekb <enable or disable>";
   }

   public boolean execute(CommandSender sender, String[] args) {
      if (args.length > 2 || args.length < 2) {
         this.invalidUsage(sender);
         return true;
      }

      if (args[1].equalsIgnoreCase("enable")) {
         RandomKB.setDistanceKBEnabled(true);
      }

      if (args[1].equalsIgnoreCase("disable")) {
         RandomKB.setDistanceKBEnabled(false);
      }

      boolean enabled = RandomKB.isDistanceKBEnabled();
      this.plugin.configManager().set("knockback-vertical.EnableDistanceKB", enabled);
      sender.sendMessage(this.prefix() + "DistanceKB has been " + (enabled ? "enabled" : "disabled"));
      return false;
   }

   public List<String> complete(CommandSender sender, String[] args) {
      if (args.length == 2) {
         return CommandManager.filter(CommandManager.toggleOptions(), args[1]);
      }

      return Collections.emptyList();
   }
}
