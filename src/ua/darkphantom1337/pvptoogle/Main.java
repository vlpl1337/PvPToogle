package ua.darkphantom1337.pvptoogle;

import java.util.HashMap;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class Main extends JavaPlugin implements Listener {

	public ConfigFile cfg;

	public Boolean pvp_allow = false;

	public HashMap<String, Boolean> is_allow_pvp = new HashMap<String, Boolean>();
	public List<String> enabled_worlds;
	public Boolean is_send_in_enable = false, is_send_in_disable = false;

	public void onEnable() {
		try {
			cfg = new ConfigFile(this, "config.yml");
			enabled_worlds = cfg.getEnabledWorlds();
			Bukkit.getPluginManager().registerEvents(this, this);
			startInfoHandler();
			getCommand("pvp").setExecutor(new PVPCMD(this));
			getLogger().info("" + Bukkit.getWorlds().get(0).getTime());
			Bukkit.getConsoleSender()
					.sendMessage("§a[§ePvPToogle§a] §f-> §aPlugin succesfully enabled! // by Darkphantom1337, 2020++");
		} catch (Exception e) {
			Bukkit.getConsoleSender()
					.sendMessage("§c[§ePvPToogle§c] §f-> §cError in enabling plugin! Plugin disabled!\nError:"
							+ e.getLocalizedMessage());
			this.setEnabled(false);
		}
	}

	public void reload() {
		enabled_worlds = cfg.getEnabledWorlds();
	}

	public void onDisable() {
		Bukkit.getConsoleSender()
				.sendMessage("§c[§ePvPToogle§c] §f-> §cPlugin succesfully disabled! // by Darkphantom1337, 2020");
	}

	public void startInfoHandler() {
		new BukkitRunnable() {

			@Override
			public void run() {
				if (cfg.isProtectEnabled()) {
					for (String s : enabled_worlds) {
						Long wtime = Bukkit.getWorld(s).getTime();
						if (wtime >= 12500 && wtime <= 23500) {
							is_allow_pvp.put(s, true);
							if (cfg.isBroadcastEnabled())
								if (!is_send_in_enable) {
									for (Entity e : Bukkit.getWorld(s).getEntitiesByClass(Player.class))
										e.sendMessage(cfg.getMsg("pvpEnabled"));
									is_send_in_enable = true;
								}
						} else {
							is_allow_pvp.put(s, false);
							if (cfg.isBroadcastEnabled())
								if (!is_send_in_disable) {
									for (Entity e : Bukkit.getWorld(s).getEntitiesByClass(Player.class))
										e.sendMessage(cfg.getMsg("pvpDisabled"));
									is_send_in_disable = true;
								}
						}
					}
				}
			}
		}.runTaskTimer(this, 20, 500);
	}

	@EventHandler
	public void onWOrldChange(PlayerChangedWorldEvent e) {
		String worldname = e.getPlayer().getLocation().getWorld().getName();
		if (enabled_worlds.contains(worldname) && is_allow_pvp.get(worldname))
			e.getPlayer().sendMessage(cfg.getMsg("pvpEnabled"));
	}

	@EventHandler
	public void onDamage(EntityDamageByEntityEvent e) {
		if (cfg.isProtectEnabled()) {
			if (e.getDamager() instanceof Player && e.getEntity() instanceof Player) {
				Player damager = (Player) e.getDamager(), player = (Player) e.getEntity();
				String dworldname = damager.getWorld().getName(), eworldname = player.getWorld().getName();
				if (dworldname.equals(eworldname)) {
					if (enabled_worlds.contains(dworldname) && enabled_worlds.contains(eworldname)) {
						if (!is_allow_pvp.get(dworldname)) {
							e.setCancelled(true);
							damager.sendMessage(cfg.getMsg("pvpDisabled"));
						}
					}
				}
			}
		}
	}
}
