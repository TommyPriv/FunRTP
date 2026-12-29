package de.funsmp.funrtp;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class MessageManager {
    private static final String PREFIX = "<white>Fun</white><aqua>SMP</aqua> <dark_gray>»</dark_gray> ";
    private final JavaPlugin plugin;
    private final MiniMessage mini = MiniMessage.miniMessage();

    public MessageManager(JavaPlugin plugin) { this.plugin = plugin; }

    public Component component(String message) {
        return mini.deserialize(PREFIX + message);
    }

    public void send(CommandSender sender, String key) {
        send(sender, key, "");
    }

    public void send(CommandSender sender, String key, String replacement) {
        String message = plugin.getConfig().getString("messages." + key, "<red>Unbekannte Nachricht.</red>");
        if (replacement != null && !replacement.isEmpty()) {
            message = message.replace("<seconds>", replacement);
        }
        sender.sendMessage(mini.deserialize(PREFIX + message));
    }

    public void sound(Player player, String key) {
        String name = plugin.getConfig().getString("sounds." + key, "");
        if (name == null || name.isBlank()) return;
        try {
            player.playSound(player.getLocation(), Sound.valueOf(name.toUpperCase(java.util.Locale.ROOT)), 1f, 1f);
        } catch (IllegalArgumentException ignored) {
            plugin.getLogger().warning("Unbekannter Sound in sounds." + key + ": " + name);
        }
    }
}