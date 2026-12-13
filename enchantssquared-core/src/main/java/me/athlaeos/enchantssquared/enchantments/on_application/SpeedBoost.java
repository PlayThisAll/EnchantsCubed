package me.athlaeos.enchantssquared.enchantments.on_application;

import me.athlaeos.enchantssquared.AttributeEnchantment;
import me.athlaeos.enchantssquared.config.ConfigManager;
import me.athlaeos.enchantssquared.domain.MaterialClassType;
import me.athlaeos.enchantssquared.enchantments.CustomEnchant;
import me.athlaeos.enchantssquared.enchantments.LevelService;
import me.athlaeos.enchantssquared.enchantments.LevelsFromAllEquipment;
import me.athlaeos.enchantssquared.managers.CustomEnchantManager;
import me.athlaeos.enchantssquared.utility.EntityUtils;
import me.athlaeos.enchantssquared.utility.ItemUtils;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.HashSet;
import java.util.UUID;

public class SpeedBoost extends CustomEnchant implements TriggerOnApplicationEnchantment, AttributeEnchantment {
    private final YamlConfiguration config;
    private final Collection<String> incompatibleVanillaEnchantments;
    private final Collection<String> incompatibleCustomEnchantments;
    /**
     * Constructor for a Custom Enchant. The type and id must be unique and the type will automatically be uppercased
     * by convention.
     * The id will be used on the item to store the enchantment and thus must be consistent, or it will risk
     * changing existing enchantments on item or simply invalidate the enchantment entirely.
     *
     * @param id   the identifying id of this custom enchant.
     * @param type the identifying type of this custom enchant.
     */
    public SpeedBoost(int id, String type) {
        super(id, type);
        this.config = ConfigManager.getInstance().getConfig("config.yml").get();
        this.naturallyCompatibleWith = new HashSet<>(config.getStringList("enchantment_configuration.speed_boost.compatible_with"));
        this.incompatibleVanillaEnchantments = new HashSet<>(config.getStringList("enchantment_configuration.speed_boost.incompatible_vanilla_enchantments"));
        this.incompatibleCustomEnchantments = new HashSet<>(config.getStringList("enchantment_configuration.speed_boost.incompatible_custom_enchantments"));

        this.speedBase = config.getDouble("enchantment_configuration.speed_boost.speed_base");
        this.speedLv = config.getDouble("enchantment_configuration.speed_boost.speed_lv");
        this.slot = EquipmentSlotGroup.getByName(config.getString("enchantment_configuration.speed_boost.active_slot"));

        this.icon = ItemUtils.getIconFromConfig(config, "enchantment_configuration.speed_boost.icon", createIcon(Material.FEATHER));
    }

    private final LevelService levelService = new LevelsFromAllEquipment(this);
    @Override
    public LevelService getLevelService(boolean offHand, LivingEntity entity) {
        return levelService;
    }

    @Override
    public String getDisplayEnchantment() {
        return config.getString("enchantment_configuration.speed_boost.enchant_name", getType())
                .replace(" %lv_roman%", "")
                .replace(" %lv_number%", "");
    }

    @Override
    public String getDescription() {
        return config.getString("enchantment_configuration.speed_boost.description");
    }

    @Override
    public boolean isEnabled() {
        return config.getBoolean("enchantment_configuration.speed_boost.enabled");
    }

    @Override
    public String getRequiredPermission() {
        return "es.enchant.speed_boost";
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
        return config.getInt("enchantment_configuration.speed_boost.weight");
    }

    @Override
    public int getMaxLevel() {
        return config.getInt("enchantment_configuration.speed_boost.max_level");
    }

    @Override
    public int getMaxTableLevel() {
        return config.getInt("enchantment_configuration.speed_boost.max_level_table");
    }

    @Override
    public boolean isTreasure() {
        return config.getBoolean("enchantment_configuration.speed_boost.is_treasure");
    }

    @Override
    public boolean isBookOnly() {
        return config.getBoolean("enchantment_configuration.speed_boost.book_only");
    }

    @Override
    public boolean isTradingEnabled() {
        return config.getBoolean("enchantment_configuration.speed_boost.trade_enabled");
    }

    @Override
    public int getTradingMinBasePrice() {
        return config.getInt("enchantment_configuration.speed_boost.trade_cost_base_lower");
    }

    @Override
    public int getTradingMaxBasePrice() {
        return config.getInt("enchantment_configuration.speed_boost.trade_cost_base_upper");
    }

    @Override
    public int getTradingMinLeveledPrice() {
        return config.getInt("enchantment_configuration.speed_boost.trade_cost_lv_lower");
    }

    @Override
    public int getTradingMaxLeveledPrice() {
        return config.getInt("enchantment_configuration.speed_boost.trade_cost_base_upper");
    }

    private final ItemStack icon;
    @Override
    public ItemStack getIcon() {
        return icon;
    }


    @Override
    public String getWorldGuardFlagName() {
        return null;
    }

    @Override
    public Collection<String> getCompatibleItems() {
        return naturallyCompatibleWith;
    }

    private final double speedBase;
    private final double speedLv;
    private final EquipmentSlotGroup slot;
    
    @Override
    public void onApply(ItemStack i) {
        if(i.getType() == Material.ENCHANTED_BOOK) return;

        int level = CustomEnchantManager.getInstance().getEnchantStrength(i, this.type);
        double speedBoost = speedBase + ((level - 1) * speedLv);
        ItemUtils.itemAddUniqueAttribute(i, SPEED_BOOST_UUID, "es_speed_boost", Attribute.MOVEMENT_SPEED, speedBoost, AttributeModifier.Operation.ADD_SCALAR, slot);
    }

    public static final UUID SPEED_BOOST_UUID = UUID.fromString("459f6611-3126-4130-a793-5d5360df0a2e");

    @Override
    public void cleanAttribute(LivingEntity e) {
        EntityUtils.entityRemoveUniqueAttribute(e, "es_speed_boost", Attribute.MOVEMENT_SPEED);
    }

    public void onRemove(ItemStack i) {
        ItemUtils.itemRemoveUniqueAttribute(i, "es_speed_boost", Attribute.MOVEMENT_SPEED);
    }
}