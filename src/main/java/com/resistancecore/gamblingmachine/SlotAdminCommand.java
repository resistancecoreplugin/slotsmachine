package com.resistancecore.gamblingmachine;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class SlotAdminCommand implements CommandExecutor {
    private final LanguageManager langManager = LanguageManager.getInstance();
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("gamblingmachine.admin")) {
            if (sender instanceof Player) {
                sender.sendMessage("§c" + langManager.getMessage("general.no_permission", (Player)sender));
            } else {
                sender.sendMessage("§cYou don't have permission to use this command!");
            }
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage("§cUsage: /slotadmin <reload|stats>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload":
                GamblingMachinePlugin.getInstance().reloadPluginConfig();
                if (sender instanceof Player) {
                    sender.sendMessage("§a" + langManager.getMessage("admin.config_reloaded", (Player)sender));
                } else {
                    sender.sendMessage("§aConfiguration reloaded successfully!");
                }
                break;
                
            case "stats":
                showStats(sender);
                break;
                
            default:
                if (sender instanceof Player) {
                    Map<String, String> replacements = new HashMap<>();
                    replacements.put("command", args[0]);
                    sender.sendMessage("§c" + langManager.getMessage("general.unknown_command", (Player)sender, replacements));
                } else {
                    sender.sendMessage("§cUnknown subcommand. Use /slotadmin <reload|stats>");
                }
        }
        
        return true;
    }
    
    private void showStats(CommandSender sender) {
        FileConfiguration config = GamblingMachinePlugin.getPluginConfig();
        
        if (sender instanceof Player) {
            Player player = (Player) sender;
            sender.sendMessage("§6§l" + langManager.getMessage("admin.stats_title", player));
            
            // Betting Limits
            sender.sendMessage("§e§l" + langManager.getMessage("admin.betting_limits", player));
            
            Map<String, String> replacements = new HashMap<>();
            
            replacements.put("amount", String.valueOf(config.getDouble("minimum-bet")));
            sender.sendMessage("§7" + langManager.getMessage("admin.minimum_bet", player, replacements));
            
            replacements.put("amount", String.valueOf(config.getDouble("maximum-bet")));
            sender.sendMessage("§7" + langManager.getMessage("admin.maximum_bet", player, replacements));
            
            // Multipliers
            sender.sendMessage("\n§e§l" + langManager.getMessage("admin.multipliers", player));
            sender.sendMessage("§7" + langManager.getMessage("symbols.diamond", player) + ": §6" + config.getDouble("multipliers.diamond") + "x");
            sender.sendMessage("§7" + langManager.getMessage("symbols.gold", player) + ": §6" + config.getDouble("multipliers.gold") + "x");
            sender.sendMessage("§7" + langManager.getMessage("symbols.emerald", player) + ": §6" + config.getDouble("multipliers.emerald") + "x");
            sender.sendMessage("§7" + langManager.getMessage("symbols.iron", player) + ": §6" + config.getDouble("multipliers.iron") + "x");
            sender.sendMessage("§7" + langManager.getMessage("symbols.copper", player) + ": §6" + config.getDouble("multipliers.copper") + "x");
            sender.sendMessage("§7" + langManager.getMessage("symbols.coal", player) + ": §6" + config.getDouble("multipliers.coal") + "x");
            sender.sendMessage("§7" + langManager.getMessage("symbols.redstone", player) + ": §6" + config.getDouble("multipliers.redstone") + "x");
            
            // Probabilities
            sender.sendMessage("\n§e§l" + langManager.getMessage("admin.probabilities", player));
            sender.sendMessage("§7" + langManager.getMessage("symbols.diamond", player) + ": §6" + config.getDouble("weights.diamond") + "%");
            sender.sendMessage("§7" + langManager.getMessage("symbols.gold", player) + ": §6" + config.getDouble("weights.gold") + "%");
            sender.sendMessage("§7" + langManager.getMessage("symbols.emerald", player) + ": §6" + config.getDouble("weights.emerald") + "%");
            sender.sendMessage("§7" + langManager.getMessage("symbols.iron", player) + ": §6" + config.getDouble("weights.iron") + "%");
            sender.sendMessage("§7" + langManager.getMessage("symbols.copper", player) + ": §6" + config.getDouble("weights.copper") + "%");
            sender.sendMessage("§7" + langManager.getMessage("symbols.coal", player) + ": §6" + config.getDouble("weights.coal") + "%");
            sender.sendMessage("§7" + langManager.getMessage("symbols.redstone", player) + ": §6" + config.getDouble("weights.redstone") + "%");
            
            // Sound Settings
            sender.sendMessage("\n§e§l" + langManager.getMessage("admin.sound_settings", player));
            sender.sendMessage("§7Enabled: §6" + config.getBoolean("sounds.enabled"));
            sender.sendMessage("§7Volume: §6" + config.getDouble("sounds.volume"));
            sender.sendMessage("§7Spin Pitch Increment: §6" + config.getDouble("sounds.spin-pitch-increment"));
        } else {
            // For console, use English
            sender.sendMessage("§6§l=== Slot Machine Stats ===");
            
            // Betting Limits
            sender.sendMessage("§e§lBetting Limits:");
            sender.sendMessage("§7Minimum Bet: §6" + config.getDouble("minimum-bet") + " coins");
            sender.sendMessage("§7Maximum Bet: §6" + config.getDouble("maximum-bet") + " coins");
            
            // Multipliers
            sender.sendMessage("\n§e§lMultipliers:");
            sender.sendMessage("§7Diamond: §6" + config.getDouble("multipliers.diamond") + "x");
            sender.sendMessage("§7Gold: §6" + config.getDouble("multipliers.gold") + "x");
            sender.sendMessage("§7Emerald: §6" + config.getDouble("multipliers.emerald") + "x");
            sender.sendMessage("§7Iron: §6" + config.getDouble("multipliers.iron") + "x");
            sender.sendMessage("§7Copper: §6" + config.getDouble("multipliers.copper") + "x");
            sender.sendMessage("§7Coal: §6" + config.getDouble("multipliers.coal") + "x");
            sender.sendMessage("§7Redstone: §6" + config.getDouble("multipliers.redstone") + "x");
            
            // Probabilities
            sender.sendMessage("\n§e§lProbabilities:");
            sender.sendMessage("§7Diamond: §6" + config.getDouble("weights.diamond") + "%");
            sender.sendMessage("§7Gold: §6" + config.getDouble("weights.gold") + "%");
            sender.sendMessage("§7Emerald: §6" + config.getDouble("weights.emerald") + "%");
            sender.sendMessage("§7Iron: §6" + config.getDouble("weights.iron") + "%");
            sender.sendMessage("§7Copper: §6" + config.getDouble("weights.copper") + "%");
            sender.sendMessage("§7Coal: §6" + config.getDouble("weights.coal") + "%");
            sender.sendMessage("§7Redstone: §6" + config.getDouble("weights.redstone") + "%");
            
            // Sound Settings
            sender.sendMessage("\n§e§lSound Settings:");
            sender.sendMessage("§7Enabled: §6" + config.getBoolean("sounds.enabled"));
            sender.sendMessage("§7Volume: §6" + config.getDouble("sounds.volume"));
            sender.sendMessage("§7Spin Pitch Increment: §6" + config.getDouble("sounds.spin-pitch-increment"));
        }
    }
}