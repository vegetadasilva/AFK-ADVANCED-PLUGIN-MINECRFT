package com.idleguard.listeners;

import com.idleguard.managers.ConfigManager;
import com.idleguard.managers.ZoneManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class PlayerInteractListener implements Listener {

    private final ZoneManager zoneManager;
    private final ConfigManager configManager;

    public PlayerInteractListener(ZoneManager zoneManager, ConfigManager configManager) {
        this.zoneManager = zoneManager;
        this.configManager = configManager;
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item == null || item.getType() != Material.BLAZE_ROD) return;

        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) return;

        String displayName = meta.getDisplayName();
        if (!displayName.contains("Varinha AFK")) return;

        if (!player.hasPermission("idleguard.admin")) {
            Component msg = LegacyComponentSerializer.legacyAmpersand().deserialize(
                    configManager.getMessage("no-wand-permission"));
            player.sendMessage(msg);
            event.setCancelled(true);
            return;
        }

        event.setCancelled(true);

        if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            Location loc = event.getClickedBlock().getLocation();
            zoneManager.setSelection(player, 0, loc);
            Component msg = LegacyComponentSerializer.legacyAmpersand().deserialize(
                    configManager.getMessage("pos1-set",
                            "x", String.valueOf(loc.getBlockX()),
                            "y", String.valueOf(loc.getBlockY()),
                            "z", String.valueOf(loc.getBlockZ())));
            player.sendMessage(msg);
        } else if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Location loc = event.getClickedBlock().getLocation();
            zoneManager.setSelection(player, 1, loc);
            Component msg = LegacyComponentSerializer.legacyAmpersand().deserialize(
                    configManager.getMessage("pos2-set",
                            "x", String.valueOf(loc.getBlockX()),
                            "y", String.valueOf(loc.getBlockY()),
                            "z", String.valueOf(loc.getBlockZ())));
            player.sendMessage(msg);
        }
    }
}
