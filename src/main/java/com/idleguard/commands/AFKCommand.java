package com.idleguard.commands;

import com.idleguard.managers.AFKManager;
import com.idleguard.managers.ConfigManager;
import com.idleguard.model.AFKPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AFKCommand implements CommandExecutor {

    private final AFKManager afkManager;
    private final ConfigManager configManager;

    public AFKCommand(AFKManager afkManager, ConfigManager configManager) {
        this.afkManager = afkManager;
        this.configManager = configManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Este comando so pode ser usado por jogadores.");
                return true;
            }

            if (!player.hasPermission("idleguard.afk")) {
                sendMessage(player, configManager.getMessage("no-permission"));
                return true;
            }

            AFKPlayer afkPlayer = afkManager.getOrCreate(player);

            if (afkPlayer.isAfk()) {
                afkManager.removeAFK(player);
                return true;
            }

            if (afkPlayer.isManualAfk()) {
                sendMessage(player, configManager.getMessage("already-afk"));
                return true;
            }

            long now = System.currentTimeMillis();
            long lastCmd = afkPlayer.getLastAfkCommandTime();
            int cmdCooldown = configManager.getCommandCooldown();

            if (lastCmd > 0 && now - lastCmd < cmdCooldown * 1000L) {
                int remaining = (int) ((cmdCooldown * 1000L - (now - lastCmd)) / 1000);
                sendMessage(player, configManager.getMessage("cooldown", "seconds", String.valueOf(remaining)));
                return true;
            }

            afkPlayer.setLastAfkCommandTime(now);
            afkManager.setAFK(player, true);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "toggle" -> {
                if (!sender.hasPermission("idleguard.admin")) {
                    sendMessage(sender, configManager.getMessage("no-permission"));
                    return true;
                }

                if (args.length < 2) {
                    sender.sendMessage("Uso: /afk toggle <player>");
                    return true;
                }

                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sendMessage(sender, configManager.getMessage("player-not-found"));
                    return true;
                }

                if (target.hasPermission("idleguard.bypass")) {
                    sendMessage(sender, configManager.getMessage("immune"));
                    return true;
                }

                AFKPlayer targetAfk = afkManager.getOrCreate(target);
                if (targetAfk.isAfk()) {
                    afkManager.removeAFK(target);
                    if (target != sender) {
                        sendMessage(target, configManager.getMessage("forced-unafk"));
                    }
                } else {
                    afkManager.setAFK(target, true);
                    if (target != sender) {
                        sendMessage(target, configManager.getMessage("forced-afk"));
                    }
                }

                sendMessage(sender, targetAfk.isAfk()
                        ? configManager.getMessage("forced-afk")
                        : configManager.getMessage("forced-unafk"));
            }
            case "list" -> {
                if (!sender.hasPermission("idleguard.admin")) {
                    sendMessage(sender, configManager.getMessage("no-permission"));
                    return true;
                }

                List<AFKPlayer> afkList = afkManager.getAFKPlayers();
                if (afkList.isEmpty()) {
                    sendMessage(sender, configManager.getMessage("afk-list-empty"));
                    return true;
                }

                sendMessage(sender, configManager.getMessage("afk-list-header", "count", String.valueOf(afkList.size())));
                for (AFKPlayer ap : afkList) {
                    sendMessage(sender, configManager.getMessage("afk-list-entry", "player", ap.getPlayerName()));
                }
            }
            case "reload" -> {
                if (!sender.hasPermission("idleguard.admin")) {
                    sendMessage(sender, configManager.getMessage("no-permission"));
                    return true;
                }
                configManager.load();
                sendMessage(sender, "&aConfiguracao recarregada com sucesso!");
            }
            default -> sender.sendMessage("Uso: /afk [toggle|list|reload]");
        }

        return true;
    }

    private void sendMessage(CommandSender sender, String message) {
        Component component = LegacyComponentSerializer.legacyAmpersand().deserialize(message);
        sender.sendMessage(component);
    }
}
