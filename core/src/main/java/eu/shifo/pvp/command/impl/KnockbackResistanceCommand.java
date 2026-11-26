package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;

public class KnockbackResistanceCommand extends SimpleToggleCommand {
   public KnockbackResistanceCommand(RandomKB plugin) {
      super(plugin);
   }

   public String name() {
      return "knockbackresistance";
   }

   protected void persist(RandomKB plugin, boolean enabled) {
      plugin.configManager().set("other.KnockbackResistance", enabled);
   }

   protected void apply(RandomKB plugin, boolean enabled) {
      RandomKB.setKnockbackResistance(enabled);
   }

   protected String message() {
      return "Knockback resistance has been";
   }

   protected String suffix() {
      return ". It will only work in minecraft version 1.16 and above.";
   }
}
