package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;

public class AirKnockbackCommand extends SimpleToggleCommand {
   public AirKnockbackCommand(RandomKB plugin) {
      super(plugin);
   }

   public String name() {
      return "airknockback";
   }

   protected void persist(RandomKB plugin, boolean enabled) {
      plugin.configManager().set("knockback-vertical.AirKnockback", enabled);
   }

   protected void apply(RandomKB plugin, boolean enabled) {
      RandomKB.setAirKnockback(enabled);
   }

   protected String message() {
      return "Air knockback has been";
   }
}
