package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;

public class DeltaKnockbackCommand extends SimpleToggleCommand {
   public DeltaKnockbackCommand(RandomKB plugin) {
      super(plugin);
   }

   public String name() {
      return "deltaknockback";
   }

   protected void persist(RandomKB plugin, boolean enabled) {
      plugin.configManager().set("other.DeltaKnockback", enabled);
   }

   protected void apply(RandomKB plugin, boolean enabled) {
      RandomKB.setDeltaKnockback(enabled);
   }

   protected String message() {
      return "Delta knockback has been";
   }
}
