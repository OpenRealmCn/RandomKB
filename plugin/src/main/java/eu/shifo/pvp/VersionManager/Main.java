package eu.shifo.pvp.VersionManager;

import eu.shifo.pvp.RandomKB;
import eu.shifo.pvp.v1_8_R3.KnockbackEvent;
import org.bukkit.Bukkit;

public class Main extends RandomKB {
   public void onEnable() {
      this.callRandomKB();
      if (Bukkit.getVersion().contains("1.8")) {
         Bukkit.getPluginManager().registerEvents(new KnockbackEvent(), this.plugin);
      } else if (Bukkit.getVersion().contains("1.9")) {
         Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_9_R2.KnockbackEvent(), this.plugin);
      } else if (Bukkit.getVersion().contains("1.10")) {
         Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_10_R1.KnockbackEvent(), this.plugin);
      } else if (Bukkit.getVersion().contains("1.11")) {
         Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_11_R1.KnockbackEvent(), this.plugin);
      } else if (Bukkit.getVersion().contains("1.12")) {
         Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_12_R1.KnockbackEvent(), this.plugin);
      } else if (Bukkit.getVersion().contains("1.13")) {
         Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_13_R2.KnockbackEvent(), this.plugin);
      } else if (Bukkit.getVersion().contains("1.14")) {
         Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_14_R1.KnockbackEvent(), this.plugin);
      } else if (Bukkit.getVersion().contains("1.15")) {
         Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_15_R1.KnockbackEvent(), this.plugin);
      } else if (Bukkit.getVersion().contains("1.16")) {
         Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_16_R3.KnockbackEvent(), this.plugin);
      } else if (Bukkit.getVersion().contains("1.17")) {
         Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_17_R1.KnockbackEvent(), this.plugin);
      } else if (Bukkit.getVersion().contains("1.18")) {
         Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_18_R2.KnockbackEvent(), this.plugin);
      } else if (Bukkit.getVersion().contains("1.19")) {
         Bukkit.getPluginManager().registerEvents(new eu.shifo.pvp.v1_19_R1.KnockbackEvent(), this.plugin);
      }
   }
}
