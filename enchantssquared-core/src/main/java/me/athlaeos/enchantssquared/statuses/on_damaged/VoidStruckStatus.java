package me.athlaeos.enchantssquared.statuses.on_damaged;

import me.athlaeos.enchantssquared.EnchantsSquared;
import me.athlaeos.enchantssquared.config.ConfigManager;
import me.athlaeos.enchantssquared.managers.CustomStatusManager;
import me.athlaeos.enchantssquared.statuses.CustomStatus;
import me.athlaeos.enchantssquared.statuses.StatusData;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.entity.LivingEntity;
import org.bukkit.Particle;
import org.bukkit.util.Vector;

public class VoidStruckStatus extends CustomStatus implements TriggerOnDamagedStatus {
    private final YamlConfiguration config;
    private final double damageBase;
    private final double damageLevel;
    private final double rangedPenalty;
    private final double timeScale;

    public VoidStruckStatus(int id, String type) {
        super(id, type);
        this.config = ConfigManager.getInstance().getConfig("config.yml").get();
        //todo: intialize and configure this status effect
        this.damageBase = config.getDouble("status_effect_configuration.void_struck.damage_base");
        this.damageLevel = config.getDouble("status_effect_configuration.void_struck.damage_lv");
        this.rangedPenalty = config.getDouble("status_effect_configuration.void_struck.ranged_damage_penalty");
        this.timeScale = config.getDouble("status_effect_configuration.void_struck.time_scale");

        setParticle(
            Particle.FALLING_OBSIDIAN_TEAR,
            (Double) 1.25,
            new Vector(0.25, 0.25, 0.25),
            16,
            false
        );
    }

    public void onDamaged(EntityDamageEvent e) {
        LivingEntity victim = (LivingEntity) e.getEntity();
        StatusData data = getStatusData(victim.getUniqueId());
        if(data == null) return;
        if(data.getEndTime() < CustomStatusManager.getInstance().getTickCount()) {
            removeStatus(data);
            return;
        }
        Double baseDamageMulti = damageBase + ((data.getEnchantLevel() - 1) * damageLevel) - 1;
        Double scaledDamageMulti = (baseDamageMulti * (1 - timeScale)) + (baseDamageMulti * timeScale * data.getPassedDurationPercent());
        e.setDamage(e.getDamage() * (scaledDamageMulti + 1));
        removeStatus(data);
    }
}