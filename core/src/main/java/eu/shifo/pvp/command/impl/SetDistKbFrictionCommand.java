package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;
import java.util.List;
import org.bukkit.command.CommandSender;

public class SetDistKbFrictionCommand extends RangeCommand {
   public SetDistKbFrictionCommand(RandomKB plugin) {
      super(plugin);
   }

   public String name() {
      return "setdistkbfriction";
   }

   public String usage() {
      return "/randomkb setdistkbfriction <DistKBFrictionMin> <DistKBFrictionMax>";
   }

   protected double currentValue(int index) {
      switch (index) {
         case 1:
            return RandomKB.getDistanceKBFrictionMin();
         case 2:
            return RandomKB.getDistanceKBFrictionMax();
         default:
            return 0.0;
      }
   }

   public boolean execute(CommandSender sender, String[] args) {
      if (args.length > 3 || args.length < 3) {
         this.invalidUsage(sender);
         return true;
      }

      if (!RandomKB.isDistanceKBEnabled()) {
         sender.sendMessage(this.prefix() + "DistanceKB is disabled, enable it with '/randomkb distancekb <enable or disable>' ");
         return true;
      }

      double min = parse(args[1]);
      double max = parse(args[2]);
      RandomKB.setDistanceKBFrictionRange(min, max);
      this.plugin.configManager().set("knockback-vertical.DistanceKBFrictionMin", min);
      this.plugin.configManager().set("knockback-vertical.DistanceKBFrictionMax", max);
      sender.sendMessage(this.prefix() + "Succesfuly updated distancekb friction values.");
      return false;
   }

   public List<String> complete(CommandSender sender, String[] args) {
      return this.completeNumber(sender, args, 2);
   }
}
