package de.funsmp.funrtp;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class CooldownManager {
    private final ConfigManager config;
    private final Map<UUID, Long> expiry = new HashMap<>();
    public CooldownManager(ConfigManager config) { this.config = config; }
    public long remainingSeconds(UUID id) {
        long left = expiry.getOrDefault(id, 0L) - System.currentTimeMillis();
        return Math.max(0, (left + 999) / 1000);
    }
    public boolean active(UUID id) { return remainingSeconds(id) > 0; }
    public void start(UUID id) { expiry.put(id, System.currentTimeMillis() + config.cooldownSeconds() * 1000L); }
}