package me.athlaeos.enchantssquared.enchantments.on_application;

import me.athlaeos.enchantssquared.AttributeEnchantment;
import me.athlaeos.enchantssquared.config.ConfigManager;
import me.athlaeos.enchantssquared.domain.MaterialClassType;
import me.athlaeos.enchantssquared.enchantments.CustomEnchant;
import me.athlaeos.enchantssquared.enchantments.LevelService;
import me.athlaeos.enchantssquared.enchantments.LevelsFromAllEquipment;
import me.athlaeos.enchantssquared.managers.CustomEnchantManager;
import me.athlaeos.enchantssquared.utility.ItemUtils;
import org.bukkit.Material;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.HashSet;
import java.util.UUID;

public class Haste extends CustomEnchant implements TriggerOnApplicationEnchantment, AttributeEnchantment {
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
    public Haste(int id, String type) {
        super(id, type);
        this.config = ConfigManager.getInstance().getConfig("config.yml").get();
        this.naturallyCompatibleWith = new HashSet<>(config.getStringList("enchantment_configuration.haste.compatible_with"));
        this.incompatibleVanillaEnchantments = new HashSet<>(config.getStringList("enchantment_configuration.haste.incompatible_vanilla_enchantments"));
        this.incompatibleCustomEnchantments = new HashSet<>(config.getStringList("enchantment_configuration.haste.incompatible_custom_enchantments"));

        this.hasteBase = config.getDouble("enchantment_configuration.haste.haste_base");
        this.hasteLv = config.getDouble("enchantment_configuration.haste.haste_lv");
        this.slot = EquipmentSlotGroup.getByName(config.getString("enchantment_configuration.haste.active_slot"));

        this.icon = ItemUtils.getIconFromConfig(config, "enchantment_configuration.haste.icon", createIcon(Material.GOLDEN_PICKAXE));
    }

    private final LevelService levelService = new LevelsFromAllEquipment(this);
    @Override
    public LevelService getLevelService(boolean offHand, LivingEntity entity) {
        return levelService;
    }

    @Override
    public String getDisplayEnchantment() {
        return config.getString("enchantment_configuration.haste.enchant_name", getType())
                .replace(" %lv_roman%", "")
                .replace(" %lv_number%", "");
    }

    @Override
    public String getDescription() {
        return config.getString("enchantment_configuration.haste.description");
    }

    @Override
    public boolean isEnabled() {
        return config.getBoolean("enchantment_configuration.haste.enabled");
    }

    @Override
    public String getRequiredPermission() {
        return "es.enchant.haste";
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
        return config.getInt("enchantment_configuration.haste.weight");
    }

    @Override
    public int getMaxLevel() {
        return config.getInt("enchantment_configuration.haste.max_level");
    }

    @Override
    public int getMaxTableLevel() {
        return config.getInt("enchantment_configuration.haste.max_level_table");
    }

    @Override
    public boolean isTreasure() {
        return config.getBoolean("enchantment_configuration.haste.is_treasure");
    }

    @Override
    public boolean isBookOnly() {
        return config.getBoolean("enchantment_configuration.haste.book_only");
    }

    @Override
    public boolean isTradingEnabled() {
        return config.getBoolean("enchantment_configuration.haste.trade_enabled");
    }

    @Override
    public int getTradingMinBasePrice() {
        return config.getInt("enchantment_configuration.haste.trade_cost_base_lower");
    }

    @Override
    public int getTradingMaxBasePrice() {
        return config.getInt("enchantment_configuration.haste.trade_cost_base_upper");
    }

    @Override
    public int getTradingMinLeveledPrice() {
        return config.getInt("enchantment_configuration.haste.trade_cost_lv_lower");
    }

    @Override
    public int getTradingMaxLeveledPrice() {
        return config.getInt("enchantment_configuration.haste.trade_cost_base_upper");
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

    private final double hasteBase;
    private final double hasteLv;
    private final EquipmentSlotGroup slot;

    public void onApply(ItemStack i) {
        if(i.getType() == Material.ENCHANTED_BOOK) return;

        int level = CustomEnchantManager.getInstance().getEnchantStrength(i, this.type);
        double hasteBoost = hasteBase + ((level - 1) * hasteLv);
        ItemUtils.itemAddUniqueAttribute(i, HASTE_MINING_UUID, "es_haste_mining", Attribute.BLOCK_BREAK_SPEED, hasteBoost, AttributeModifier.Operation.ADD_SCALAR, slot);
        ItemUtils.itemAddUniqueAttribute(i, HASTE_ATTACK_UUID, "es_haste_attack", Attribute.ATTACK_SPEED, hasteBoost / 2, AttributeModifier.Operation.ADD_SCALAR, slot);
    }

    public static final UUID HASTE_MINING_UUID = UUID.fromString("a556fcd1-03e4-4001-b37d-9f955cf26372");
    public static final UUID HASTE_ATTACK_UUID = UUID.fromString("7432330c-7f1e-400e-98b1-640c40123875");

    @Override
    public void cleanAttribute(LivingEntity e) {}

    public void onRemove(ItemStack i) {
        ItemUtils.itemRemoveUniqueAttribute(i, "es_haste_mining", Attribute.BLOCK_BREAK_SPEED);
        ItemUtils.itemRemoveUniqueAttribute(i, "es_haste_attack", Attribute.ATTACK_SPEED);
    }
}