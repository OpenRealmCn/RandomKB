package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;
import eu.shifo.pvp.command.SubCommand;
import java.util.Arrays;
import java.util.List;
import org.bukkit.command.CommandSender;

/** Shared completion helpers for the numeric knockback commands. */
public abstract class RangeCommand extends SubCommand {
   protected RangeCommand(RandomKB plugin) {
      super(plugin);
   }

   /** The current value for the given absolute argument index (1-based below args[0]). */
   protected abstract double currentValue(int index);

   /**
    * Suggests the current value for each numeric slot, so an admin can see the
    * existing setting while tabbing. Nothing is suggested beyond the last slot.
    */
   protected List<String> completeNumber(CommandSender sender, String[] args, int slots) {
      int slot = args.length - 1;
      if (slot < 1 || slot > slots) {
         return java.util.Collections.emptyList();
      }

      return eu.shifo.pvp.command.CommandManager.filter(
         java.util.Collections.singletonList(String.valueOf(this.currentValue(slot))), args[args.length - 1]);
   }

   protected static boolean isNumber(String value) {
      try {
         Double.parseDouble(value);
         return true;
      } catch (NumberFormatException ignored) {
         return false;
      }
   }

   protected static double parse(String value) {
      return org.bukkit.util.NumberConversions.toDouble(value);
   }

   protected static List<String> options(String... values) {
      return Arrays.asList(values);
   }
}
