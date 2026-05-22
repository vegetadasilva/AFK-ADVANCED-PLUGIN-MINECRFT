package com.idleguard;

import com.idleguard.commands.AFKCommand;
import com.idleguard.commands.AFKWandCommand;
import com.idleguard.commands.AFKZoneCommand;
import com.idleguard.listeners.AFKListener;
import com.idleguard.listeners.AFKProtectionListener;
import com.idleguard.listeners.ActivityListener;
import com.idleguard.listeners.PlayerInteractListener;
import com.idleguard.listeners.PlayerMoveListener;
import com.idleguard.managers.AFKManager;
import com.idleguard.managers.ConfigManager;
import com.idleguard.managers.ZoneManager;
import org.bukkit.plugin.java.JavaPlugin;

public class IdleGuard extends JavaPlugin {

    private ConfigManager configManager;
    private ZoneManager zoneManager;
    private AFKManager afkManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        configManager = new ConfigManager(this);
        zoneManager = new ZoneManager(this, configManager);
        afkManager = new AFKManager(this, configManager, zoneManager);

        ActivityListener activityListener = new ActivityListener(afkManager);
        AFKListener afkListener = new AFKListener(afkManager);
        AFKProtectionListener afkProtectionListener = new AFKProtectionListener(afkManager);
        PlayerInteractListener playerInteractListener = new PlayerInteractListener(zoneManager, configManager);
        PlayerMoveListener playerMoveListener = new PlayerMoveListener(afkManager);

        getServer().getPluginManager().registerEvents(activityListener, this);
        getServer().getPluginManager().registerEvents(afkListener, this);
        getServer().getPluginManager().registerEvents(afkProtectionListener, this);
        getServer().getPluginManager().registerEvents(playerInteractListener, this);
        getServer().getPluginManager().registerEvents(playerMoveListener, this);

        getCommand("afk").setExecutor(new AFKCommand(afkManager, configManager));
        getCommand("afkwand").setExecutor(new AFKWandCommand(configManager));
        getCommand("afkzone").setExecutor(new AFKZoneCommand(zoneManager, configManager));

        zoneManager.loadFromConfig();
        afkManager.startTask();
    }

    @Override
    public void onDisable() {
        if (afkManager != null) {
            afkManager.stopTask();
        }
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public ZoneManager getZoneManager() {
        return zoneManager;
    }

    public AFKManager getAfkManager() {
        return afkManager;
    }
}
