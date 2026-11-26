package eu.shifo.pvp.v1_16_R3;

import eu.shifo.pvp.RandomKB;
import eu.shifo.pvp.config.Config;
import lib.net.jafama.FastMath;
import net.minecraft.server.v1_16_R3.EntityPlayer;
import net.minecraft.server.v1_16_R3.PacketPlayOutEntityVelocity;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.craftbukkit.v1_16_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_16_R3.util.CraftVector;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KnockbackEvent implements Listener {
    private final Config config = RandomKB.getInstance().getConfigManager().getConfig();
    private static final Map<UUID, Boolean> SprintMap = new HashMap<>();

    @EventHandler
    public void onPlayerJoinEvent(PlayerJoinEvent event) {
        SprintMap.put(event.getPlayer().getUniqueId(), false);
    }

    @EventHandler
    public void onPlayerQuitEvent(PlayerQuitEvent event) {
        SprintMap.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerVelocityEvent(PlayerVelocityEvent event) {
        if (!event.isCancelled()) {
            Player player = event.getPlayer();
            EntityDamageEvent dmgEvent = player.getLastDamageCause();
            if (dmgEvent == null) {
                return;
            }

            DamageCause dmgCause = dmgEvent.getCause();
            if (dmgCause != DamageCause.ENTITY_ATTACK) {
                return;
            }

            EntityPlayer entity = ((CraftPlayer) player).getHandle();
            if (!(((EntityDamageByEntityEvent) dmgEvent).getDamager() instanceof Player)) {
                return;
            }

            if (entity.velocityChanged) {
                entity.velocityChanged = false;
                event.setCancelled(true);
                if (!config.getExperimentalSettings().isDoNotGoBackToOldVelocity()) {
                    entity.setMot(CraftVector.toNMS(event.getVelocity()));
                }

                PlayerVelocityEvent newEvent = new PlayerVelocityEvent(player, event.getVelocity());
                Bukkit.getServer().getPluginManager().callEvent(newEvent);
                if (!newEvent.getVelocity().equals(event.getVelocity())) {
                    event.setCancelled(false);
                    event.setVelocity(newEvent.getVelocity());
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDamageByEntityEvent(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player && event.getDamager() instanceof Player && !event.isCancelled()) {
            Player victim = (Player) event.getEntity();
            Player attacker = (Player) event.getDamager();
            if (victim.getNoDamageTicks() > victim.getMaximumNoDamageTicks() / 2.0) {
                return;
            }

            if (event.getDamage(DamageModifier.BLOCKING) != 0.0) {
                return;
            }

            double resistanceScale = 1.0;
            if (config.getOtherSettings().isKnockbackResistance()) {
                resistanceScale -= victim.getAttribute(Attribute.GENERIC_KNOCKBACK_RESISTANCE).getValue();
            }

            EntityPlayer NMS_attacker = ((CraftPlayer) attacker).getHandle();
            EntityPlayer NMS_victim = ((CraftPlayer) victim).getHandle();
            boolean bettersprint = config.getOtherSettings().isBetterSprint();
            if (bettersprint) {
                SprintMap.put(attacker.getUniqueId(), attacker.isSprinting());
            } else {
                SprintMap.put(attacker.getUniqueId(), false);
            }

            double d0 = attacker.getLocation().getX() - victim.getLocation().getX();

            double d1;
            for (d1 = attacker.getLocation().getZ() - victim.getLocation().getZ(); d0 * d0 + d1 * d1 < 1.0E-4; d1 = (FastMath.random() - FastMath.random()) * 0.01) {
                d0 = (FastMath.random() - FastMath.random()) * 0.01;
            }

            double d2 = attacker.getLocation().getY() - victim.getLocation().getY();
            double DistanceKBFriction = config.getDistanceKBFriction();
            boolean isDistanceKBEnabled = config.getVerticalSettings().isEnableDistanceKB();
            double Friction = config.getFriction();
            Vector oldVelocity = victim.getVelocity();
            double d3 = 0.0;
            if (isDistanceKBEnabled && !victim.isOnGround()) {
                if (d2 > 0.0) {
                    d3 = attacker.getLocation().getY() - attacker.getFallDistance() - victim.getLocation().getY();
                } else {
                    d3 = d2;
                }

                d3 = d3 / FastMath.sqrt(d0 * d0 + d3 * d3 + d1 * d1) / DistanceKBFriction;
            }

            double Horizontal = config.getHorizontal() * resistanceScale;
            double ExtraHorizontal = config.getExtraHorizontal();
            double Vertical = config.getVertical();
            double ExtraVertical = config.getExtraVertical();
            double KnockbackReductionHorizontal = config.getHorizontalSettings().getKnockbackReduction();
            double KnockbackReductionVertical = config.getVerticalSettings().getKnockbackReduction();
            double VerticalLimit = config.getVerticalSettings().getVerticalLimit();
            if (!victim.isOnGround() && config.getVerticalSettings().isAirKnockback()) {
                Vertical = config.getAirVertical();
            }

            Vertical *= resistanceScale;
            Vector velocity = new Vector(d0, d2, d1);
            if (config.getOtherSettings().isUseTrigonometryOnAllKB()) {
                velocity.copy(
                        new Vector(
                                -FastMath.sin(attacker.getEyeLocation().getYaw() * Math.PI / 180.0) * Horizontal,
                                0.0,
                                FastMath.cos(attacker.getEyeLocation().getYaw() * Math.PI / 180.0) * Horizontal
                        )
                );
            } else {
                velocity.normalize().multiply(new Vector(Horizontal, 1.0, Horizontal));
            }

            NMS_victim.setMot(
                    oldVelocity.getX() / Friction - (config.getOtherSettings().isUseTrigonometryOnAllKB() ? -velocity.getX() : velocity.getX()),
                    FastMath.min(VerticalLimit, oldVelocity.getY() / Friction + d3 + Vertical),
                    oldVelocity.getZ() / Friction - (config.getOtherSettings().isUseTrigonometryOnAllKB() ? -velocity.getZ() : velocity.getZ())
            );
            velocity.copy(CraftVector.toBukkit(NMS_victim.getMot()));
            if (config.getOtherSettings().isDeltaKnockback()) {
                Vector delta = velocity.clone().subtract(oldVelocity);
                velocity.copy(oldVelocity.clone().add(delta));
            }

            NMS_victim.setMot(CraftVector.toNMS(velocity));
            short i = (short) attacker.getItemInHand().getEnchantmentLevel(Enchantment.KNOCKBACK);
            if (attacker.isSprinting()) {
                i++;
            }

            boolean sprintStatus = SprintMap.get(victim.getUniqueId()) != null ? SprintMap.get(victim.getUniqueId()) : false;
            int conditionB = 0;
            if (sprintStatus) {
                conditionB |= 256;
            }

            if (config.getOtherSettings().isBetterSprintReductionOnAllKB()) {
                conditionB |= 512;
            }

            boolean condition = (conditionB & 256) > 0 ? (conditionB & 512) > 0 : true;
            if (i > 0 && condition) {
                NMS_victim.setMot(
                        NMS_victim.getMot()
                                .add(
                                        -FastMath.sin(attacker.getEyeLocation().getYaw() * Math.PI / 180.0) * i * ExtraHorizontal,
                                        ExtraVertical,
                                        FastMath.cos(attacker.getEyeLocation().getYaw() * Math.PI / 180.0) * i * ExtraHorizontal
                                )
                );
                if (!bettersprint) {
                    double reductionVer = NMS_attacker.getMot().y > 0.0 ? KnockbackReductionVertical : 1.0;
                    NMS_attacker.setMot(NMS_attacker.getMot().d(KnockbackReductionHorizontal, reductionVer, KnockbackReductionHorizontal));
                }

                attacker.setSprinting(false);
            }

            if (sprintStatus) {
                NMS_victim.setMot(NMS_victim.getMot().d(KnockbackReductionHorizontal, KnockbackReductionVertical, KnockbackReductionHorizontal));
                if (config.getOtherSettings().isBetterSprintStatusReset()) {
                    SprintMap.put(victim.getUniqueId(), false);
                }
            }

            NMS_victim.playerConnection.sendPacket(new PacketPlayOutEntityVelocity(NMS_victim));
            if (!config.getExperimentalSettings().isDoNotGoBackToOldVelocity()) {
                NMS_victim.setMot(CraftVector.toNMS(oldVelocity));
            }
        }
    }
}
