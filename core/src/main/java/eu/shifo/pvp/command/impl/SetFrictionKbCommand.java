package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;
import java.util.List;
import org.bukkit.command.CommandSender;

public class SetFrictionKbCommand extends RangeCommand {
   public SetFrictionKbCommand(RandomKB plugin) {
      super(plugin);
   }

   public String name() {
      return "setfrictionkb";
   }

   public String usage() {
      return "/randomkb setfrictionkb <FrictionMin> <FrictionMax>";
   }

   protected double currentValue(int index) {
      switch (index) {
         case 1:
            return RandomKB.getFrictionMin();
         case 2:
            return RandomKB.getFrictionMax();
         default:
            return 0.0;
      }
   }

   public boolean execute(CommandSender sender, String[] args) {
      if (args.length > 3 || args.length < 3) {
         this.invalidUsage(sender);
         return true;
      }

      double min = parse(args[1]);
      double max = parse(args[2]);
      RandomKB.setFrictionRange(min, max);
      this.plugin.configManager().set("other.FrictionMin", min);
      this.plugin.configManager().set("other.FrictionMax", max);
      sender.sendMessage(this.prefix() + "Succesfuly updated friction knockback values.");
      return false;
   }

   public List<String> complete(CommandSender sender, String[] args) {
      return this.completeNumber(sender, args, 2);
   }
}
