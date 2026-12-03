package io.github.trainboy15.xrayalert.commands;

import io.github.trainboy15.xrayalert.XrayAlert;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class XrayAlertCommand implements CommandExecutor, TabCompleter {

    private final XrayAlert plugin;

    public XrayAlertCommand(XrayAlert plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendUsage(sender, label);
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("xrayalerts.admin")) {
                sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
                return true;
            }
            plugin.reloadConfig();
            plugin.getOreTracker().reset();
            sender.sendMessage(ChatColor.GREEN + "[XrayAlert] Configuration reloaded.");
            return true;
        }

        if (args[0].equalsIgnoreCase("history")) {
            if (!sender.hasPermission("xrayalerts.history")) {
                sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
                return true;
            }

            if (args.length < 2) {
                sender.sendMessage(ChatColor.RED + "Usage: /" + label + " history <player> [limit]");
                return true;
            }

            String targetPlayer = args[1];
            int limit = 10;

            if (args.length >= 3) {
                try {
                    limit = Math.max(1, Math.min(50, Integer.parseInt(args[2])));
                } catch (NumberFormatException e) {
                    sender.sendMessage(ChatColor.RED + "Limit must be a number between 1 and 50.");
                    return true;
                }
            }

            sender.sendMessage(ChatColor.GRAY + "Searching alert history for " + ChatColor.WHITE + targetPlayer + ChatColor.GRAY + "...");

            plugin.getLog().getPlayerLogs(targetPlayer, limit, logs -> {
                if (sender instanceof Player && !((Player) sender).isOnline()) {
                    return;
                }

                if (logs.isEmpty()) {
                    sender.sendMessage(ChatColor.YELLOW + "No XrayAlert history found for " + targetPlayer + ".");
                    return;
                }

                sender.sendMessage(ChatColor.RED + "=== XrayAlert History: " + ChatColor.WHITE + targetPlayer + ChatColor.RED + " ===");
                for (String line : logs) {
                    sender.sendMessage(ChatColor.GRAY + line);
                }
            });
            return true;
        }

        sendUsage(sender, label);
        return true;
    }

    private void sendUsage(CommandSender sender, String label) {
        sender.sendMessage(ChatColor.YELLOW + "Usage: /" + label + " <reload|history>");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> subcommands = new ArrayList<>();
            if (sender.hasPermission("xrayalerts.admin")) {
                subcommands.add("reload");
            }
            if (sender.hasPermission("xrayalerts.history")) {
                subcommands.add("history");
            }

            String partial = args[0].toLowerCase();
            return subcommands.stream()
                    .filter(sub -> sub.startsWith(partial))
                    .collect(Collectors.toList());
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("history") && sender.hasPermission("xrayalerts.history")) {
            String partial = args[1].toLowerCase();
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(partial))
                    .collect(Collectors.toList());
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("history") && sender.hasPermission("xrayalerts.history")) {
            return Arrays.asList("10", "25", "50").stream()
                    .filter(num -> num.startsWith(args[2]))
                    .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }
}
