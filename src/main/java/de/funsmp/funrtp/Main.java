package de.funsmp.funrtp;

import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {
    @Override
    public void onEnable() {
        saveDefaultConfig();
        ConfigManager config = new ConfigManager(this);
        MessageManager messages = new MessageManager(this);
        CooldownManager cooldowns = new CooldownManager(config);
        RTPTeleportManager teleports = new RTPTeleportManager(this, config, messages, cooldowns);
        RTPMenu menu = new RTPMenu(config, messages, teleports);
        getServer().getPluginManager().registerEvents(menu, this);

        if (getCommand("rtp") == null) {
            getLogger().severe("Command 'rtp' is missing from plugin.yml; disabling FunRTP.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getCommand("rtp").setExecutor(new RTPCommand(messages, menu));
        getLogger().info("FunRTP enabled.");
    }
}