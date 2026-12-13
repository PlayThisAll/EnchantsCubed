package me.athlaeos.enchantssquared.statuses.on_attacked;

import me.athlaeos.enchantssquared.EnchantsSquared;
import me.athlaeos.enchantssquared.config.ConfigManager;
import me.athlaeos.enchantssquared.managers.CustomStatusManager;
import me.athlaeos.enchantssquared.statuses.CustomStatus;
import me.athlaeos.enchantssquared.statuses.StatusData;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.entity.LivingEntity;
import org.bukkit.Particle;
import org.bukkit.util.Vector;

public class VoidTouchedStatus extends CustomStatus implements TriggerOnAttackedStatus {
    private final YamlConfiguration config;
    private final double damageBase;
    private final double damageLevel;
    private final double rangedPenalty;
    private final double timeScale;

    public VoidTouchedStatus(int id, String type) {
        super(id, type);
        this.config = ConfigManager.getInstance().getConfig("config.yml").get();
        //todo: intialize and configure this status effect
        this.damageBase = config.getDouble("status_effect_configuration.void_touched.damage_base");
        this.damageLevel = config.getDouble("status_effect_configuration.void_touched.damage_lv");
        this.rangedPenalty = config.getDouble("status_effect_configuration.void_touched.ranged_damage_penalty");
        this.timeScale = config.getDouble("status_effect_configuration.void_touched.time_scale");

        setParticle(
            Particle.FALLING_OBSIDIAN_TEAR,
            (Double) 1.25,
            new Vector(0.25, 0.25, 0.25),
            8,
            true
        );
    }

    public void onAttacked(EntityDamageByEntityEvent e, LivingEntity realAttacker) {
        LivingEntity victim = (LivingEntity) e.getEntity();
        if(realAttacker == null) return;
        StatusData data = getStatusData(victim.getUniqueId(), realAttacker.getUniqueId());
        if(data == null) return;
        if(data.getEndTime() < CustomStatusManager.getInstance().getTickCount()) {
            removeStatus(data);
            return;
        }
        
        Double baseDamageMulti = damageBase + ((data.getEnchantLevel() - 1) * damageLevel) - 1;
        Double scaledDamageMulti = (baseDamageMulti * (1 - timeScale)) + (baseDamageMulti * timeScale * data.getPassedDurationPercent());
        e.setDamage(e.getDamage() * (scaledDamageMulti + 1));
    }
}