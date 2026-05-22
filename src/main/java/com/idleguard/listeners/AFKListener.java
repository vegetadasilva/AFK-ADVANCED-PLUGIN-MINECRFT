package com.idleguard.listeners;

import com.idleguard.managers.AFKManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class AFKListener implements Listener {

    private final AFKManager afkManager;

    public AFKListener(AFKManager afkManager) {
        this.afkManager = afkManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        afkManager.getOrCreate(player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        afkManager.removePlayer(event.getPlayer().getUniqueId());
    }
}
