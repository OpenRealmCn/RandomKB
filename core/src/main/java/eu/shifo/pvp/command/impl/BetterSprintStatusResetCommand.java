package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;

public class BetterSprintStatusResetCommand extends SimpleToggleCommand {
   public BetterSprintStatusResetCommand(RandomKB plugin) {
      super(plugin);
   }

   public String name() {
      return "bettersprintstatusreset";
   }

   protected void persist(RandomKB plugin, boolean enabled) {
      plugin.configManager().set("other.BetterSprintStatusReset", enabled);
   }

   protected void apply(RandomKB plugin, boolean enabled) {
      RandomKB.setBetterSprintStatusReset(enabled);
   }

   protected String message() {
      return "Better Sprint Status Reset has been";
   }
}
