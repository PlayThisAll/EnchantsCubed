package me.athlaeos.enchantssquared.listeners;

import me.athlaeos.enchantssquared.AttributeEnchantment;
import me.athlaeos.enchantssquared.EnchantsSquared;
import me.athlaeos.enchantssquared.enchantments.CustomEnchant;
import me.athlaeos.enchantssquared.enchantments.on_application.TriggerOnApplicationEnchantment;
import me.athlaeos.enchantssquared.managers.CustomEnchantManager;
import me.athlaeos.enchantssquared.managers.EntityEquipmentCacheManager;
import me.athlaeos.enchantssquared.utility.ItemUtils;

import java.util.Map;
import java.util.Map.Entry;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

public class LeaveJoinListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent e){
        EntityEquipmentCacheManager.getInstance().getAndCacheEquipment(e.getPlayer());
        //clean up after changing enchants to onApplication type- there are players on the server, including me having those so ye.
        clearEntityAttributes(e.getPlayer());
        for (ItemStack item : e.getPlayer().getInventory().getStorageContents()) {
            if(ItemUtils.isAirOrNull(item)) continue;
            Map<CustomEnchant, Integer> customEnchants = CustomEnchantManager.getInstance().getItemsEnchantsFromPDC(item);
            for (Entry<CustomEnchant, Integer> customEnchant : customEnchants.entrySet()){
                if (customEnchant.getKey() instanceof TriggerOnApplicationEnchantment onApplicationEnchantment){
                    onApplicationEnchantment.onApply(item);
                }
            }
        }
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent e){
        clearEntityAttributes(e.getPlayer());
    }

    private void clearEntityAttributes(Player p) {
        for (CustomEnchant enchant : CustomEnchantManager.getInstance().getAllEnchants().values()){
            if (enchant instanceof AttributeEnchantment){
                AttributeEnchantment attributeEnchantment = (AttributeEnchantment) enchant;
                attributeEnchantment.cleanAttribute(p);
            }
        }
    }
}
