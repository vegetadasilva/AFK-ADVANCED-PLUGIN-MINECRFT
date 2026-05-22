package com.idleguard.commands;

import com.idleguard.managers.ConfigManager;
import com.idleguard.managers.ZoneManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class AFKZoneCommand implements CommandExecutor {

    private final ZoneManager zoneManager;
    private final ConfigManager configManager;

    public AFKZoneCommand(ZoneManager zoneManager, ConfigManager configManager) {
        this.zoneManager = zoneManager;
        this.configManager = configManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando so pode ser usado por jogadores.");
            return true;
        }

        if (!player.hasPermission("idleguard.admin")) {
            sendMessage(player, configManager.getMessage("no-permission"));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage("Uso: /afkzone <set|info|reload>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "set" -> {
                if (!zoneManager.hasBothSelections(player)) {
                    sendMessage(player, "&cDefina as duas posicoes com a varinha primeiro!");
                    return true;
                }

                Location pos1 = zoneManager.getSelection(player, 0);
                Location pos2 = zoneManager.getSelection(player, 1);

                if (!pos1.getWorld().equals(pos2.getWorld())) {
                    sendMessage(player, "&cAs posicoes devem estar no mesmo mundo!");
                    return true;
                }

                zoneManager.saveToConfig(pos1, pos2);
                sendMessage(player, configManager.getMessage("zone-set"));
            }
            case "info" -> {
                if (!zoneManager.hasZone()) {
                    sendMessage(player, configManager.getMessage("no-zone"));
                    return true;
                }

                Location p1 = zoneManager.getPos1();
                Location p2 = zoneManager.getPos2();
                String name = p1.getWorld().getName();
                String pos1Str = String.format("%.0f, %.0f, %.0f", p1.getX(), p1.getY(), p1.getZ());
                String pos2Str = String.format("%.0f, %.0f, %.0f", p2.getX(), p2.getY(), p2.getZ());

                sendMessage(player, configManager.getMessage("zone-info",
                        "name", name,
                        "pos1", pos1Str,
                        "pos2", pos2Str));
            }
            case "reload" -> {
                zoneManager.loadFromConfig();
                configManager.load();
                sendMessage(player, "&aZona e configuracao recarregadas com sucesso!");
            }
            default -> player.sendMessage("Uso: /afkzone <set|info|reload>");
        }

        return true;
    }

    private void sendMessage(CommandSender sender, String message) {
        Component component = LegacyComponentSerializer.legacyAmpersand().deserialize(message);
        sender.sendMessage(component);
    }
}
