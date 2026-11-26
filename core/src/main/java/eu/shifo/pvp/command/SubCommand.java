package eu.shifo.pvp.command;

import eu.shifo.pvp.RandomKB;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;

/**
 * One secondary command under {@code /randomkb}.
 *
 * <p>Each implementation is responsible for its own argument validation, its
 * config persistence and its tab completion. Commands receive the raw
 * {@code args} array with {@code args[0]} being the command name.
 */
public abstract class SubCommand {
   protected final RandomKB plugin;

   protected SubCommand(RandomKB plugin) {
      this.plugin = plugin;
   }

   /** The literal used after {@code /randomkb}. */
   public abstract String name();

   /**
    * Permission required to run (and see) this command.
    *
    * <p>Each subcommand gets its own node so individual commands can be granted
    * separately. All nodes are declared in {@code plugin.yml} with
    * {@code default: op}, which is what makes {@code randomkb.command.*} wildcard
    * grants resolve for non-ops.
    */
   public String permission() {
      return CommandManager.PERMISSION_PREFIX + this.name();
   }

   public List<String> aliases() {
      return Collections.emptyList();
   }

   /** Message shown when the argument count or values are wrong. */
   public abstract String usage();

   /**
    * Runs the command.
    *
    * @return the value handed back to Bukkit from {@code onCommand}. The original
    *         implementation returned {@code false} from most branches, so the
    *         subclasses mirror that rather than forcing {@code true}.
    */
   public abstract boolean execute(CommandSender sender, String[] args);

   /** Tab completion for this command; {@code args[0]} is the command name. */
   public List<String> complete(CommandSender sender, String[] args) {
      return Collections.emptyList();
   }

   protected String prefix() {
      return CommandManager.PREFIX;
   }

   protected void invalidUsage(CommandSender sender) {
      sender.sendMessage(prefix() + "Invalid usage, check syntax: " + usage());
   }
}
