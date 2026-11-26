package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;
import java.util.List;
import org.bukkit.command.CommandSender;

public class SetVerKbCommand extends RangeCommand {
   public SetVerKbCommand(RandomKB plugin) {
      super(plugin);
   }

   public String name() {
      return "setverkb";
   }

   public String usage() {
      return RandomKB.airKnockback()
         ? "/randomkb setverkb <MinVer> <MaxVer> <ExtraVerMin> <ExtraVerMax> <KnockbackReduction> <VerticalLimit> <MinAirVer> <MaxAirVer>"
         : "/randomkb setverkb <MinVer> <MaxVer> <ExtraVerMin> <ExtraVerMax> <KnockbackReduction> <VerticalLimit>";
   }

   protected double currentValue(int index) {
      switch (index) {
         case 1:
            return RandomKB.getVerticalMin();
         case 2:
            return RandomKB.getVerticalMax();
         case 3:
            return RandomKB.getExtraVerticalMin();
         case 4:
            return RandomKB.getExtraVerticalMax();
         case 5:
            return RandomKB.getVerticalKnockbackReduction();
         case 6:
            return RandomKB.getVerticalLimit();
         case 7:
            return RandomKB.getAirVerticalMin();
         case 8:
            return RandomKB.getAirVerticalMax();
         default:
            return 0.0;
      }
   }

   public boolean execute(CommandSender sender, String[] args) {
      // The original required exactly 7 arguments, or 9 while air knockback was on.
      boolean wrongCount = RandomKB.airKnockback() ? args.length > 9 || args.length < 9 : args.length > 7 || args.length < 7;
      if (wrongCount) {
         this.invalidUsage(sender);
         return true;
      }

      double verticalMin = parse(args[1]);
      double verticalMax = parse(args[2]);
      double extraMin = parse(args[3]);
      double extraMax = parse(args[4]);
      double reduction = parse(args[5]);
      double limit = parse(args[6]);
      RandomKB.setVerticalRange(verticalMin, verticalMax);
      RandomKB.setExtraVerticalRange(extraMin, extraMax);
      RandomKB.setVerticalKnockbackReduction(reduction);
      RandomKB.setVerticalLimit(limit);
      if (RandomKB.airKnockback()) {
         double airMin = parse(args[7]);
         double airMax = parse(args[8]);
         RandomKB.setAirVerticalRange(airMin, airMax);
         this.plugin.configManager().set("knockback-vertical.AirVerticalMin", airMin);
         this.plugin.configManager().set("knockback-vertical.AirVerticalMax", airMax);
      }

      this.plugin.configManager().set("knockback-vertical.VerticalMin", verticalMin);
      this.plugin.configManager().set("knockback-vertical.VerticalMax", verticalMax);
      this.plugin.configManager().set("knockback-vertical.ExtraVerticalMin", extraMin);
      this.plugin.configManager().set("knockback-vertical.ExtraVerticalMax", extraMax);
      this.plugin.configManager().set("knockback-vertical.KnockbackReduction", reduction);
      this.plugin.configManager().set("knockback-vertical.VerticalLimit", limit);
      sender.sendMessage(this.prefix() + "Succesfuly updated vertical knockback values.");
      return false;
   }

   public List<String> complete(CommandSender sender, String[] args) {
      // Air slots only exist while air knockback is enabled.
      return this.completeNumber(sender, args, RandomKB.airKnockback() ? 8 : 6);
   }
}
