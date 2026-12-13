package me.athlaeos;

import me.athlaeos.enchantssquared.EnchantsSquared;
import me.athlaeos.enchantssquared.version.NMS;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

public class NMS_v1_21_R3 implements NMS {
    @Override
    public void entityAddUniqueAttribute(LivingEntity e, UUID uuid, String identifier, Attribute type, double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = e.getAttribute(type);
        if (instance != null) {
            NamespacedKey key = new NamespacedKey(EnchantsSquared.getPlugin(), identifier);
            instance.getModifiers().stream().filter(m -> m != null && (m.getKey().equals(key) || m.getName().equals(identifier))).forEach(instance::removeModifier);
            if (amount != 0) instance.addModifier(new AttributeModifier(key, amount, operation, EquipmentSlotGroup.ANY));
        }
    }

    @Override
    public boolean entityHasUniqueAttribute(LivingEntity e, UUID uuid, String identifier, Attribute type) {
        AttributeInstance instance = e.getAttribute(type);
        NamespacedKey key = new NamespacedKey(EnchantsSquared.getPlugin(), identifier);
        return instance != null && instance.getModifiers().stream().anyMatch(m -> m != null && (m.getKey().equals(key) || m.getName().equals(identifier)));
    }

    @Override
    public double entityGetUniqueAttributeValue(LivingEntity e, UUID uuid, String identifier, Attribute type) {
        AttributeInstance instance = e.getAttribute(type);
        NamespacedKey key = new NamespacedKey(EnchantsSquared.getPlugin(), identifier);
        if (instance != null) return instance.getModifiers().stream().filter(m -> m != null  && (m.getKey().equals(key) || m.getName().equals(identifier))).map(AttributeModifier::getAmount).findFirst().orElse(0D);
        return 0;
    }

    @Override
    public void entityRemoveUniqueAttribute(LivingEntity e, String identifier, Attribute type){
        AttributeInstance instance = e.getAttribute(type);
        NamespacedKey key = new NamespacedKey(EnchantsSquared.getPlugin(), identifier);
        if (instance != null) instance.getModifiers().stream().filter(m -> m != null && (m.getKey().equals(key) || m.getName().equals(identifier))).forEach(instance::removeModifier);
    }

        @Override
    public void itemAddUniqueAttribute(ItemStack i, UUID uuid, String identifier, Attribute type, double amount, AttributeModifier.Operation operation, EquipmentSlotGroup slot) {
        ItemMeta itemMeta = i.getItemMeta();
        if (itemMeta != null){
            NamespacedKey key = new NamespacedKey(EnchantsSquared.getPlugin(), identifier);
            itemMeta.getAttributeModifiers(type).stream().filter(m -> m != null && (m.getKey().equals(key) || m.getName().equals(identifier))).forEach(m -> itemMeta.removeAttributeModifier(type, m));
            if (amount != 0) itemMeta.addAttributeModifier(type, new AttributeModifier(uuid, identifier, amount, operation));
        }
    }

    @Override
    public boolean itemHasUniqueAttribute(ItemStack i, UUID uuid, String identifier, Attribute type) {
        ItemMeta itemMeta = i.getItemMeta();
        NamespacedKey key = new NamespacedKey(EnchantsSquared.getPlugin(), identifier);
        return itemMeta.getAttributeModifiers() != null && itemMeta.getAttributeModifiers(type).stream().anyMatch(m -> m != null && (m.getKey().equals(key) || m.getName().equals(identifier)));
    }

    @Override
    public double itemGetUniqueAttributeValue(ItemStack i, UUID uuid, String identifier, Attribute type) {
        ItemMeta itemMeta = i.getItemMeta();
        NamespacedKey key = new NamespacedKey(EnchantsSquared.getPlugin(), identifier);
        if (itemMeta.getAttributeModifiers() != null) return itemMeta.getAttributeModifiers(type).stream().filter(m -> m != null && (m.getKey().equals(key) || m.getName().equals(identifier))).map(AttributeModifier::getAmount).findFirst().orElse(0D);
        return 0;
    }

    @Override
    public void itemRemoveUniqueAttribute(ItemStack i, String identifier, Attribute type) {
        ItemMeta itemMeta = i.getItemMeta();
        NamespacedKey key = new NamespacedKey(EnchantsSquared.getPlugin(), identifier);
        if (itemMeta != null) itemMeta.getAttributeModifiers(type).stream().filter(m -> m != null && (m.getKey().equals(key) || m.getName().equals(identifier))).forEach(m -> itemMeta.removeAttributeModifier(type, m));
    }
}