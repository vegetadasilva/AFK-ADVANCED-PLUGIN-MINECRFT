package com.idleguard.managers;

import com.idleguard.model.AFKPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AFKManager {

    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final ZoneManager zoneManager;
    private final Map<UUID, AFKPlayer> players;
    private BukkitTask task;
    private Location lastSpawnLocation;
    private int spawnCheckCounter;
    private int titleRefreshCounter;

    public AFKManager(JavaPlugin plugin, ConfigManager configManager, ZoneManager zoneManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.zoneManager = zoneManager;
        this.players = new ConcurrentHashMap<>();
    }

    public void startTask() {
        int interval = configManager.getCheckIntervalTicks();
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::checkAllPlayers, 20L, interval);
    }

    public void stopTask() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    private void checkAllPlayers() {
        int timeout = configManager.getAfkTimeout();
        int cooldown = configManager.getAfkCooldown();
        String mode = configManager.getDetectionMode();
        boolean checkMotion = mode.equalsIgnoreCase("MOTION") || mode.equalsIgnoreCase("BOTH");
        boolean checkRotation = mode.equalsIgnoreCase("ROTATION") || mode.equalsIgnoreCase("BOTH");
        long now = System.currentTimeMillis();

        spawnCheckCounter++;
        if (spawnCheckCounter >= 20 && configManager.isAutoCaptureSpawn()) {
            spawnCheckCounter = 0;
            World defaultWorld = Bukkit.getWorlds().getFirst();
            Location currentSpawn = defaultWorld.getSpawnLocation();
            if (lastSpawnLocation == null) {
                lastSpawnLocation = currentSpawn.clone();
            } else if (!currentSpawn.equals(lastSpawnLocation)) {
                lastSpawnLocation = currentSpawn.clone();
                zoneManager.captureSpawn();
            }
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID uuid = player.getUniqueId();
            AFKPlayer afkPlayer = getOrCreate(player);

            if (player.hasPermission("idleguard.bypass")) {
                if (afkPlayer.isAfk()) {
                    removeAFK(player);
                }
                continue;
            }

            Location current = player.getLocation();
            boolean moved = false;

            if (afkPlayer.isAfk()) {
                long afkElapsed = now - afkPlayer.getAfkStartTime();
                boolean graceActive = afkElapsed < 1000;

                if (graceActive) {
                    if (afkPlayer.isFirstAfkCheck()) {
                        afkPlayer.setFirstAfkCheck(false);
                        afkPlayer.setLastLocation(current.clone());
                        afkPlayer.setLastYaw(current.getYaw());
                        afkPlayer.setLastPitch(current.getPitch());
                    }
                    processReward(player, afkPlayer, now);
                    continue;
                }

                if (!player.isOnGround()) {
                    if (checkRotation) {
                        float dyaw = Math.abs(current.getYaw() - afkPlayer.getLastYaw());
                        float dpitch = Math.abs(current.getPitch() - afkPlayer.getLastPitch());
                        if (dyaw > 5.0f || dpitch > 5.0f) {
                            removeAFK(player);
                            continue;
                        }
                    }
                    afkPlayer.setLastLocation(current.clone());
                    afkPlayer.setLastYaw(current.getYaw());
                    afkPlayer.setLastPitch(current.getPitch());
                    processReward(player, afkPlayer, now);
                    continue;
                }

                Location last = afkPlayer.getLastLocation();
                if (last != null && last.getWorld() != null) {
                    if (checkMotion) {
                        double dx = Math.abs(current.getX() - last.getX());
                        double dy = Math.abs(current.getY() - last.getY());
                        double dz = Math.abs(current.getZ() - last.getZ());
                        if (dx > 0.05 || dy > 0.05 || dz > 0.05) {
                            moved = true;
                        }
                    }
                    if (checkRotation && !moved) {
                        float dyaw = Math.abs(current.getYaw() - afkPlayer.getLastYaw());
                        float dpitch = Math.abs(current.getPitch() - afkPlayer.getLastPitch());
                        if (dyaw > 5.0f || dpitch > 5.0f) {
                            moved = true;
                        }
                    }
                }

                if (moved || afkPlayer.getLastActivityTime() > afkPlayer.getAfkStartTime()) {
                    removeAFK(player);
                } else {
                    processReward(player, afkPlayer, now);
                }
            } else {
                if (checkMotion) {
                    Location last = afkPlayer.getLastLocation();
                    if (last != null && last.getWorld() != null
                            && last.getWorld().equals(current.getWorld())) {
                        double dx = Math.abs(current.getX() - last.getX());
                        double dy = Math.abs(current.getY() - last.getY());
                        double dz = Math.abs(current.getZ() - last.getZ());
                        if (dx > 0.05 || dy > 0.05 || dz > 0.05) {
                            moved = true;
                        }
                    } else {
                        moved = true;
                    }
                }

                if (checkRotation) {
                    float dyaw = Math.abs(current.getYaw() - afkPlayer.getLastYaw());
                    float dpitch = Math.abs(current.getPitch() - afkPlayer.getLastPitch());
                    if (dyaw > 5.0f || dpitch > 5.0f) {
                        moved = true;
                    }
                }

                if (moved) {
                    afkPlayer.setLastActivityTime(now);
                }

                afkPlayer.setLastLocation(current);
                afkPlayer.setLastYaw(current.getYaw());
                afkPlayer.setLastPitch(current.getPitch());

                if (afkPlayer.isManualAfk()) {
                    continue;
                }

                if (now - afkPlayer.getLastActivityTime() > timeout * 1000L) {
                    setAFK(player, false);
                }
            }
        }

        titleRefreshCounter++;
        if (titleRefreshCounter >= 100) {
            titleRefreshCounter = 0;
            for (Player player : Bukkit.getOnlinePlayers()) {
                AFKPlayer afkPlayer = players.get(player.getUniqueId());
                if (afkPlayer != null && afkPlayer.isAfk()) {
                    sendAfkTitle(player);
                }
            }
        }
    }

    public AFKPlayer getOrCreate(Player player) {
        return players.computeIfAbsent(player.getUniqueId(), uuid -> {
            AFKPlayer afkPlayer = new AFKPlayer(uuid, player.getName());
            afkPlayer.setLastLocation(player.getLocation());
            afkPlayer.setLastYaw(player.getLocation().getYaw());
            afkPlayer.setLastPitch(player.getLocation().getPitch());
            afkPlayer.setLastActivityTime(System.currentTimeMillis());
            return afkPlayer;
        });
    }

    public AFKPlayer getAFKPlayer(UUID uuid) {
        return players.get(uuid);
    }

    public void setAFK(Player player) {
        setAFK(player, false);
    }

    public void setAFK(Player player, boolean manual) {
        AFKPlayer afkPlayer = getOrCreate(player);
        if (afkPlayer.isAfk()) return;

        if (!manual && afkPlayer.isManualAfk()) return;

        int cooldown = configManager.getAfkCooldown();
        if (!manual && !afkPlayer.isManualAfk() && !afkPlayer.isAfk()) {
            long lastExit = 0;
            if (afkPlayer.getAfkStartTime() > 0 && afkPlayer.getAfkStartTime() < afkPlayer.getLastActivityTime()) {
                lastExit = afkPlayer.getLastActivityTime();
            }
            if (lastExit > 0 && System.currentTimeMillis() - lastExit < cooldown * 1000L) {
                return;
            }
        }

        Location current = player.getLocation();
        afkPlayer.setOriginalLocation(current.clone());

        Location destination;
        if (zoneManager.hasZone()) {
            destination = zoneManager.getCenter();
            if (destination == null) {
                destination = player.getWorld().getSpawnLocation();
            } else {
                destination = destination.clone();
                int cx = destination.getBlockX();
                int cz = destination.getBlockZ();
                World world = destination.getWorld();

                int groundY = world.getHighestBlockYAt(cx, cz);
                while (groundY > world.getMinHeight() && !world.getBlockAt(cx, groundY, cz).getType().isSolid()) {
                    groundY--;
                }

                destination.setX(cx + 0.5);
                destination.setZ(cz + 0.5);
                destination.setY(groundY + 1.0);
            }
        } else {
            destination = player.getWorld().getSpawnLocation();
        }
        destination.setYaw(current.getYaw());
        destination.setPitch(current.getPitch());

        player.teleport(destination);

        Location afterTeleport = player.getLocation();
        afterTeleport.getWorld().spawnParticle(Particle.ASH, afterTeleport, 40, 1.0, 1.0, 1.0, 0.5);
        afterTeleport.getWorld().spawnParticle(Particle.CAMPFIRE_SIGNAL_SMOKE, afterTeleport, 20, 0.8, 1.5, 0.8, 0.02);
        afterTeleport.getWorld().playSound(afterTeleport, Sound.ENTITY_ENDERMAN_TELEPORT, 0.5f, 1.0f);

        afkPlayer.setLastLocation(afterTeleport);
        afkPlayer.setLastYaw(player.getLocation().getYaw());
        afkPlayer.setLastPitch(player.getLocation().getPitch());
        afkPlayer.setLastRewardTime(System.currentTimeMillis());
        afkPlayer.setFirstAfkCheck(true);
        afkPlayer.setAfk(true);
        afkPlayer.setManualAfk(manual);
        afkPlayer.setAfkStartTime(System.currentTimeMillis());

        sendAfkTitle(player);

        Component msg = LegacyComponentSerializer.legacyAmpersand().deserialize(
                configManager.getMessage("afk-enabled"));
        player.sendMessage(msg);
    }

    public void removeAFK(Player player) {
        AFKPlayer afkPlayer = getOrCreate(player);
        if (!afkPlayer.isAfk()) return;

        afkPlayer.setAfk(false);
        afkPlayer.setManualAfk(false);
        afkPlayer.setLastActivityTime(System.currentTimeMillis());

        if (configManager.isTeleportBack()) {
            Location original = afkPlayer.getOriginalLocation();
            if (original != null && original.getWorld() != null) {
                player.teleportAsync(original);
                Location returnLoc = player.getLocation();
                returnLoc.getWorld().playSound(returnLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 0.5f, 1.0f);
            }
        }

        player.clearTitle();

        Component msg = LegacyComponentSerializer.legacyAmpersand().deserialize(
                configManager.getMessage("afk-disabled"));
        player.sendMessage(msg);
    }

    private void sendAfkTitle(Player player) {
        player.showTitle(net.kyori.adventure.title.Title.title(
                LegacyComponentSerializer.legacyAmpersand().deserialize("&c&lAFK"),
                LegacyComponentSerializer.legacyAmpersand().deserialize("&7Movase para sair do modo AFK"),
                net.kyori.adventure.title.Title.Times.times(
                        java.time.Duration.ofMillis(500),
                        java.time.Duration.ofSeconds(100),
                        java.time.Duration.ofMillis(500)
                )
        ));
    }

    private void processReward(Player player, AFKPlayer afkPlayer, long now) {
        if (!configManager.isRewardEnabled()) return;

        int interval = configManager.getRewardInterval();
        long lastReward = afkPlayer.getLastRewardTime();
        long elapsed = now - lastReward;

        if (elapsed >= interval * 1000L) {
            String command = configManager.getRewardCommand().replace("{player}", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);

            Component msg = LegacyComponentSerializer.legacyAmpersand().deserialize(
                    configManager.getMessage("reward-received"));
            player.sendMessage(msg);

            afkPlayer.setLastRewardTime(now);
        }

        long remaining = interval * 1000L - (now - afkPlayer.getLastRewardTime());
        int secondsRemaining = (int) Math.ceil(remaining / 1000.0);
        if (secondsRemaining < 0) secondsRemaining = 0;
        String countdownMsg = configManager.getMessage("reward-countdown", "seconds", String.valueOf(secondsRemaining));
        Component actionBar = LegacyComponentSerializer.legacyAmpersand().deserialize(countdownMsg);
        player.sendActionBar(actionBar);
    }

    public void updateActivity(Player player) {
        AFKPlayer afkPlayer = getOrCreate(player);
        afkPlayer.setLastActivityTime(System.currentTimeMillis());
        if (afkPlayer.isAfk()) {
            if (System.currentTimeMillis() - afkPlayer.getAfkStartTime() > 1000) {
                removeAFK(player);
            }
        }
    }

    public boolean isAFK(UUID uuid) {
        AFKPlayer afkPlayer = players.get(uuid);
        return afkPlayer != null && afkPlayer.isAfk();
    }

    public boolean isAFK(Player player) {
        return isAFK(player.getUniqueId());
    }

    public List<AFKPlayer> getAFKPlayers() {
        List<AFKPlayer> afkList = new ArrayList<>();
        for (AFKPlayer afkPlayer : players.values()) {
            if (afkPlayer.isAfk()) {
                afkList.add(afkPlayer);
            }
        }
        return afkList;
    }

    public void removePlayer(UUID uuid) {
        players.remove(uuid);
    }
}
