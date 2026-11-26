package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;

public class DoNotGoBackToOldVelocityCommand extends SimpleToggleCommand {
   public DoNotGoBackToOldVelocityCommand(RandomKB plugin) {
      super(plugin);
   }

   public String name() {
      return "donotgobacktooldvelocity";
   }

   protected void persist(RandomKB plugin, boolean enabled) {
      plugin.configManager().set("experimental.DoNotGoBackToOldVelocity", enabled);
   }

   protected void apply(RandomKB plugin, boolean enabled) {
      RandomKB.setDoNotGoBackToOldVelocity(enabled);
   }

   protected String message() {
      return "Returning to old velocity is now";
   }
}
