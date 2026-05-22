package com.idleguard.managers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class ConfigManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;

    private int afkTimeout;
    private int afkCooldown;
    private int commandCooldown;
    private String detectionMode;
    private boolean teleportBack;
    private int checkIntervalTicks;
    private boolean rewardEnabled;
    private int rewardInterval;
    private String rewardCommand;
    private boolean autoCaptureSpawn;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        plugin.reloadConfig();
        config = plugin.getConfig();

        afkTimeout = config.getInt("afk-timeout", 300);
        afkCooldown = config.getInt("afk-cooldown", 10);
        commandCooldown = config.getInt("command-cooldown", 30);
        detectionMode = config.getString("detection-mode", "BOTH");
        teleportBack = config.getBoolean("teleport-back", true);
        checkIntervalTicks = config.getInt("check-interval-ticks", 10);
        rewardEnabled = config.getBoolean("reward-enabled", true);
        rewardInterval = config.getInt("reward-interval", 60);
        rewardCommand = config.getString("reward-command", "ecoAdmin dar {player} 10");
        autoCaptureSpawn = config.getBoolean("auto-capture-spawn", true);
    }

    public int getAfkTimeout() {
        return afkTimeout;
    }

    public int getAfkCooldown() {
        return afkCooldown;
    }

    public int getCommandCooldown() {
        return commandCooldown;
    }

    public String getDetectionMode() {
        return detectionMode;
    }

    public boolean isTeleportBack() {
        return teleportBack;
    }

    public int getCheckIntervalTicks() {
        return checkIntervalTicks;
    }

    public boolean isRewardEnabled() {
        return rewardEnabled;
    }

    public int getRewardInterval() {
        return rewardInterval;
    }

    public String getRewardCommand() {
        return rewardCommand;
    }

    public boolean isAutoCaptureSpawn() {
        return autoCaptureSpawn;
    }

    public String getMessage(String key) {
        return config.getString("messages." + key, "&cMensagem nao encontrada: " + key);
    }

    public String getMessage(String key, String... placeholders) {
        String msg = getMessage(key);
        for (int i = 0; i < placeholders.length; i += 2) {
            if (i + 1 < placeholders.length) {
                msg = msg.replace("{" + placeholders[i] + "}", placeholders[i + 1]);
            }
        }
        return msg;
    }

    public Component getComponentMessage(String key, String... placeholders) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(getMessage(key, placeholders));
    }

    public FileConfiguration getConfig() {
        return config;
    }
}
