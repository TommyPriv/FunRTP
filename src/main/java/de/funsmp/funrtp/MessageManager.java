package de.funsmp.funrtp;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class MessageManager {
    private static final String PREFIX = "<white>Fun</white><aqua>SMP</aqua> <dark_gray>»</dark_gray> ";
    private final JavaPlugin plugin;
    private final MiniMessage mini = MiniMessage.miniMessage();
    public MessageManager(JavaPlugin plugin) { this.plugin = plugin; }
    public Component component(String message) { return mini.deserialize(PREFIX + "<white>" + message + "</white>"); }
    public Component raw(String message) { return mini.deserialize(message); }
    public void send(Player player, String key) { send(player, key, ""); }
    public void send(Player player, String key, String replacement) {
        String message = plugin.getConfig().getString("messages." + key, "<red>Unknown message.</red>");
        if (!replacement.isEmpty()) message = message.replace("<seconds>", replacement);
        player.sendMessage(mini.deserialize(PREFIX + message));
    }
    public void sound(Player player, String key) {
        String name = plugin.getConfig().getString("sounds." + key, "");
        if (name == null || name.isBlank()) return;
        try { player.playSound(player.getLocation(), Sound.valueOf(name.toUpperCase()), 1f, 1f); }
        catch (IllegalArgumentException ignored) { plugin.getLogger().warning("Unknown sound: " + name); }
    }
}