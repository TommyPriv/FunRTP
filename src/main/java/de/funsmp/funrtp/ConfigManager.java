package de.funsmp.funrtp;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.List;

public final class ConfigManager {
    private final JavaPlugin plugin;
    public ConfigManager(JavaPlugin plugin) { this.plugin = plugin; }
    public void reload() { plugin.reloadConfig(); }
    public String title() { return plugin.getConfig().getString("gui.title", "FunSMP | RTP"); }
    public int cooldownSeconds() { return Math.max(0, plugin.getConfig().getInt("cooldown-seconds", 60)); }
    public int maxAttempts() { return Math.max(1, plugin.getConfig().getInt("max-attempts", 50)); }
    public boolean enabled(String key) { return plugin.getConfig().getBoolean("worlds." + key + ".enabled", false); }
    public String worldName(String key) { return plugin.getConfig().getString("worlds." + key + ".world", ""); }
    public int minRadius(String key) { return Math.max(0, plugin.getConfig().getInt("worlds." + key + ".min-radius", 100)); }
    public int maxRadius(String key) { return Math.max(minRadius(key), plugin.getConfig().getInt("worlds." + key + ".max-radius", 2000)); }
    public Material material(String key, Material fallback) {
        String raw = plugin.getConfig().getString("gui.items." + key + ".material");
        Material material = raw == null ? null : Material.matchMaterial(raw);
        return material == null ? fallback : material;
    }
    public String itemName(String key) { return plugin.getConfig().getString("gui.items." + key + ".name", "<white>" + key + "</white>"); }
    public List<String> itemLore(String key) { return plugin.getConfig().getStringList("gui.items." + key + ".lore"); }
    public String message(String key) { return plugin.getConfig().getString("messages." + key, "<red>Unknown message.</red>"); }
    public String sound(String key) { return plugin.getConfig().getString("sounds." + key, ""); }
}