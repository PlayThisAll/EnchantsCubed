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

public class ReinforcedPlating extends CustomEnchant implements TriggerOnApplicationEnchantment, AttributeEnchantment {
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
    public ReinforcedPlating(int id, String type) {
        super(id, type);
        this.config = ConfigManager.getInstance().getConfig("config.yml").get();
        this.naturallyCompatibleWith = new HashSet<>(config.getStringList("enchantment_configuration.reinforced_plating.compatible_with"));
        this.incompatibleVanillaEnchantments = new HashSet<>(config.getStringList("enchantment_configuration.reinforced_plating.incompatible_vanilla_enchantments"));
        this.incompatibleCustomEnchantments = new HashSet<>(config.getStringList("enchantment_configuration.reinforced_plating.incompatible_custom_enchantments"));

        this.armorBase = config.getDouble("enchantment_configuration.reinforced_plating.armor_base");
        this.armorLv = config.getDouble("enchantment_configuration.reinforced_plating.armor_lv");
        this.slot = EquipmentSlotGroup.getByName(config.getString("enchantment_configuration.reinforced_plating.active_slot"));

        this.icon = ItemUtils.getIconFromConfig(config, "enchantment_configuration.reinforced_plating.icon", createIcon(Material.IRON_BLOCK));
    }

    private final LevelService levelService = new LevelsFromAllEquipment(this);
    @Override
    public LevelService getLevelService(boolean offHand, LivingEntity entity) {
        return levelService;
    }

    @Override
    public String getDisplayEnchantment() {
        return config.getString("enchantment_configuration.reinforced_plating.enchant_name", getType())
                .replace(" %lv_roman%", "")
                .replace(" %lv_number%", "");
    }

    @Override
    public String getDescription() {
        return config.getString("enchantment_configuration.reinforced_plating.description");
    }

    @Override
    public boolean isEnabled() {
        return config.getBoolean("enchantment_configuration.reinforced_plating.enabled");
    }

    @Override
    public String getRequiredPermission() {
        return "es.enchant.reinforced_plating";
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
        return config.getInt("enchantment_configuration.reinforced_plating.weight");
    }

    @Override
    public int getMaxLevel() {
        return config.getInt("enchantment_configuration.reinforced_plating.max_level");
    }

    @Override
    public int getMaxTableLevel() {
        return config.getInt("enchantment_configuration.reinforced_plating.max_level_table");
    }

    @Override
    public boolean isTreasure() {
        return config.getBoolean("enchantment_configuration.reinforced_plating.is_treasure");
    }

    @Override
    public boolean isBookOnly() {
        return config.getBoolean("enchantment_configuration.reinforced_plating.book_only");
    }

    @Override
    public boolean isTradingEnabled() {
        return config.getBoolean("enchantment_configuration.reinforced_plating.trade_enabled");
    }

    @Override
    public int getTradingMinBasePrice() {
        return config.getInt("enchantment_configuration.reinforced_plating.trade_cost_base_lower");
    }

    @Override
    public int getTradingMaxBasePrice() {
        return config.getInt("enchantment_configuration.reinforced_plating.trade_cost_base_upper");
    }

    @Override
    public int getTradingMinLeveledPrice() {
        return config.getInt("enchantment_configuration.reinforced_plating.trade_cost_lv_lower");
    }

    @Override
    public int getTradingMaxLeveledPrice() {
        return config.getInt("enchantment_configuration.reinforced_plating.trade_cost_base_upper");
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

    private final double armorBase;
    private final double armorLv;
    private final EquipmentSlotGroup slot;

    @Override
    public void onApply(ItemStack i) {
        if(i.getType() == Material.ENCHANTED_BOOK) return;

        int level = CustomEnchantManager.getInstance().getEnchantStrength(i, this.type);
        double armorBoost = armorBase + ((level - 1) * armorLv);
        ItemUtils.itemAddUniqueAttribute(i, PLATING_UUID, "es_reinforced_plating", Attribute.ARMOR, armorBoost, AttributeModifier.Operation.ADD_NUMBER, slot);
    }

    public static final UUID PLATING_UUID = UUID.fromString("cbc54ab3-9fa8-40d1-b4ad-8b87ed81ba50");

    @Override
    public void cleanAttribute(LivingEntity e) {
        EntityUtils.entityRemoveUniqueAttribute(e, "es_reinforced_plating", Attribute.ARMOR);
    }

    public void onRemove(ItemStack i) {
        ItemUtils.itemRemoveUniqueAttribute(i, "es_reinforced_plating", Attribute.ARMOR);
    }
}