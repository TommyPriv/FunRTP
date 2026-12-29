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
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class RTPMenu implements Listener {
    private static final String[] KEYS = {"overworld", "nether", "end"};
    private static final int[] SLOTS = {11, 13, 15};

    private final ConfigManager config;
    private final MessageManager messages;
    private final RTPTeleportManager teleports;
    private final MiniMessage mini = MiniMessage.miniMessage();

    public RTPMenu(ConfigManager config, MessageManager messages, RTPTeleportManager teleports) {
        this.config = config;
        this.messages = messages;
        this.teleports = teleports;
    }

    public void open(Player player) {
        MenuHolder holder = new MenuHolder();
        Inventory inventory = Bukkit.createInventory(holder, 27, Component.text(config.title()));
        holder.inventory = inventory;

        for (int i = 0; i < KEYS.length; i++) {
            String key = KEYS[i];
            ItemStack item = new ItemStack(config.material(key, fallback(key)));
            ItemMeta meta = item.getItemMeta();
            meta.displayName(mini.deserialize(config.itemName(key)));

            List<Component> lore = new ArrayList<>();
            for (String line : config.itemLore(key)) {
                lore.add(mini.deserialize(line
                        .replace("<min>", Integer.toString(config.minRadius(key)))
                        .replace("<max>", Integer.toString(config.maxRadius(key)))));
            }
            if (!config.enabled(key)) {
                lore.add(mini.deserialize(config.message("item-disabled")));
            } else if (!player.hasPermission("funrtp.world." + key)) {
                lore.add(mini.deserialize(config.message("item-permission")));
            }
            meta.lore(lore);
            item.setItemMeta(meta);
            inventory.setItem(SLOTS[i], item);
        }

        player.openInventory(inventory);
        messages.sound(player, "open");
    }

    private Material fallback(String key) {
        return switch (key) {
            case "overworld" -> Material.GRASS_BLOCK;
            case "nether" -> Material.NETHERRACK;
            case "end" -> Material.END_STONE;
            default -> Material.BARRIER;
        };
    }

    private boolean isOurMenu(Inventory inventory) {
        return inventory.getHolder() instanceof MenuHolder;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!isOurMenu(event.getView().getTopInventory())) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;
        int rawSlot = event.getRawSlot();
        if (rawSlot < 0 || rawSlot >= event.getView().getTopInventory().getSize()) return;

        for (int i = 0; i < SLOTS.length; i++) {
            if (rawSlot != SLOTS[i]) continue;
            String key = KEYS[i];

            // Re-check the config and permission at click time; the GUI is never the authority.
            if (!config.enabled(key)) {
                messages.send(player, "disabled");
                return;
            }
            if (!player.hasPermission("funrtp.world." + key)) {
                messages.send(player, "no-permission");
                return;
            }

            player.closeInventory();
            teleports.teleport(player, key);
            return;
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (isOurMenu(event.getView().getTopInventory())) event.setCancelled(true);
    }

    private static final class MenuHolder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}