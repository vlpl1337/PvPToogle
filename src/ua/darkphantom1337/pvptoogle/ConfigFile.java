/*
 * @Author DarkPhantom1337
 * @Version 1.0.0
 */
package ua.darkphantom1337.pvptoogle;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class ConfigFile {

	private FileConfiguration filecfg;
	private Main plugin;
	private File file;
	private String filename;
	private String pluginname;

	public ConfigFile(Main plugin, String filename) {
		this.plugin = plugin;
		this.filename = filename;
		this.pluginname = plugin.getName();
		setupCfgFile();
		if (getCfgFile().isSet(pluginname))
			saveCfgFile();
		else
			firstFill();
	}

	private void setupCfgFile() {
		if (!plugin.getDataFolder().exists()) {
			plugin.getDataFolder().mkdir();
		}
		file = new File(plugin.getDataFolder(), filename);
		if (!file.exists()) {
			try {
				file.createNewFile();
			} catch (IOException localIOException) {
			}
		}
		new YamlConfiguration();
		filecfg = YamlConfiguration.loadConfiguration(file);
	}

	private FileConfiguration getCfgFile() {
		return filecfg;
	}

	public void saveCfgFile() {
		try {
			filecfg.save(file);
		} catch (IOException localIOException) {
		}
	}

	public void reloadCfgFile() {
		new YamlConfiguration();
		filecfg = YamlConfiguration.loadConfiguration(file);
	}

	private void firstFill() {
		getCfgFile().set(pluginname, " File: " + filename + " || Author: DarkPhantom1337");
		getCfgFile().set("enabled", true);
		getCfgFile().set("worlds", Arrays.asList("TestWorld"));
		getCfgFile().set("broadcast", true);
		getCfgFile().set("messages.pvpStatus.on", "PvP-режим в мирах включен");
		getCfgFile().set("messages.pvpStatus.off", "PvP-режим в мирах отключен");
		getCfgFile().set("messages.pvpEnabled", "PvP-режим включен в мире. Будьте осторожны.");
		getCfgFile().set("messages.pvpDisabled", "PvP-режим отключен в мирах до ночи.");
		getCfgFile().set("messages.configReloaded", "Конфиг перезагружен");
		getCfgFile().set("messages.worldEdited", "Настройки для миров сохранены.");
		getCfgFile().set("messages.NoPerm", "Нет прав!");
		getCfgFile().set("messages.NoWorld", "На этот мир не действуют ограничения!");
		saveCfgFile();
	}

	public Boolean isProtectEnabled() {
		return getCfgFile().getBoolean("enabled");
	}

	public void setEnable(Boolean value) {
		getCfgFile().set("enabled", value);
		saveCfgFile();
	}

	public Boolean isBroadcastEnabled() {
		return getCfgFile().getBoolean("broadcast");
	}

	public List<String> getEnabledWorlds() {
		return getCfgFile().getStringList("worlds");
	}

	public String getMsg(String path) {
		return getCfgFile().getString("messages." + path).replaceAll("&", "§");
	}
}
