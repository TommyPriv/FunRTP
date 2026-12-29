package de.funsmp.funrtp;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class RTPCommand implements CommandExecutor {
    private final MessageManager messages;
    private final RTPMenu menu;

    public RTPCommand(MessageManager messages, RTPMenu menu) {
        this.messages = messages;
        this.menu = menu;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            messages.send(sender, "players-only");
            return true;
        }
        if (!player.hasPermission("funrtp.use")) {
            messages.send(player, "no-permission");
            return true;
        }
        menu.open(player);
        return true;
    }
}