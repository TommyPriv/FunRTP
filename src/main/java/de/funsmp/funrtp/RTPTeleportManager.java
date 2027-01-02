package de.funsmp.funrtp;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class RTPTeleportManager {
    private static final int MAX_COORDINATE = 29_999_000;

    private final JavaPlugin plugin;
    private final ConfigManager config;
    private final MessageManager messages;
    private final CooldownManager cooldowns;
    private final Set<UUID> searching = new HashSet<>();

    public RTPTeleportManager(JavaPlugin plugin, ConfigManager config,
                              MessageManager messages, CooldownManager cooldowns) {
        this.plugin = plugin;
        this.config = config;
        this.messages = messages;
        this.cooldowns = cooldowns;
    }

    public void teleport(Player player, String dimension) {
        UUID id = player.getUniqueId();
        if (searching.contains(id)) {
            messages.send(player, "already-searching");
            return;
        }
        if (!player.hasPermission("funrtp.bypass.cooldown") && cooldowns.active(id)) {
            messages.send(player, "cooldown", Long.toString(cooldowns.remainingSeconds(id)));
            return;
        }

        if (!config.enabled(dimension)) {
            messages.send(player, "disabled");
            return;
        }

        World world = plugin.getServer().getWorld(config.worldName(dimension));
        if (world == null || !matchesEnvironment(world, dimension)) {
            messages.send(player, "world-missing");
            return;
        }

        searching.add(id);
        messages.send(player, "searching");
        try {
            Location target = findSafe(world, dimension);
            if (target == null) {
                messages.send(player, "failed");
                messages.sound(player, "failure");
                return;
            }

            target.setYaw(player.getLocation().getYaw());
            target.setPitch(0f);
            if (player.teleport(target)) {
                if (!player.hasPermission("funrtp.bypass.cooldown")) cooldowns.start(id);
                messages.send(player, "success");
                messages.sound(player, "success");
            } else {
                messages.send(player, "failed");
                messages.sound(player, "failure");
            }
        } catch (RuntimeException exception) {
            plugin.getLogger().warning("RTP failed for " + player.getName() + ": " + exception.getMessage());
            if (player.isOnline()) {
                messages.send(player, "failed");
                messages.sound(player, "failure");
            }
        } finally {
            searching.remove(id);
        }
    }

    private boolean matchesEnvironment(World world, String dimension) {
        return switch (dimension) {
            case "overworld" -> world.getEnvironment() == World.Environment.NORMAL;
            case "nether" -> world.getEnvironment() == World.Environment.NETHER;
            case "end" -> world.getEnvironment() == World.Environment.THE_END;
            default -> false;
        };
    }

    private Location findSafe(World world, String dimension) {
        int min = Math.min(config.minRadius(dimension), MAX_COORDINATE);
        int max = Math.min(Math.max(min, config.maxRadius(dimension)), MAX_COORDINATE);
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int attempt = 0; attempt < config.maxAttempts(); attempt++) {
            // Uniform distribution over the area of a circle, rather than clustering at its centre.
            double angle = random.nextDouble(0.0, Math.PI * 2.0);
            double radius;
            if (min == max) {
                radius = min;
            } else {
                double minSquared = (double) min * min;
                double maxSquared = (double) max * max;
                radius = Math.sqrt(random.nextDouble(minSquared, maxSquared));
            }
            int x = (int) Math.round(Math.cos(angle) * radius);
            int z = (int) Math.round(Math.sin(angle) * radius);

            if (dimension.equals("nether")) {
                Location netherCandidate = findNetherSafe(world, x, z);
                if (netherCandidate != null) return netherCandidate;
                continue;
            }

            int y = world.getHighestBlockYAt(x, z);
            Location candidate = safeCandidate(world, x, y, z);
            if (candidate != null) return candidate;
        }
        return null;
    }

    /**
     * Nether's highest block is commonly the bedrock roof (around Y=127).
     * Never use getHighestBlockYAt there; search the playable interior instead.
     */
    private Location findNetherSafe(World world, int x, int z) {
        int highestPlayableY = Math.min(world.getMaxHeight() - 8, 120);
        int lowestPlayableY = Math.max(world.getMinHeight() + 4, 32);
        for (int y = highestPlayableY; y >= lowestPlayableY; y--) {
            Block floor = world.getBlockAt(x, y, z);
            if (floor.getType() == Material.BEDROCK) continue;
            Location candidate = safeCandidate(world, x, y, z);
            if (candidate != null) return candidate;
        }
        return null;
    }

    private Location safeCandidate(World world, int x, int y, int z) {
        if (y <= world.getMinHeight() || y + 2 >= world.getMaxHeight()) return null;
        Location candidate = new Location(world, x + 0.5, y + 1.0, z + 0.5);
        if (!world.getWorldBorder().isInside(candidate)) return null;

        Block floor = world.getBlockAt(x, y, z);
        Block feet = world.getBlockAt(x, y + 1, z);
        Block head = world.getBlockAt(x, y + 2, z);
        if (!floor.getType().isSolid() || floor.isLiquid() || floor.getType() == Material.BEDROCK) return null;
        if (!feet.isPassable() || !head.isPassable()) return null;
        if (feet.isLiquid() || head.isLiquid()) return null;
        if (dangerous(floor.getType()) || dangerous(feet.getType()) || dangerous(head.getType())) return null;
        if (floor.getType().name().contains("LEAVES")) return null;
        return candidate;
    }

    private boolean dangerous(Material material) {
        String name = material.name();
        return name.contains("LAVA")
                || name.contains("FIRE")
                || name.contains("MAGMA")
                || name.contains("CACTUS")
                || name.contains("CAMPFIRE")
                || name.contains("SWEET_BERRY")
                || name.contains("POWDER_SNOW")
                || name.contains("WITHER_ROSE")
                || name.contains("DRIPSTONE")
                || name.contains("POINTED_DRIPSTONE")
                || name.contains("COBWEB")
                || name.contains("BUBBLE_COLUMN");
    }
}