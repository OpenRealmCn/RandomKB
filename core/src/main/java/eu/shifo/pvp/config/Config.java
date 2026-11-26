package eu.shifo.pvp.config;

import lombok.Data;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@Data
@ConfigSerializable
public class Config {
    @Setting("knockback-horizontal.HorizontalMin")
    private double HorizontalMin = 0.39;

    @Setting("knockback-horizontal.HorizontalMax")
    private double HorizontalMax = 0.41;

    @Setting("knockback-vertical.VerticalMin")
    private double VerticalMin = 0.39;

    @Setting("knockback-vertical.VerticalMax")
    private double VerticalMax = 0.41;

    @Setting("knockback-vertical.AirVerticalMin")
    private double AirVerticalMin = 0.0;

    @Setting("knockback-vertical.AirVerticalMax")
    private double AirVerticalMax = 0.0;

    @Setting("knockback-horizontal.ExtraHorizontalMin")
    private double ExtraHorizontalMin = 0.48;

    @Setting("knockback-horizontal.ExtraHorizontalMax")
    private double ExtraHorizontalMax = 0.52;

    @Setting("knockback-vertical.ExtraVerticalMin")
    private double ExtraVerticalMin = 0.095;

    @Setting("knockback-vertical.ExtraVerticalMax")
    private double ExtraVerticalMax = 0.105;

    @Setting("knockback-vertical.DistanceKBFrictionMin")
    private double DistanceKBFrictionMin = 3.5;

    @Setting("knockback-vertical.DistanceKBFrictionMax")
    private double DistanceKBFrictionMax = 4.0;

    @Setting("knockback-vertical.EnableDistanceKB")
    private boolean EnableDistanceKB = false;

    @Setting("knockback-horizontal.KnockbackReduction")
    private double KnockbackReductionHorizontal = 0.6;

    @Setting("knockback-vertical.KnockbackReduction")
    private double KnockbackReductionVertical = 1.0;

    @Setting("other.FrictionMin")
    private double FrictionMin = 1.9;

    @Setting("other.FrictionMax")
    private double FrictionMax = 2.1;

    @Setting("knockback-vertical.AirKnockback")
    private boolean AirKnockback = false;

    @Setting("other.BetterSprint")
    private boolean BetterSprintDetection = false;

    @Setting("other.KnockbackResistance")
    private boolean KnockbackResistance = false;

    @Setting("other.DeltaKnockback")
    private boolean DeltaKnockback = true;

    @Setting("experimental.DoNotGoBackToOldVelocity")
    private boolean DoNotGoBackToOldVelocity = false;

    @Setting("other.BetterSprintStatusReset")
    private boolean BetterSprintStatusReset = true;

    @Setting("knockback-vertical.VerticalLimit")
    private double VerticalLimit = 0.4;

    @Setting("other.UseTrigonometryOnAllKB")
    private boolean UseTrigonometry = false;

    @Setting("other.BetterSprintReductionOnAllKB")
    private boolean KnockbackReductionOnAllKB = false;
}
