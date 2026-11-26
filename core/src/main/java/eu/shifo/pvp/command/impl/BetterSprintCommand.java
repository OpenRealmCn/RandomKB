package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;

public class BetterSprintCommand extends SimpleToggleCommand {
   public BetterSprintCommand(RandomKB plugin) {
      super(plugin);
   }

   public String name() {
      return "bettersprint";
   }

   protected void persist(RandomKB plugin, boolean enabled) {
      plugin.configManager().set("other.BetterSprint", enabled);
   }

   protected void apply(RandomKB plugin, boolean enabled) {
      RandomKB.setBetterSprintDetection(enabled);
   }

   protected String message() {
      return "Better sprint has been";
   }
}
