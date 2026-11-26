package eu.shifo.pvp;

import eu.shifo.pvp.command.CommandManager;
import eu.shifo.pvp.config.ConfigManager;
import java.util.List;
import java.util.Random;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public class RandomKB extends JavaPlugin implements TabCompleter {
   protected final Plugin plugin = this;
   private static boolean EnableDistanceKB = false;
   private static boolean AirKnockback = false;
   private static boolean BetterSprintDetection = false;
   private static boolean BetterSprintStatusReset = true;
   private static boolean KnockbackResistance = false;
   private static boolean DeltaKnockback = true;
   private static boolean DoNotGoBackToOldVelocity = false;
   private static boolean KnockbackReductionOnAllKB = false;
   private static boolean UseTrigonometry = false;
   private static double HorizontalMin = 0.39;
   private static double HorizontalMax = 0.41;
   private static double ExtraHorizontalMin = 0.48;
   private static double ExtraHorizontalMax = 0.52;
   private static double ExtraVerticalMin = 0.095;
   private static double ExtraVerticalMax = 0.105;
   private static double VerticalMin = 0.39;
   private static double VerticalMax = 0.41;
   private static double AirVerticalMin = 0.0;
   private static double AirVerticalMax = 0.0;
   private static double KnockbackReductionHorizontal = 0.6;
   private static double KnockbackReductionVertical = 1.0;
   private static double FrictionMin = 1.9;
   private static double FrictionMax = 2.1;
   private static double VerticalLimit = 0.4;
   private static double DistanceKBFrictionMin = 3.5;
   private static double DistanceKBFrictionMax = 4.0;

   private CommandManager commandManager;
   private ConfigManager configManager;

   public void callRandomKB() {
      this.configManager = new ConfigManager(this.getDataFolder());
      this.configManager.load();
      this.config();
      this.commandManager = new CommandManager(this);
      PluginCommand randomkb = this.getCommand("randomkb");
      if (randomkb != null) {
         randomkb.setTabCompleter(this);
      }
   }

   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      return this.commandManager.handle(sender, args);
   }

   public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
      return this.commandManager.complete(sender, args);
   }

   /** Re-reads {@code config.yml} into the static fields; used by {@code /randomkb reload}. */
   public void reloadConfiguration() {
      this.configManager.reload();
      this.config();
   }

   /** The documented config file, or {@code null} before {@link #callRandomKB()}. */
   public ConfigManager configManager() {
      return this.configManager;
   }

   private final void config() {
      HorizontalMin = this.configManager.getDouble("knockback-horizontal.HorizontalMin");
      HorizontalMax = this.configManager.getDouble("knockback-horizontal.HorizontalMax");
      VerticalMin = this.configManager.getDouble("knockback-vertical.VerticalMin");
      VerticalMax = this.configManager.getDouble("knockback-vertical.VerticalMax");
      AirVerticalMin = this.configManager.getDouble("knockback-vertical.AirVerticalMin");
      AirVerticalMax = this.configManager.getDouble("knockback-vertical.AirVerticalMax");
      ExtraHorizontalMin = this.configManager.getDouble("knockback-horizontal.ExtraHorizontalMin");
      ExtraHorizontalMax = this.configManager.getDouble("knockback-horizontal.ExtraHorizontalMax");
      ExtraVerticalMin = this.configManager.getDouble("knockback-vertical.ExtraVerticalMin");
      ExtraVerticalMax = this.configManager.getDouble("knockback-vertical.ExtraVerticalMax");
      DistanceKBFrictionMin = this.configManager.getDouble("knockback-vertical.DistanceKBFrictionMin");
      DistanceKBFrictionMax = this.configManager.getDouble("knockback-vertical.DistanceKBFrictionMax");
      EnableDistanceKB = this.configManager.getBoolean("knockback-vertical.EnableDistanceKB");
      KnockbackReductionHorizontal = this.configManager.getDouble("knockback-horizontal.KnockbackReduction");
      KnockbackReductionVertical = this.configManager.getDouble("knockback-vertical.KnockbackReduction");
      FrictionMin = this.configManager.getDouble("other.FrictionMin");
      FrictionMax = this.configManager.getDouble("other.FrictionMax");
      AirKnockback = this.configManager.getBoolean("knockback-vertical.AirKnockback");
      BetterSprintDetection = this.configManager.getBoolean("other.BetterSprint");
      KnockbackResistance = this.configManager.getBoolean("other.KnockbackResistance");
      DeltaKnockback = this.configManager.getBoolean("other.DeltaKnockback");
      DoNotGoBackToOldVelocity = this.configManager.getBoolean("experimental.DoNotGoBackToOldVelocity");
      BetterSprintStatusReset = this.configManager.getBoolean("other.BetterSprintStatusReset");
      VerticalLimit = this.configManager.getDouble("knockback-vertical.VerticalLimit");
      UseTrigonometry = this.configManager.getBoolean("other.UseTrigonometryOnAllKB");
      KnockbackReductionOnAllKB = this.configManager.getBoolean("other.BetterSprintReductionOnAllKB");
   }

   public static double getHorizontal() {
      return randomization(HorizontalMin, HorizontalMax);
   }

   public static double getExtraHorizontal() {
      return randomization(ExtraHorizontalMin, ExtraHorizontalMax);
   }

   public static double getVertical() {
      return randomization(VerticalMin, VerticalMax);
   }

   public static double getExtraVertical() {
      return randomization(ExtraVerticalMin, ExtraVerticalMax);
   }

   public static double getAirVertical() {
      return randomization(AirVerticalMin, AirVerticalMax);
   }

   public static double getHorizontalKnockbackReduction() {
      return KnockbackReductionHorizontal;
   }

   public static double getVerticalKnockbackReduction() {
      return KnockbackReductionVertical;
   }

   public static double getFriction() {
      return randomization(FrictionMin, FrictionMax);
   }

   public static double getVerticalLimit() {
      return VerticalLimit;
   }

   public static double getDistanceKBFriction() {
      return randomization(DistanceKBFrictionMin, DistanceKBFrictionMax);
   }

   public static boolean isDistanceKBEnabled() {
      return EnableDistanceKB;
   }

   public static boolean airKnockback() {
      return AirKnockback;
   }

   public static boolean BetterSprintDetectionEnabled() {
      return BetterSprintDetection;
   }

   public static boolean BetterSprintStatusReset() {
      return BetterSprintStatusReset;
   }

   private static final double randomization(double d0, double d1) {
      Random random = new Random();
      return d0 >= d1 ? d0 : random.nextDouble() * (d1 - d0) + d0;
   }

   public static boolean KnockbackResistanceEnabled() {
      return KnockbackResistance;
   }

   public static boolean DeltaKnockback() {
      return DeltaKnockback;
   }

   public static boolean NoOldVelocity() {
      return DoNotGoBackToOldVelocity;
   }

   public static boolean UseTrigonometry() {
      return UseTrigonometry;
   }

   public static boolean KnockbackReductionOnAllKB() {
      return KnockbackReductionOnAllKB;
   }

   // ---- Current values, used by command completion to suggest existing settings ----

   public static double getHorizontalMin() {
      return HorizontalMin;
   }

   public static double getHorizontalMax() {
      return HorizontalMax;
   }

   public static double getExtraHorizontalMin() {
      return ExtraHorizontalMin;
   }

   public static double getExtraHorizontalMax() {
      return ExtraHorizontalMax;
   }

   public static double getVerticalMin() {
      return VerticalMin;
   }

   public static double getVerticalMax() {
      return VerticalMax;
   }

   public static double getExtraVerticalMin() {
      return ExtraVerticalMin;
   }

   public static double getExtraVerticalMax() {
      return ExtraVerticalMax;
   }

   public static double getAirVerticalMin() {
      return AirVerticalMin;
   }

   public static double getAirVerticalMax() {
      return AirVerticalMax;
   }

   public static double getFrictionMin() {
      return FrictionMin;
   }

   public static double getFrictionMax() {
      return FrictionMax;
   }

   public static double getDistanceKBFrictionMin() {
      return DistanceKBFrictionMin;
   }

   public static double getDistanceKBFrictionMax() {
      return DistanceKBFrictionMax;
   }

   // ---- Setters used by the command layer ----

   public static void setHorizontalRange(double min, double max) {
      HorizontalMin = min;
      HorizontalMax = max;
   }

   public static void setExtraHorizontalRange(double min, double max) {
      ExtraHorizontalMin = min;
      ExtraHorizontalMax = max;
   }

   public static void setHorizontalKnockbackReduction(double value) {
      KnockbackReductionHorizontal = value;
   }

   public static void setVerticalRange(double min, double max) {
      VerticalMin = min;
      VerticalMax = max;
   }

   public static void setExtraVerticalRange(double min, double max) {
      ExtraVerticalMin = min;
      ExtraVerticalMax = max;
   }

   public static void setVerticalKnockbackReduction(double value) {
      KnockbackReductionVertical = value;
   }

   public static void setVerticalLimit(double value) {
      VerticalLimit = value;
   }

   public static void setAirVerticalRange(double min, double max) {
      AirVerticalMin = min;
      AirVerticalMax = max;
   }

   public static void setFrictionRange(double min, double max) {
      FrictionMin = min;
      FrictionMax = max;
   }

   public static void setDistanceKBFrictionRange(double min, double max) {
      DistanceKBFrictionMin = min;
      DistanceKBFrictionMax = max;
   }

   public static void setDistanceKBEnabled(boolean value) {
      EnableDistanceKB = value;
   }

   public static void setAirKnockback(boolean value) {
      AirKnockback = value;
   }

   public static void setBetterSprintDetection(boolean value) {
      BetterSprintDetection = value;
   }

   public static void setBetterSprintStatusReset(boolean value) {
      BetterSprintStatusReset = value;
   }

   public static void setKnockbackResistance(boolean value) {
      KnockbackResistance = value;
   }

   public static void setKnockbackReductionOnAllKB(boolean value) {
      KnockbackReductionOnAllKB = value;
   }

   public static void setUseTrigonometry(boolean value) {
      UseTrigonometry = value;
   }

   public static void setDeltaKnockback(boolean value) {
      DeltaKnockback = value;
   }

   public static void setDoNotGoBackToOldVelocity(boolean value) {
      DoNotGoBackToOldVelocity = value;
   }
}
