package eu.shifo.pvp.command;

import eu.shifo.pvp.RandomKB;
import eu.shifo.pvp.command.impl.ReloadCommand;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.*;
import java.util.logging.Logger;

public final class CommandManager {
    public static final String PERMISSION = "randomkb.command";
    public static final String PERMISSION_PREFIX = PERMISSION + ".";
    public static final String PREFIX = ChatColor.BLUE + "[RandomKB] " + ChatColor.YELLOW;

    private final List<SubCommand> commands = new ArrayList<SubCommand>();
    private final Map<String, SubCommand> lookup = new LinkedHashMap<String, SubCommand>();

    public CommandManager() {
        register(new ReloadCommand());
    }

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

    private void register(SubCommand command) {
        commands.add(command);
        lookup.put(command.name().toLowerCase(Locale.ROOT), command);
        for (String alias : command.aliases()) {
            lookup.put(alias.toLowerCase(Locale.ROOT), command);
        }
    }

    /**
     * Handles {@code /randomkb} execution.
     */
    public boolean handle(CommandSender sender, String[] args) {
        if (args.length == 0) {
            if (sender.hasPermission(PERMISSION)) {
                sender.sendMessage(usage());
            }
            return true;
        }

        SubCommand command = lookup.get(args[0].toLowerCase(Locale.ROOT));
        if (command == null) {
            if (sender.hasPermission(PERMISSION)) {
                sender.sendMessage(usage());
            }
            return true;
        }

        if (!sender.hasPermission(command.permission())) {
            sender.sendMessage(PREFIX + "You do not have permission to use this command.");
            return true;
        }

        return command.execute(sender, args);
    }

    public List<String> complete(CommandSender sender, String[] args) {
        if (args.length == 0) {
            return Collections.emptyList();
        }

        if (args.length == 1) {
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

    public boolean canRunAny(CommandSender sender) {
        for (SubCommand command : commands) {
            if (sender.hasPermission(command.permission())) {
                return true;
            }
        }
        return sender.hasPermission(PERMISSION);
    }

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
}
