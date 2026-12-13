package me.athlaeos.enchantssquared.version;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public interface NMS {
    void entityAddUniqueAttribute(LivingEntity e, UUID uuid, String identifier, Attribute type, double amount, AttributeModifier.Operation operation);
    boolean entityHasUniqueAttribute(LivingEntity e, UUID uuid, String identifier, Attribute type);
    double entityGetUniqueAttributeValue(LivingEntity e, UUID uuid, String identifier, Attribute type);
    void entityRemoveUniqueAttribute(LivingEntity e, String identifier, Attribute type);
    void itemAddUniqueAttribute(ItemStack i, UUID uuid, String identifier, Attribute type, double amount, AttributeModifier.Operation operation, EquipmentSlotGroup slot);
    boolean itemHasUniqueAttribute(ItemStack i, UUID uuid, String identifier, Attribute type);
    double itemGetUniqueAttributeValue(ItemStack i, UUID uuid, String identifier, Attribute type);
    void itemRemoveUniqueAttribute(ItemStack i, String identifier, Attribute type);
}
