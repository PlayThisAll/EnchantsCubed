package me.athlaeos.enchantssquared.enchantments.on_attack;

import me.athlaeos.enchantssquared.EnchantsSquared;
import me.athlaeos.enchantssquared.config.ConfigManager;
import me.athlaeos.enchantssquared.enchantments.*;
import me.athlaeos.enchantssquared.domain.MaterialClassType;
import me.athlaeos.enchantssquared.utility.ItemUtils;
import me.athlaeos.enchantssquared.managers.CustomStatusManager;
import me.athlaeos.enchantssquared.statuses.CustomStatus;
import me.athlaeos.enchantssquared.statuses.StatusData;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.HashSet;

public class VoidTouch extends CustomEnchant implements TriggerOnAttackEnchantment {

    private final double time_base;
    private final double time_lv;
    private final String statusEffect;
    private final YamlConfiguration config;
    private final Collection<String> incompatibleVanillaEnchantments;
    private final Collection<String> incompatibleCustomEnchantments;

    public VoidTouch(int id, String type) {
        super(id, type);
        this.config = ConfigManager.getInstance().getConfig("config.yml").get();
        this.time_base = config.getDouble("enchantment_configuration.void_touch.time_base");
        this.time_lv = config.getDouble("enchantment_configuration.void_touch.time_lv");
        this.naturallyCompatibleWith = new HashSet<>(config.getStringList("enchantment_configuration.void_touch.compatible_with"));
        this.incompatibleVanillaEnchantments = new HashSet<>(config.getStringList("enchantment_configuration.void_touch.incompatible_vanilla_enchantments"));
        this.incompatibleCustomEnchantments = new HashSet<>(config.getStringList("enchantment_configuration.void_touch.incompatible_custom_enchantments"));
        this.statusEffect = "void_touched";

        this.icon = ItemUtils.getIconFromConfig(config, "enchantment_configuration.void_touch.icon", createIcon(Material.CRYING_OBSIDIAN));
    }

    private final LevelService mainHandLevels = new LevelsFromMainHandAndEquipment(this);
    private final LevelService offHandLevels = new LevelsFromOffHandAndEquipment(this);
    @Override
    public LevelService getLevelService(boolean offHand, LivingEntity entity) {
        return offHand ? offHandLevels : mainHandLevels;
    }

    @Override
    public void onAttack(EntityDamageByEntityEvent e, int level, LivingEntity realAttacker) {
        LivingEntity victim = (LivingEntity) e.getEntity();
        if (shouldEnchantmentCancel(level, realAttacker, victim.getLocation())) return;
        CustomStatus statusEffectClass = CustomStatusManager.getInstance().getStatusFromType(this.statusEffect);
        StatusData data = statusEffectClass.getStatusData(victim.getUniqueId());
        if(data != null) return;
        long length = Double.valueOf(time_base + ((level - 1) * time_lv)).longValue();
        Bukkit.getScheduler().runTaskLater(EnchantsSquared.getPlugin(), () -> {statusEffectClass.addStatus(victim.getUniqueId(), realAttacker.getUniqueId(), length, level);}, 1L);
    }

    @Override
    public String getDisplayEnchantment() {
        return config.getString("enchantment_configuration.void_touch.enchant_name", getType())
                .replace(" %lv_roman%", "")
                .replace(" %lv_number%", "");
    }

    @Override
    public String getDescription() {
        return config.getString("enchantment_configuration.void_touch.description");
    }

    @Override
    public boolean isEnabled() {
        return config.getBoolean("enchantment_configuration.void_touch.enabled");
    }

    @Override
    public String getRequiredPermission() {
        return "es.enchant.void_touch";
    }

    @Override
    public boolean conflictsWithEnchantment(String enchantment) {
        return incompatibleCustomEnchantments.contains(enchantment) || incompatibleVanillaEnchantments.contains(enchantment);
    }

    private final Collection<String> naturallyCompatibleWith;
    @Override
    public boolean isNaturallyCompatible(Material material) {
        return MaterialClassType.isMatchingClass(material, naturallyCompatibleWith);
    }

    @Override
    public boolean isFunctionallyCompatible(Material material) {
        return true;
    }

    @Override
    public int getWeight() {
        return config.getInt("enchantment_configuration.void_touch.weight");
    }

    @Override
    public int getMaxLevel() {
        return config.getInt("enchantment_configuration.void_touch.max_level");
    }

    @Override
    public int getMaxTableLevel() {
        return config.getInt("enchantment_configuration.void_touch.max_level_table");
    }

    @Override
    public boolean isTreasure() {
        return config.getBoolean("enchantment_configuration.void_touch.is_treasure");
    }

    @Override
    public boolean isBookOnly() {
        return config.getBoolean("enchantment_configuration.void_touch.book_only");
    }

    @Override
    public boolean isTradingEnabled() {
        return config.getBoolean("enchantment_configuration.void_touch.trade_enabled");
    }

    @Override
    public int getTradingMinBasePrice() {
        return config.getInt("enchantment_configuration.void_touch.trade_cost_base_lower");
    }

    @Override
    public int getTradingMaxBasePrice() {
        return config.getInt("enchantment_configuration.void_touch.trade_cost_base_upper");
    }

    @Override
    public int getTradingMinLeveledPrice() {
        return config.getInt("enchantment_configuration.void_touch.trade_cost_lv_lower");
    }

    @Override
    public int getTradingMaxLeveledPrice() {
        return config.getInt("enchantment_configuration.void_touch.trade_cost_base_upper");
    }

    private final ItemStack icon;
    @Override
    public ItemStack getIcon() {
        return icon;
    }

    @Override
    public String getWorldGuardFlagName() {
        return "es-deny-void-touch";
    }

    @Override
    public Collection<String> getCompatibleItems() {
        return naturallyCompatibleWith;
    }
}
