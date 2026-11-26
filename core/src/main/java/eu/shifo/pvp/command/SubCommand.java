package eu.shifo.pvp.command;

import eu.shifo.pvp.RandomKB;
import org.bukkit.command.CommandSender;

import java.util.Collections;
import java.util.List;

/**
 * One secondary command under {@code /randomkb}.
 *
 * <p>Each implementation is responsible for its own argument validation, its
 * config persistence and its tab completion. Commands receive the raw
 * {@code args} array with {@code args[0]} being the command name.
 */
public abstract class SubCommand {

    protected SubCommand() {

    }

    public abstract String name();

    public String permission() {
        return CommandManager.PERMISSION_PREFIX + this.name();
    }

    public List<String> aliases() {
        return Collections.emptyList();
    }

    public abstract String usage();

    public abstract boolean execute(CommandSender sender, String[] args);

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
