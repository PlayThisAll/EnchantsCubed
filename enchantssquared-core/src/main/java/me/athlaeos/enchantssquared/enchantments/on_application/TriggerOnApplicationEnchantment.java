package me.athlaeos.enchantssquared.enchantments.on_application;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface TriggerOnApplicationEnchantment {
    /**
     * Applies enchantment attributes on application
     * @param i target item for recieve the attribute
     */
    void onApply(ItemStack i);

    /**
     * Applies enchantment attribute onto the item upon logging in, to make sure that the item gets the attribute modifier.
     * @param p target player to process the update.
     */
    default void onLoad(Player p) {
        //nothing- idk
    };
    //side note, I am PAINFULLY aware that it doesn't solve the items that exist in the world, some random grave, chests, or armor stands. listen- it's best I can do.
    //maybe I could get a command to reload a certain player- but ye. Best it exists as soon as possible.

    /**
     * Removes enchantment attributes when removing the enchant
     * @param i target item to remove the attribute from
     */
    void onRemove(ItemStack i);

    
}
