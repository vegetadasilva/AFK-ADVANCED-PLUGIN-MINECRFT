package com.idleguard.model;

import org.bukkit.Location;

import java.util.UUID;

public class AFKPlayer {

    private final UUID playerId;
    private String playerName;
    private boolean afk;
    private boolean manualAfk;
    private Location originalLocation;
    private Location lastLocation;
    private float lastYaw;
    private float lastPitch;
    private long lastActivityTime;
    private long afkStartTime;
    private long lastAfkCommandTime;
    private long lastRewardTime;
    private boolean firstAfkCheck;

    public AFKPlayer(UUID playerId, String playerName) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.afk = false;
        this.manualAfk = false;
        this.lastActivityTime = System.currentTimeMillis();
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public boolean isAfk() {
        return afk;
    }

    public void setAfk(boolean afk) {
        this.afk = afk;
    }

    public boolean isManualAfk() {
        return manualAfk;
    }

    public void setManualAfk(boolean manualAfk) {
        this.manualAfk = manualAfk;
    }

    public Location getOriginalLocation() {
        return originalLocation;
    }

    public void setOriginalLocation(Location originalLocation) {
        this.originalLocation = originalLocation;
    }

    public Location getLastLocation() {
        return lastLocation;
    }

    public void setLastLocation(Location lastLocation) {
        this.lastLocation = lastLocation;
    }

    public float getLastYaw() {
        return lastYaw;
    }

    public void setLastYaw(float lastYaw) {
        this.lastYaw = lastYaw;
    }

    public float getLastPitch() {
        return lastPitch;
    }

    public void setLastPitch(float lastPitch) {
        this.lastPitch = lastPitch;
    }

    public long getLastActivityTime() {
        return lastActivityTime;
    }

    public void setLastActivityTime(long lastActivityTime) {
        this.lastActivityTime = lastActivityTime;
    }

    public long getAfkStartTime() {
        return afkStartTime;
    }

    public void setAfkStartTime(long afkStartTime) {
        this.afkStartTime = afkStartTime;
    }

    public long getLastAfkCommandTime() {
        return lastAfkCommandTime;
    }

    public void setLastAfkCommandTime(long lastAfkCommandTime) {
        this.lastAfkCommandTime = lastAfkCommandTime;
    }

    public long getLastRewardTime() {
        return lastRewardTime;
    }

    public void setLastRewardTime(long lastRewardTime) {
        this.lastRewardTime = lastRewardTime;
    }

    public boolean isFirstAfkCheck() {
        return firstAfkCheck;
    }

    public void setFirstAfkCheck(boolean firstAfkCheck) {
        this.firstAfkCheck = firstAfkCheck;
    }
}
