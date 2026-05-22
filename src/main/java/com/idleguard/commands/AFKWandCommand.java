package com.idleguard.commands;

import com.idleguard.managers.ConfigManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AFKWandCommand implements CommandExecutor {

    private final ConfigManager configManager;

    public AFKWandCommand(ConfigManager configManager) {
        this.configManager = configManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando so pode ser usado por jogadores.");
            return true;
        }

        if (!player.hasPermission("idleguard.admin")) {
            Component msg = LegacyComponentSerializer.legacyAmpersand().deserialize(
                    configManager.getMessage("no-permission"));
            player.sendMessage(msg);
            return true;
        }

        ItemStack wand = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = wand.getItemMeta();
        meta.displayName(LegacyComponentSerializer.legacySection().deserialize("§6Varinha AFK"));
        meta.lore(List.of(
                LegacyComponentSerializer.legacySection().deserialize("§7Clique esquerdo = §ePosicao 1"),
                LegacyComponentSerializer.legacySection().deserialize("§7Clique direito = §ePosicao 2")
        ));
        wand.setItemMeta(meta);

        player.getInventory().addItem(wand);

        Component msg = LegacyComponentSerializer.legacyAmpersand().deserialize(
                configManager.getMessage("wand-given"));
        player.sendMessage(msg);

        return true;
    }
}
