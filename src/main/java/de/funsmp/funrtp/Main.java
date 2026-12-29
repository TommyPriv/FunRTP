package de.funsmp.funrtp;

import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {
    private ConfigManager configManager;
    private MessageManager messages;
    private CooldownManager cooldowns;
    private RTPTeleportManager teleportManager;

    @Override public void onEnable() {
        saveDefaultConfig();
        configManager = new ConfigManager(this);
        messages = new MessageManager(this);
        cooldowns = new CooldownManager(configManager);
        teleportManager = new RTPTeleportManager(this, configManager, messages, cooldowns);
        RTPMenu menu = new RTPMenu(this, configManager, messages, teleportManager);
        getServer().getPluginManager().registerEvents(menu, this);
        RTPCommand command = new RTPCommand(messages, menu);
        if (getCommand("rtp") != null) getCommand("rtp").setExecutor(command);
        getLogger().info("FunRTP enabled.");
    }

    public ConfigManager configManager() { return configManager; }
    public MessageManager messages() { return messages; }
}