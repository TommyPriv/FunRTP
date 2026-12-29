package de.funsmp.funrtp;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.List;

public final class RTPMenu implements Listener {
    private static final String[] KEYS = {"overworld", "nether", "end"};
    private static final int[] SLOTS = {11, 13, 15};
    private final JavaPlugin plugin;
    private final ConfigManager config;
    private final MessageManager messages;
    private final RTPTeleportManager teleports;
    private final MiniMessage mini = MiniMessage.miniMessage();

    public RTPMenu(JavaPlugin plugin, ConfigManager config, MessageManager messages, RTPTeleportManager teleports) {
        this.plugin = plugin; this.config = config; this.messages = messages; this.teleports = teleports;
    }
    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, Component.text(config.title()));
        for (int i = 0; i < KEYS.length; i++) {
            String key = KEYS[i];
            ItemStack item = new ItemStack(config.material(key, Material.STONE));
            ItemMeta meta = item.getItemMeta();
            meta.displayName(mini.deserialize(config.itemName(key)));
            List<Component> lore = config.itemLore(key).stream().map(line -> mini.deserialize(line
                    .replace("<min>", String.valueOf(config.minRadius(key)))
                    .replace("<max>", String.valueOf(config.maxRadius(key))))).collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
            if (!config.enabled(key)) lore.add(mini.deserialize(config.message("item-disabled")));
            else if (!player.hasPermission("funrtp.world." + key)) lore.add(mini.deserialize(config.message("item-permission")));
            meta.lore(lore); item.setItemMeta(meta); inv.setItem(SLOTS[i], item);
        }
        player.openInventory(inv); messages.sound(player, "open");
    }
    @EventHandler public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!event.getView().title().equals(Component.text(config.title()))) return;
        event.setCancelled(true);
        int slot = event.getRawSlot();
        for (int i = 0; i < SLOTS.length; i++) if (slot == SLOTS[i]) {
            String key = KEYS[i];
            if (!config.enabled(key)) { messages.send(player, "disabled"); return; }
            if (!player.hasPermission("funrtp.world." + key)) { messages.send(player, "no-permission"); return; }
            player.closeInventory(); teleports.teleport(player, key); return;
        }
    }
    @EventHandler public void onDrag(InventoryDragEvent event) {
        if (event.getView().title().equals(Component.text(config.title()))) event.setCancelled(true);
    }
}