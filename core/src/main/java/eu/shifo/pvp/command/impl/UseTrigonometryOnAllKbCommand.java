package eu.shifo.pvp.command.impl;

import eu.shifo.pvp.RandomKB;

public class UseTrigonometryOnAllKbCommand extends SimpleToggleCommand {
   public UseTrigonometryOnAllKbCommand(RandomKB plugin) {
      super(plugin);
   }

   public String name() {
      return "usetrigonometryonallkb";
   }

   protected void persist(RandomKB plugin, boolean enabled) {
      plugin.configManager().set("other.UseTrigonometryOnAllKB", enabled);
   }

   protected void apply(RandomKB plugin, boolean enabled) {
      RandomKB.setUseTrigonometry(enabled);
   }

   protected String message() {
      return "Trigonometry on all knockback has been";
   }
}
