package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;

public class SetHorKbCommand extends RangeCommand {
   public SetHorKbCommand(RandomKB plugin) {
      super(plugin);
   }

   public String name() {
      return "sethorkb";
   }

   public String usage() {
      return "/randomkb sethorkb <MinHor> <MaxHor> <ExtraHorMin> <ExtraHorMax> <KnockbackReduction>";
   }

   protected double currentValue(int index) {
      switch (index) {
         case 1:
            return RandomKB.getHorizontalMin();
         case 2:
            return RandomKB.getHorizontalMax();
         case 3:
            return RandomKB.getExtraHorizontalMin();
         case 4:
            return RandomKB.getExtraHorizontalMax();
         case 5:
            return RandomKB.getHorizontalKnockbackReduction();
         default:
            return 0.0;
      }
   }

   public boolean execute(CommandSender sender, String[] args) {
      if (args.length > 6 || args.length < 6) {
         this.invalidUsage(sender);
         return true;
      }

      double minHor = parse(args[1]);
      double maxHor = parse(args[2]);
      double extraMin = parse(args[3]);
      double maxExtra = parse(args[4]);
      double reduction = parse(args[5]);
      RandomKB.setHorizontalRange(minHor, maxHor);
      RandomKB.setExtraHorizontalRange(extraMin, maxExtra);
      RandomKB.setHorizontalKnockbackReduction(reduction);
      this.plugin.configManager().set("knockback-horizontal.HorizontalMin", minHor);
      this.plugin.configManager().set("knockback-horizontal.HorizontalMax", maxHor);
      this.plugin.configManager().set("knockback-horizontal.ExtraHorizontalMin", extraMin);
      this.plugin.configManager().set("knockback-horizontal.ExtraHorizontalMax", maxExtra);
      this.plugin.configManager().set("knockback-horizontal.KnockbackReduction", reduction);
      sender.sendMessage(this.prefix() + "Succesfuly updated horizontal knockback values.");
      return false;
   }

   public List<String> complete(CommandSender sender, String[] args) {
      return this.completeNumber(sender, args, 5);
   }
}
