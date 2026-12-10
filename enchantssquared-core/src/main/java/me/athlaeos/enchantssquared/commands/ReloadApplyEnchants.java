package me.athlaeos.enchantssquared.commands;

import me.athlaeos.enchantssquared.EnchantsSquared;
import me.athlaeos.enchantssquared.config.ConfigManager;
import me.athlaeos.enchantssquared.enchantments.CustomEnchant;
import me.athlaeos.enchantssquared.enchantments.on_application.TriggerOnApplicationEnchantment;
import me.athlaeos.enchantssquared.managers.CustomEnchantManager;
import me.athlaeos.enchantssquared.utility.ChatUtils;
import me.athlaeos.enchantssquared.utility.ItemUtils;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class ReloadApplyEnchants implements Command {
	private final String reload_items_description;

	public ReloadApplyEnchants(){
		reload_items_description = ConfigManager.getInstance().getConfig("translations.yml").get().getString("reload_items_description");
	}

	@Override
	public boolean execute(CommandSender sender, String[] args) {
		for (String config : ConfigManager.getInstance().getConfigs().keySet()){
			ConfigManager.getInstance().getConfigs().get(config).reload();
		}

		Player executor = ((Player) sender);
		if(args[2] == null) executor = Bukkit.getPlayer(args[2]);

		for (ItemStack item : executor.getPlayer().getInventory().getStorageContents()) {
            if(ItemUtils.isAirOrNull(item)) continue;
            Map<CustomEnchant, Integer> customEnchants = CustomEnchantManager.getInstance().getItemsEnchantsFromPDC(item);
            for (Entry<CustomEnchant, Integer> customEnchant : customEnchants.entrySet()){
                if (customEnchant.getKey() instanceof TriggerOnApplicationEnchantment onApplicationEnchantment){
                    onApplicationEnchantment.onApply(item);
                }
            }
        }

		return true;
	}

	@Override
	public String[] getRequiredPermission() {
		return new String[]{"es.reloadItems"};
	}

	@Override
	public String getFailureMessage() {
		return "&4/es reloadItems";
	}

	@Override
	public String[] getHelpEntry() {
		return new String[]{
				ChatUtils.chat("&8&m                                             "),
				ChatUtils.chat("&d/es reloadItems"),
				ChatUtils.chat("&7" + reload_items_description),
				ChatUtils.chat("&7> &des.reloadItems")
		};
	}

	@Override
	public List<String> getSubcommandArgs(CommandSender sender, String[] args) {
		if (args.length == 2){
			return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
		}
		return null;
	}
}
