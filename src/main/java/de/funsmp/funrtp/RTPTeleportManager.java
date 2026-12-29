package de.funsmp.funrtp;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.concurrent.ThreadLocalRandom;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class RTPTeleportManager {
    private final JavaPlugin plugin;
    private final ConfigManager config;
    private final MessageManager messages;
    private final CooldownManager cooldowns;
    private final Set<UUID> searching = new HashSet<>();
    public RTPTeleportManager(JavaPlugin plugin, ConfigManager config, MessageManager messages, CooldownManager cooldowns) {
        this.plugin = plugin; this.config = config; this.messages = messages; this.cooldowns = cooldowns;
    }
    public void teleport(Player player, String dimension) {
        if (searching.contains(player.getUniqueId())) { messages.send(player, "already-searching"); return; }
        if (!player.hasPermission("funrtp.bypass.cooldown") && cooldowns.active(player.getUniqueId())) {
            messages.send(player, "cooldown", String.valueOf(cooldowns.remainingSeconds(player.getUniqueId()))); return;
        }
        World world = plugin.getServer().getWorld(config.worldName(dimension));
        if (world == null) { messages.send(player, "world-missing"); return; }
        searching.add(player.getUniqueId());
        messages.send(player, "searching");
        Location target = findSafe(world, dimension);
        searching.remove(player.getUniqueId());
        if (target == null) { messages.send(player, "failed"); messages.sound(player, "failure"); return; }
        target.setYaw(player.getLocation().getYaw()); target.setPitch(0);
        if (player.teleport(target)) {
            if (!player.hasPermission("funrtp.bypass.cooldown")) cooldowns.start(player.getUniqueId());
            messages.send(player, "success"); messages.sound(player, "success");
        } else { messages.send(player, "failed"); messages.sound(player, "failure"); }
    }
    private Location findSafe(World world, String dimension) {
        int min = config.minRadius(dimension), max = config.maxRadius(dimension);
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int attempt = 0; attempt < config.maxAttempts(); attempt++) {
            double angle = random.nextDouble(0, Math.PI * 2);
            int radius = random.nextInt(min, Math.max(min + 1, max + 1));
            int x = (int) Math.round(Math.cos(angle) * radius);
            int z = (int) Math.round(Math.sin(angle) * radius);
            if (Math.abs(x) > world.getWorldBorder().getSize() / 2 || Math.abs(z) > world.getWorldBorder().getSize() / 2) continue;
            int y = world.getHighestBlockYAt(x, z);
            if (y <= world.getMinHeight() || y + 2 >= world.getMaxHeight()) continue;
            Block floor = world.getBlockAt(x, y, z);
            Block feet = world.getBlockAt(x, y + 1, z);
            Block head = world.getBlockAt(x, y + 2, z);
            if (!floor.getType().isSolid() || !feet.isPassable() || !head.isPassable()) continue;
            if (dangerous(floor.getType()) || dangerous(feet.getType()) || dangerous(head.getType())) continue;
            if (floor.isLiquid() || feet.isLiquid() || head.isLiquid()) continue;
            return new Location(world, x + 0.5, y + 1.0, z + 0.5);
        }
        return null;
    }
    private boolean dangerous(Material material) {
        String name = material.name();
        return name.contains("LAVA") || name.contains("FIRE") || name.contains("MAGMA")
                || name.contains("CACTUS") || name.contains("CAMPFIRE") || name.contains("SWEET_BERRY")
                || name.contains("POWDER_SNOW") || name.contains("WITHER_ROSE") || name.contains("DRIPSTONE");
    }
}