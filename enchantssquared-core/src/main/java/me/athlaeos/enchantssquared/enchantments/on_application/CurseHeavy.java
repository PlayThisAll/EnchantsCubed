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

public class CurseHeavy extends CustomEnchant implements TriggerOnApplicationEnchantment, AttributeEnchantment {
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
    public CurseHeavy(int id, String type) {
        super(id, type);
        this.config = ConfigManager.getInstance().getConfig("config.yml").get();
        this.naturallyCompatibleWith = new HashSet<>(config.getStringList("enchantment_configuration.curse_heavy.compatible_with"));
        this.incompatibleVanillaEnchantments = new HashSet<>(config.getStringList("enchantment_configuration.curse_heavy.incompatible_vanilla_enchantments"));
        this.incompatibleCustomEnchantments = new HashSet<>(config.getStringList("enchantment_configuration.curse_heavy.incompatible_custom_enchantments"));

        this.slowBase = config.getDouble("enchantment_configuration.curse_heavy.slow_base");
        this.slowLv = config.getDouble("enchantment_configuration.curse_heavy.slow_lv");
        this.fatigue = config.getBoolean("enchantment_configuration.curse_heavy.fatigue");
        this.fatigueBase = config.getInt("enchantment_configuration.curse_heavy.fatigue_base");
        this.fatigueLv = config.getInt("enchantment_configuration.curse_heavy.fatigue_lv");
        this.slot = EquipmentSlotGroup.getByName(config.getString("enchantment_configuration.curse_heavy.active_slot"));

        this.icon = ItemUtils.getIconFromConfig(config, "enchantment_configuration.curse_heavy.icon", createIcon(Material.ANVIL));
    }

    private final LevelService levelService = new LevelsFromAllEquipment(this);
    @Override
    public LevelService getLevelService(boolean offHand, LivingEntity entity) {
        return levelService;
    }

    @Override
    public String getDisplayEnchantment() {
        return config.getString("enchantment_configuration.curse_heavy.enchant_name", getType())
                .replace(" %lv_roman%", "")
                .replace(" %lv_number%", "");
    }

    @Override
    public String getDescription() {
        return config.getString("enchantment_configuration.curse_heavy.description");
    }

    @Override
    public boolean isEnabled() {
        return config.getBoolean("enchantment_configuration.curse_heavy.enabled");
    }

    @Override
    public String getRequiredPermission() {
        return "es.enchant.curse_heavy";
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
        return config.getInt("enchantment_configuration.curse_heavy.weight");
    }

    @Override
    public int getMaxLevel() {
        return config.getInt("enchantment_configuration.curse_heavy.max_level");
    }

    @Override
    public int getMaxTableLevel() {
        return config.getInt("enchantment_configuration.curse_heavy.max_level_table");
    }

    @Override
    public boolean isTreasure() {
        return config.getBoolean("enchantment_configuration.curse_heavy.is_treasure");
    }

    @Override
    public boolean isBookOnly() {
        return config.getBoolean("enchantment_configuration.curse_heavy.book_only");
    }

    @Override
    public boolean isTradingEnabled() {
        return config.getBoolean("enchantment_configuration.curse_heavy.trade_enabled");
    }

    @Override
    public int getTradingMinBasePrice() {
        return config.getInt("enchantment_configuration.curse_heavy.trade_cost_base_lower");
    }

    @Override
    public int getTradingMaxBasePrice() {
        return config.getInt("enchantment_configuration.curse_heavy.trade_cost_base_upper");
    }

    @Override
    public int getTradingMinLeveledPrice() {
        return config.getInt("enchantment_configuration.curse_heavy.trade_cost_lv_lower");
    }

    @Override
    public int getTradingMaxLeveledPrice() {
        return config.getInt("enchantment_configuration.curse_heavy.trade_cost_base_upper");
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
    public boolean isCurse() {
        return true;
    }

    @Override
    public Collection<String> getCompatibleItems() {
        return naturallyCompatibleWith;
    }

    private final double slowBase;
    private final double slowLv;
    private final boolean fatigue;
    private final int fatigueBase;
    private final int fatigueLv;
    private final EquipmentSlotGroup slot;

    @Override
    public void onApply(ItemStack i) {
        if(i.getType() == Material.ENCHANTED_BOOK) return;

        int level = CustomEnchantManager.getInstance().getEnchantStrength(i, this.type);
        double slowEffect = slowBase + ((level - 1) * slowLv);
        ItemUtils.itemAddUniqueAttribute(i, CURSE_HEAVY_UUID_MOVE_SPEED, "es_curse_heavy_move_speed", Attribute.MOVEMENT_SPEED, -slowEffect, AttributeModifier.Operation.ADD_SCALAR, slot);
        if(fatigue)  {
            double fatigueEffect = fatigueBase + ((level - 1) * fatigueLv);
            ItemUtils.itemAddUniqueAttribute(i, CURSE_HEAVY_UUID_MINING_SPEED, "es_curse_heavy_mining_speed", Attribute.BLOCK_BREAK_SPEED, -fatigueEffect, AttributeModifier.Operation.ADD_SCALAR, slot);
        }
    }

    public static final UUID CURSE_HEAVY_UUID_MOVE_SPEED = UUID.fromString("03df8c9c-0071-44d7-8b02-3db88f060c64");
    public static final UUID CURSE_HEAVY_UUID_MINING_SPEED = UUID.fromString("e5d22b0d-6993-4029-9328-74a223bfeb11");

    @Override
    public void cleanAttribute(LivingEntity e) {
        EntityUtils.entityRemoveUniqueAttribute(e, "es_curse_heavy_move_speed", Attribute.MOVEMENT_SPEED);
        if(fatigue) {
            EntityUtils.entityRemoveUniqueAttribute(e, "es_curse_heavy_mining_speed", Attribute.BLOCK_BREAK_SPEED);
        }
    }

    public void onRemove(ItemStack i) {
        ItemUtils.itemRemoveUniqueAttribute(i, "es_curse_heavy_move_speed", Attribute.MOVEMENT_SPEED);
    if(fatigue)  {
            ItemUtils.itemRemoveUniqueAttribute(i, "es_curse_heavy_mining_speed", Attribute.BLOCK_BREAK_SPEED);
        }
    }
}