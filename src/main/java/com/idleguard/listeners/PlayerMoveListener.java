package com.idleguard.listeners;

import com.idleguard.managers.AFKManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class PlayerMoveListener implements Listener {

    private final AFKManager afkManager;

    public PlayerMoveListener(AFKManager afkManager) {
        this.afkManager = afkManager;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.isCancelled()) return;
        if (afkManager.isAFK(event.getPlayer())) return;
        afkManager.updateActivity(event.getPlayer());
    }
}
