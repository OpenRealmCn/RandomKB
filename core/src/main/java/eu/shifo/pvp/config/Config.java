package eu.shifo.pvp.config;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.util.Random;

@Data
@ConfigSerializable
public class Config {

    @Setting("knockback-horizontal")
    private HorizontalSettings horizontalSettings = new HorizontalSettings();

    @Setting("knockback-vertical")
    private VerticalSettings verticalSettings = new VerticalSettings();

    @Setting("other")
    private OtherSettings otherSettings = new OtherSettings();

    @Setting("experimental")
    private ExperimentalSettings experimentalSettings = new ExperimentalSettings();

    public double getHorizontal() {
        return randomization(horizontalSettings.getHorizontalMin(), horizontalSettings.getHorizontalMax());
    }

    public double getExtraHorizontal() {
        return randomization(horizontalSettings.getExtraHorizontalMin(), horizontalSettings.getExtraHorizontalMax());
    }

    public double getVertical() {
        return randomization(verticalSettings.getVerticalMin(), verticalSettings.getVerticalMax());
    }

    public double getExtraVertical() {
        return randomization(verticalSettings.getExtraVerticalMin(), verticalSettings.getExtraVerticalMax());
    }

    public double getAirVertical() {
        return randomization(verticalSettings.getAirVerticalMin(), verticalSettings.getAirVerticalMax());
    }

    public double getFriction() {
        return randomization(otherSettings.getFrictionMin(), otherSettings.getFrictionMax());
    }

    public double getDistanceKBFriction() {
        return randomization(verticalSettings.getDistanceKBFrictionMin(), verticalSettings.getDistanceKBFrictionMax());
    }

    private static final Random RANDOM = new Random();

    private static double randomization(double d0, double d1) {
        return d0 >= d1 ? d0 : RANDOM.nextDouble() * (d1 - d0) + d0;
    }

    @Data
    @NoArgsConstructor
    @ConfigSerializable
    public static class HorizontalSettings {
        @Setting("HorizontalMin")
        private double HorizontalMin = 0.39;

        @Setting("HorizontalMax")
        private double HorizontalMax = 0.41;

        @Setting("ExtraHorizontalMin")
        private double ExtraHorizontalMin = 0.48;

        @Setting("ExtraHorizontalMax")
        private double ExtraHorizontalMax = 0.52;

        @Setting("KnockbackReduction")
        private double KnockbackReduction = 0.6;
    }

    @Data
    @NoArgsConstructor
    @ConfigSerializable
    public static class VerticalSettings {
        @Setting("VerticalMin")
        private double VerticalMin = 0.39;

        @Setting("VerticalMax")
        private double VerticalMax = 0.41;

        @Setting("AirVerticalMin")
        private double AirVerticalMin = 0.0;

        @Setting("AirVerticalMax")
        private double AirVerticalMax = 0.0;

        @Setting("ExtraVerticalMin")
        private double ExtraVerticalMin = 0.095;

        @Setting("ExtraVerticalMax")
        private double ExtraVerticalMax = 0.105;

        @Setting("DistanceKBFrictionMin")
        private double DistanceKBFrictionMin = 3.5;

        @Setting("DistanceKBFrictionMax")
        private double DistanceKBFrictionMax = 4.0;

        @Setting("EnableDistanceKB")
        private boolean EnableDistanceKB = false;

        @Setting("KnockbackReduction")
        private double KnockbackReduction = 1.0;

        @Setting("AirKnockback")
        private boolean AirKnockback = false;

        @Setting("VerticalLimit")
        private double VerticalLimit = 0.4;
    }

    @Data
    @NoArgsConstructor
    @ConfigSerializable
    public static class OtherSettings {
        @Setting("FrictionMin")
        private double FrictionMin = 1.9;

        @Setting("FrictionMax")
        private double FrictionMax = 2.1;

        @Setting("BetterSprint")
        private boolean BetterSprint = false;

        @Setting("KnockbackResistance")
        private boolean KnockbackResistance = false;

        @Setting("DeltaKnockback")
        private boolean DeltaKnockback = true;

        @Setting("BetterSprintStatusReset")
        private boolean BetterSprintStatusReset = true;

        @Setting("UseTrigonometryOnAllKB")
        private boolean UseTrigonometryOnAllKB = false;

        @Setting("BetterSprintReductionOnAllKB")
        private boolean BetterSprintReductionOnAllKB = false;
    }

    @Data
    @NoArgsConstructor
    @ConfigSerializable
    public static class ExperimentalSettings {
        @Setting("DoNotGoBackToOldVelocity")
        private boolean DoNotGoBackToOldVelocity = false;
    }
}