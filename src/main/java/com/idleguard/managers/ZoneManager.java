package com.idleguard.managers;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ZoneManager {

    private final JavaPlugin plugin;
    private final ConfigManager configManager;

    private Location pos1;
    private Location pos2;
    private final Map<UUID, Location[]> selections;

    public ZoneManager(JavaPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.selections = new HashMap<>();
    }

    public void loadFromConfig() {
        FileConfiguration config = configManager.getConfig();
        if (!config.contains("zone.world")) {
            if (configManager.isAutoCaptureSpawn()) {
                captureSpawn();
            } else {
                pos1 = null;
                pos2 = null;
            }
            return;
        }

        String worldName = config.getString("zone.world");
        if (worldName == null) {
            if (configManager.isAutoCaptureSpawn()) {
                captureSpawn();
            }
            return;
        }

        World world = Bukkit.getWorld(worldName);
        if (world == null) return;

        double x1 = config.getDouble("zone.pos1.x");
        double y1 = config.getDouble("zone.pos1.y");
        double z1 = config.getDouble("zone.pos1.z");
        double x2 = config.getDouble("zone.pos2.x");
        double y2 = config.getDouble("zone.pos2.y");
        double z2 = config.getDouble("zone.pos2.z");

        pos1 = new Location(world, x1, y1, z1);
        pos2 = new Location(world, x2, y2, z2);
    }

    public void captureSpawn() {
        World world = Bukkit.getWorlds().getFirst();
        Location spawn = world.getSpawnLocation();
        Location p1 = spawn.clone().add(-3, -2, -3);
        Location p2 = spawn.clone().add(3, 2, 3);
        saveToConfig(p1, p2);
    }

    public void saveToConfig(Location pos1, Location pos2) {
        this.pos1 = pos1;
        this.pos2 = pos2;

        FileConfiguration config = configManager.getConfig();
        config.set("zone.world", pos1.getWorld().getName());
        config.set("zone.pos1.x", pos1.getX());
        config.set("zone.pos1.y", pos1.getY());
        config.set("zone.pos1.z", pos1.getZ());
        config.set("zone.pos2.x", pos2.getX());
        config.set("zone.pos2.y", pos2.getY());
        config.set("zone.pos2.z", pos2.getZ());
        plugin.saveConfig();
    }

    public boolean hasZone() {
        return pos1 != null && pos2 != null && pos1.getWorld() != null;
    }

    public Location getPos1() {
        return pos1;
    }

    public Location getPos2() {
        return pos2;
    }

    public Location getCenter() {
        if (!hasZone()) return null;
        double x = (pos1.getX() + pos2.getX()) / 2.0;
        double y = (pos1.getY() + pos2.getY()) / 2.0;
        double z = (pos1.getZ() + pos2.getZ()) / 2.0;
        return new Location(pos1.getWorld(), x, y, z);
    }

    public boolean isInZone(Location location) {
        if (!hasZone()) return false;
        if (!location.getWorld().equals(pos1.getWorld())) return false;

        double minX = Math.min(pos1.getX(), pos2.getX());
        double minY = Math.min(pos1.getY(), pos2.getY());
        double minZ = Math.min(pos1.getZ(), pos2.getZ());
        double maxX = Math.max(pos1.getX(), pos2.getX());
        double maxY = Math.max(pos1.getY(), pos2.getY());
        double maxZ = Math.max(pos1.getZ(), pos2.getZ());

        return location.getX() >= minX && location.getX() <= maxX
                && location.getY() >= minY && location.getY() <= maxY
                && location.getZ() >= minZ && location.getZ() <= maxZ;
    }

    public void setSelection(Player player, int index, Location location) {
        selections.computeIfAbsent(player.getUniqueId(), k -> new Location[2]);
        selections.get(player.getUniqueId())[index] = location;
    }

    public Location getSelection(Player player, int index) {
        Location[] locs = selections.get(player.getUniqueId());
        if (locs == null) return null;
        return locs[index];
    }

    public boolean hasBothSelections(Player player) {
        Location[] locs = selections.get(player.getUniqueId());
        return locs != null && locs[0] != null && locs[1] != null;
    }
}
