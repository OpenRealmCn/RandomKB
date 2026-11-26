package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;

public class BetterSprintReductionOnAllKbCommand extends SimpleToggleCommand {
   public BetterSprintReductionOnAllKbCommand(RandomKB plugin) {
      super(plugin);
   }

   public String name() {
      return "bettersprintreductiononallkb";
   }

   protected void persist(RandomKB plugin, boolean enabled) {
      plugin.configManager().set("other.BetterSprintReductionOnAllKB", enabled);
   }

   protected void apply(RandomKB plugin, boolean enabled) {
      RandomKB.setKnockbackReductionOnAllKB(enabled);
   }

   protected String message() {
      return "Better sprint Knockback reduction on all knockback has been";
   }
}
