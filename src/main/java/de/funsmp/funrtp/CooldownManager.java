package de.funsmp.funrtp;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CooldownManager {
    private final ConfigManager config;
    private final Map<UUID, Long> expiry = new ConcurrentHashMap<>();

    public CooldownManager(ConfigManager config) { this.config = config; }

    public long remainingSeconds(UUID id) {
        long end = expiry.getOrDefault(id, 0L);
        long left = end - System.currentTimeMillis();
        if (left <= 0) {
            expiry.remove(id, end);
            return 0;
        }
        return (left + 999) / 1000;
    }

    public boolean active(UUID id) { return remainingSeconds(id) > 0; }

    public void start(UUID id) {
        int seconds = config.cooldownSeconds();
        if (seconds <= 0) expiry.remove(id);
        else expiry.put(id, System.currentTimeMillis() + seconds * 1000L);
    }

    public void clear(UUID id) { expiry.remove(id); }
}