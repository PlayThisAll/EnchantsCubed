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

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;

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
        NamespacedKey key = new NamespacedKey(EnchantsSquared.getPlugin(), identifier);
        ItemAttributeModifiers.Builder modifiers = ItemAttributeModifiers.itemAttributes();
        for(ItemAttributeModifiers.Entry modifier : i.getData(DataComponentTypes.ATTRIBUTE_MODIFIERS).modifiers()) {
            if(modifier.modifier().getName().equals(identifier)) continue;
            modifiers.addModifier(modifier.attribute(), modifier.modifier());
        }
        modifiers.addModifier(type, new AttributeModifier(key, amount, operation, slot));
        i.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, modifiers);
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
        ItemAttributeModifiers.Builder modifiers = ItemAttributeModifiers.itemAttributes();
        for(ItemAttributeModifiers.Entry modifier : i.getData(DataComponentTypes.ATTRIBUTE_MODIFIERS).modifiers()) {
            if(modifier.modifier().getName().equals(identifier)) continue;
            modifiers.addModifier(modifier.attribute(), modifier.modifier());
        }
        i.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, modifiers);
    }
}