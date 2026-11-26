package eu.shifo.pvp.command;

import eu.shifo.pvp.RandomKB;
import eu.shifo.pvp.command.impl.AirKnockbackCommand;
import eu.shifo.pvp.command.impl.BetterSprintCommand;
import eu.shifo.pvp.command.impl.BetterSprintReductionOnAllKbCommand;
import eu.shifo.pvp.command.impl.BetterSprintStatusResetCommand;
import eu.shifo.pvp.command.impl.DeltaKnockbackCommand;
import eu.shifo.pvp.command.impl.DistanceKbCommand;
import eu.shifo.pvp.command.impl.DoNotGoBackToOldVelocityCommand;
import eu.shifo.pvp.command.impl.KnockbackResistanceCommand;
import eu.shifo.pvp.command.impl.ReloadCommand;
import eu.shifo.pvp.command.impl.SetDistKbFrictionCommand;
import eu.shifo.pvp.command.impl.SetFrictionKbCommand;
import eu.shifo.pvp.command.impl.SetHorKbCommand;
import eu.shifo.pvp.command.impl.SetVerKbCommand;
import eu.shifo.pvp.command.impl.UseTrigonometryOnAllKbCommand;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

/**
 * Dispatches {@code /randomkb <sub> ...} to the matching {@link SubCommand} and
 * answers tab completion.
 *
 * <p>Registration order is significant: {@link #usage()} reproduces the original
 * single-method listing byte for byte, so keep the order below unchanged.
 */
public final class CommandManager {
   /** Root permission: gates the bare {@code /randomkb} listing. */
   public static final String PERMISSION = "randomkb.command";
   /** Prefix for the per-subcommand nodes, e.g. {@code randomkb.command.sethorkb}. */
   public static final String PERMISSION_PREFIX = PERMISSION + ".";
   public static final String PREFIX = ChatColor.BLUE + "[RandomKB] " + ChatColor.YELLOW;

   private final List<SubCommand> commands = new ArrayList<SubCommand>();
   private final Map<String, SubCommand> lookup = new LinkedHashMap<String, SubCommand>();

   public CommandManager(RandomKB plugin) {
      register(new SetHorKbCommand(plugin));
      register(new SetVerKbCommand(plugin));
      register(new SetFrictionKbCommand(plugin));
      register(new SetDistKbFrictionCommand(plugin));
      register(new DistanceKbCommand(plugin));
      register(new AirKnockbackCommand(plugin));
      register(new BetterSprintCommand(plugin));
      register(new BetterSprintReductionOnAllKbCommand(plugin));
      register(new BetterSprintStatusResetCommand(plugin));
      register(new UseTrigonometryOnAllKbCommand(plugin));
      register(new DeltaKnockbackCommand(plugin));
      register(new KnockbackResistanceCommand(plugin));
      register(new DoNotGoBackToOldVelocityCommand(plugin));
      register(new ReloadCommand(plugin));
   }

   private void register(SubCommand command) {
      commands.add(command);
      lookup.put(command.name().toLowerCase(Locale.ROOT), command);
      for (String alias : command.aliases()) {
         lookup.put(alias.toLowerCase(Locale.ROOT), command);
      }
   }

   /** Handles {@code /randomkb} execution. */
   public boolean handle(CommandSender sender, String[] args) {
      if (args.length == 0) {
         // The bare listing is the only thing gated on the root node.
         if (sender.hasPermission(PERMISSION)) {
            sender.sendMessage(usage());
         }
         return true;
      }

      SubCommand command = lookup.get(args[0].toLowerCase(Locale.ROOT));
      if (command == null) {
         if (sender.hasPermission(PERMISSION)) {
            sender.sendMessage(usage());
            return false;
         }
         return true;
      }

      if (!sender.hasPermission(command.permission())) {
         sender.sendMessage(PREFIX + "You do not have permission to use this command.");
         return true;
      }

      return command.execute(sender, args);
   }

   /** Handles tab completion for {@code /randomkb}. */
   public List<String> complete(CommandSender sender, String[] args) {
      if (args.length == 0) {
         return Collections.emptyList();
      }

      if (args.length == 1) {
         // Only list commands this sender may actually run.
         List<String> options = new ArrayList<String>();
         for (SubCommand command : commands) {
            if (sender.hasPermission(command.permission())) {
               options.addAll(command.aliases());
               options.add(command.name());
            }
         }
         return filter(options, args[0]);
      }

      SubCommand command = lookup.get(args[0].toLowerCase(Locale.ROOT));
      if (command == null || !sender.hasPermission(command.permission())) {
         return Collections.emptyList();
      }

      return command.complete(sender, args);
   }

   /** Whether the sender may run at least one subcommand; used to decide if the root listing shows. */
   public boolean canRunAny(CommandSender sender) {
      for (SubCommand command : commands) {
         if (sender.hasPermission(command.permission())) {
            return true;
         }
      }
      return sender.hasPermission(PERMISSION);
   }

   /** The legacy help text listing every registered command, in registration order. */
   public String usage() {
      StringBuilder builder = new StringBuilder(PREFIX).append("Available commands: \n");
      for (int i = 0; i < commands.size(); i++) {
         builder.append(ChatColor.BLUE).append('/').append(ChatColor.YELLOW).append("randomkb ").append(commands.get(i).name());
         if (i < commands.size() - 1) {
            builder.append(" \n");
         }
      }
      return builder.toString();
   }

   /** Case-insensitive prefix filter used by every completion path. */
   public static List<String> filter(Collection<String> options, String token) {
      String lower = token == null ? "" : token.toLowerCase(Locale.ROOT);
      List<String> matches = new ArrayList<String>();
      for (String option : options) {
         if (option.toLowerCase(Locale.ROOT).startsWith(lower) && !matches.contains(option)) {
            matches.add(option);
         }
      }
      return matches;
   }

   public static List<String> toggleOptions() {
      return java.util.Arrays.asList("enable", "disable");
   }
}
