package ua.darkphantom1337.pvptoogle;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PVPCMD implements CommandExecutor {

	private Main plugin;

	public PVPCMD(Main plugin) {
		this.plugin = plugin;
	}

	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
		if (args.length == 0 && sender instanceof Player) {
			if (sender.hasPermission("pvptoogle.use")) {
				Player p = (Player) sender;
				String wname = p.getWorld().getName();
				if (plugin.enabled_worlds.contains(wname)) {
					if (plugin.is_allow_pvp.get(wname))
						sender.sendMessage(plugin.cfg.getMsg("pvpStatus.on"));
					else 
						sender.sendMessage(plugin.cfg.getMsg("pvpStatus.off"));
					return true;
				}else {
					sender.sendMessage(plugin.cfg.getMsg("NoWorld"));
					return false;
				}
			} else {
				sender.sendMessage(plugin.cfg.getMsg("NoPerm"));
				return false;
			}
		}
		if (args.length == 1 && sender instanceof Player) {
			if (sender.hasPermission("pvptoogle.admin")) {
				if (args[0].equals("on")) {
					plugin.cfg.setEnable(true);
					sender.sendMessage(plugin.cfg.getMsg("worldEdited"));
					return true;
				} 
				if (args[0].equals("off")) {
					plugin.cfg.setEnable(false);
					sender.sendMessage(plugin.cfg.getMsg("worldEdited"));
					return true;
				} 
				if (args[0].equals("reload")) {
					plugin.cfg.reloadCfgFile();
					plugin.reload();
					sender.sendMessage(plugin.cfg.getMsg("configReloaded"));
					return true;
				}
				return false;			
			} else {
				sender.sendMessage(plugin.cfg.getMsg("NoPerm"));
				return false;
			}
		}
		if (args.length == 1 && sender.hasPermission("pvptoogle.admin")) {
			if (args[0].equals("reload")) {
				plugin.cfg.reloadCfgFile();
				plugin.reload();
				sender.sendMessage(plugin.cfg.getMsg("configReloaded"));
				return true;
			}
		}

		return false;
	}

}
