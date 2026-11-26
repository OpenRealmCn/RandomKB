package eu.shifo.pvp.v1_11_R1;

import eu.shifo.pvp.RandomKB;
import eu.shifo.pvp.config.ConfigManager;
import lib.net.jafama.FastMath;
import net.minecraft.server.v1_11_R1.EntityPlayer;
import net.minecraft.server.v1_11_R1.PacketPlayOutEntityVelocity;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_11_R1.entity.CraftPlayer;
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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KnockbackEvent implements Listener {
    private final ConfigManager configManager = RandomKB.getInstance().getConfigManager();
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
                if (!configManager.getConfig().getExperimentalSettings().isDoNotGoBackToOldVelocity()) {
                    entity.motX = event.getVelocity().getX();
                    entity.motY = event.getVelocity().getY();
                    entity.motZ = event.getVelocity().getZ();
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
            if (event.getDamage(DamageModifier.BLOCKING) != 0.0) {
                return;
            }

            EntityPlayer victim = ((CraftPlayer) event.getEntity()).getHandle();
            EntityPlayer attacker = ((CraftPlayer) event.getDamager()).getHandle();
            boolean bettersprint = configManager.getConfig().getOtherSettings().isBetterSprint();
            if (victim.noDamageTicks > victim.maxNoDamageTicks / 2.0) {
                return;
            }

            if (bettersprint) {
                SprintMap.put(attacker.getUniqueID(), attacker.isSprinting());
            } else {
                SprintMap.put(attacker.getUniqueID(), false);
            }

            double d0 = attacker.locX - victim.locX;

            double d1;
            for (d1 = attacker.locZ - victim.locZ; d0 * d0 + d1 * d1 < 1.0E-4; d1 = (FastMath.random() - FastMath.random()) * 0.01) {
                d0 = (FastMath.random() - FastMath.random()) * 0.01;
            }

            double d2 = attacker.locY - victim.locY;
            double DistanceKBFriction = configManager.getConfig().getDistanceKBFriction();
            boolean isDistanceKBEnabled = configManager.getConfig().getVerticalSettings().isEnableDistanceKB();
            double Friction = configManager.getConfig().getFriction();
            double oldMotX = victim.motX;
            double oldMotY = victim.motY;
            double oldMotZ = victim.motZ;
            victim.motX /= Friction;
            victim.motY /= Friction;
            victim.motZ /= Friction;
            double d3 = 0.0;
            double magnitude = configManager.getConfig().getOtherSettings().isUseTrigonometryOnAllKB() ? 0.0 : FastMath.sqrt(d0 * d0 + d2 * d2 + d1 * d1);
            if (isDistanceKBEnabled && !victim.onGround) {
                if (d2 > 0.0) {
                    d3 = attacker.locY - attacker.fallDistance - victim.locY;
                } else {
                    d3 = d2;
                }

                d3 = d3 / FastMath.sqrt(d0 * d0 + d3 * d3 + d1 * d1) / DistanceKBFriction;
            }

            double Horizontal = configManager.getConfig().getHorizontal();
            double ExtraHorizontal = configManager.getConfig().getExtraHorizontal();
            double Vertical = configManager.getConfig().getVertical();
            double ExtraVertical = configManager.getConfig().getExtraVertical();
            double KnockbackReductionHorizontal = configManager.getConfig().getHorizontalSettings().getKnockbackReduction();
            double KnockbackReductionVertical = configManager.getConfig().getVerticalSettings().getKnockbackReduction();
            double VerticalLimit = configManager.getConfig().getVerticalSettings().getVerticalLimit();
            if (!victim.onGround && configManager.getConfig().getVerticalSettings().isAirKnockback()) {
                Vertical = configManager.getConfig().getAirVertical();
            }

            if (configManager.getConfig().getOtherSettings().isUseTrigonometryOnAllKB()) {
                victim.f(-FastMath.sin(attacker.yaw * Math.PI / 180.0) * Horizontal, 0.0, FastMath.cos(attacker.yaw * Math.PI / 180.0) * Horizontal);
            } else {
                victim.motX -= d0 / magnitude * Horizontal;
                victim.motZ -= d1 / magnitude * Horizontal;
            }

            victim.motY += d3;
            victim.motY += Vertical;
            if (victim.motY > VerticalLimit) {
                victim.motY = VerticalLimit;
            }

            if (configManager.getConfig().getOtherSettings().isDeltaKnockback()) {
                double[] delta = new double[]{victim.motX - oldMotX, victim.motY - oldMotY, victim.motZ - oldMotZ};
                victim.motX = oldMotX + delta[0];
                victim.motY = oldMotY + delta[1];
                victim.motZ = oldMotZ + delta[2];
            }

            short i = (short) attacker.getBukkitEntity().getItemInHand().getEnchantmentLevel(Enchantment.KNOCKBACK);
            if (attacker.isSprinting()) {
                i++;
            }

            boolean sprintStatus = SprintMap.get(victim.getUniqueID()) != null ? SprintMap.get(victim.getUniqueID()) : false;
            int conditionB = 0;
            if (sprintStatus) {
                conditionB |= 256;
            }

            if (configManager.getConfig().getOtherSettings().isBetterSprintReductionOnAllKB()) {
                conditionB |= 512;
            }

            boolean condition = (conditionB & 256) > 0 ? (conditionB & 512) > 0 : true;
            if (i > 0 && condition) {
                victim.f(
                        -FastMath.sin(attacker.yaw * Math.PI / 180.0) * i * ExtraHorizontal,
                        ExtraVertical,
                        FastMath.cos(attacker.yaw * Math.PI / 180.0) * i * ExtraHorizontal
                );
                if (!bettersprint) {
                    attacker.motX *= KnockbackReductionHorizontal;
                    if (attacker.motY > 0.0) {
                        attacker.motY *= KnockbackReductionVertical;
                    }

                    attacker.motZ *= KnockbackReductionHorizontal;
                }

                attacker.setSprinting(false);
            }

            if (sprintStatus) {
                victim.motX *= KnockbackReductionHorizontal;
                victim.motY *= KnockbackReductionVertical;
                victim.motZ *= KnockbackReductionHorizontal;
                if (configManager.getConfig().getOtherSettings().isBetterSprintStatusReset()) {
                    SprintMap.put(victim.getUniqueID(), false);
                }
            }

            victim.playerConnection.sendPacket(new PacketPlayOutEntityVelocity(victim));
            if (!configManager.getConfig().getExperimentalSettings().isDoNotGoBackToOldVelocity()) {
                victim.motX = oldMotX;
                victim.motY = oldMotY;
                victim.motZ = oldMotZ;
            }
        }
    }
}
