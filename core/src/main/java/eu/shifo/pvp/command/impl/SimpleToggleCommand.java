package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;
import eu.shifo.pvp.command.CommandManager;
import eu.shifo.pvp.command.SubCommand;
import java.util.List;
import org.bukkit.command.CommandSender;

/**
 * Toggle commands whose state lives in a plain {@code static} field: persist the
 * config key, apply through the matching {@link RandomKB} setter, then report.
 */
public abstract class SimpleToggleCommand extends SubCommand {
   protected SimpleToggleCommand(RandomKB plugin) {
      super(plugin);
   }

   /** Writes the value to {@code config.yml}. */
   protected abstract void persist(RandomKB plugin, boolean enabled);

   /** Applies the value through the appropriate {@code RandomKB} setter. */
   protected abstract void apply(RandomKB plugin, boolean enabled);

   /** The message text placed between the prefix and enabled/disabled. */
   protected abstract String message();

   /** Extra text appended after the state, for commands that carry a caveat. */
   protected String suffix() {
      return "";
   }

   public String usage() {
      return "/randomkb " + name() + " <enable or disable>";
   }

   public boolean execute(CommandSender sender, String[] args) {
      if (args.length > 2 || args.length < 2) {
         this.invalidUsage(sender);
         return true;
      }

      boolean enabled;
      if (args[1].equalsIgnoreCase("enable")) {
         enabled = true;
      } else if (args[1].equalsIgnoreCase("disable")) {
         enabled = false;
      } else {
         this.invalidUsage(sender);
         return true;
      }

      this.apply(this.plugin, enabled);
      this.persist(this.plugin, enabled);
      sender.sendMessage(this.prefix() + this.message() + (enabled ? " enabled" : " disabled") + this.suffix());
      return false;
   }

   public List<String> complete(CommandSender sender, String[] args) {
      if (args.length == 2) {
         return CommandManager.filter(CommandManager.toggleOptions(), args[1]);
      }

      return java.util.Collections.emptyList();
   }
}
