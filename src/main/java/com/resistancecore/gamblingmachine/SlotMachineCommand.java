package com.resistancecore.gamblingmachine;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;

public class SlotMachineCommand implements CommandExecutor {
    private final LanguageManager langManager = LanguageManager.getInstance();
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Check if we have a player target
        Player player = null;
        
        // If sender is player, use them directly
        if (sender instanceof Player) {
            player = (Player) sender;
            
            // If args[0] is "help" or missing, show help
            if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
                showMultipliers(player);
                return true;
            }
        } 
        // If sender is not a player (console or command block)
        else {
            // Need a player argument for command blocks/console
            if (args.length < 2) {
                sender.sendMessage("§cUsage: /slots <player> <amount>");
                return true;
            }
            
            // Get player from first argument
            player = Bukkit.getPlayer(args[0]);
            if (player == null || !player.isOnline()) {
                sender.sendMessage("§cPlayer not found or not online!");
                return true;
            }
            
            // Shift arguments to handle player argument (args[0] becomes amount)
            String[] newArgs = new String[args.length - 1];
            System.arraycopy(args, 1, newArgs, 0, args.length - 1);
            args = newArgs;
        }
        
        // Common logic for both player and command block runs
        FileConfiguration config = GamblingMachinePlugin.getInstance().getConfig();
        
        try {
            double betAmount = Double.parseDouble(args[0]);
            double minBet = config.getDouble("minimum-bet", 100);
            double maxBet = config.getDouble("maximum-bet", 10000);
            
            if (betAmount < minBet) {
                // Use translated message
                Map<String, String> replacements = new HashMap<>();
                replacements.put("amount", String.format("%.0f", minBet));
                
                if (sender instanceof Player) {
                    sender.sendMessage("§c" + langManager.getMessage("slots.bet_too_low", (Player)sender, replacements));
                    showMultipliers((Player)sender);
                } else {
                    sender.sendMessage("§cMinimum bet is $" + String.format("%.0f", minBet));
                }
                return true;
            }
            
            if (betAmount > maxBet) {
                // Use translated message
                Map<String, String> replacements = new HashMap<>();
                replacements.put("amount", String.format("%.0f", maxBet));
                
                if (sender instanceof Player) {
                    sender.sendMessage("§c" + langManager.getMessage("slots.bet_too_high", (Player)sender, replacements));
                    showMultipliers((Player)sender);
                } else {
                    sender.sendMessage("§cMaximum bet is $" + String.format("%.0f", maxBet));
                }
                return true;
            }
            
            if (!GamblingMachinePlugin.getEconomy().has(player, betAmount)) {
                // Use translated message
                Map<String, String> replacements = new HashMap<>();
                replacements.put("amount", String.format("%.0f", betAmount));
                
                sender.sendMessage("§c" + langManager.getMessage("general.not_enough_money", player, replacements));
                return true;
            }
            
            GamblingMachinePlugin.getEconomy().withdrawPlayer(player, betAmount);
            
            // Create and register the slot machine
            SlotMachine slotMachine = new SlotMachine(player, betAmount);
            GamblingMachinePlugin.getSlotMachineListener().registerSlotMachine(player, slotMachine);
            
            // Start spinning
            slotMachine.spin();
            
        } catch (NumberFormatException e) {
            if (sender instanceof Player) {
                sender.sendMessage("§c" + langManager.getMessage("general.invalid_bet", (Player)sender));
                showMultipliers((Player)sender);
            } else {
                sender.sendMessage("§cInvalid bet amount!");
            }
        }
        
        return true;
    }
    
    private void showMultipliers(Player player) {
        FileConfiguration config = GamblingMachinePlugin.getInstance().getConfig();
        ConfigurationSection multipliers = config.getConfigurationSection("multipliers");
        
        if (multipliers == null) return;
        
        player.sendMessage("");
        player.sendMessage("§6§l" + langManager.getMessage("help.slot_rewards", player));
        player.sendMessage("§7" + langManager.getMessage("help.match_symbols", player));
        player.sendMessage("");
        
        // Diamond - highest multiplier
        double value = multipliers.getDouble("diamond", 100.0);
        player.sendMessage("§b◆ §f" + langManager.getMessage("symbols.diamond", player) + ": §b" + formatMultiplier(value));
        
        // Gold
        value = multipliers.getDouble("gold", 50.0);
        player.sendMessage("§6◆ §f" + langManager.getMessage("symbols.gold", player) + ": §6" + formatMultiplier(value));
        
        // Emerald
        value = multipliers.getDouble("emerald", 25.0);
        player.sendMessage("§a◆ §f" + langManager.getMessage("symbols.emerald", player) + ": §a" + formatMultiplier(value));
        
        // Iron
        value = multipliers.getDouble("iron", 10.0);
        player.sendMessage("§7◆ §f" + langManager.getMessage("symbols.iron", player) + ": §7" + formatMultiplier(value));
        
        // Copper
        value = multipliers.getDouble("copper", 5.0);
        player.sendMessage("§6◆ §f" + langManager.getMessage("symbols.copper", player) + ": §6" + formatMultiplier(value));
        
        // Coal
        value = multipliers.getDouble("coal", 3.0);
        player.sendMessage("§8◆ §f" + langManager.getMessage("symbols.coal", player) + ": §8" + formatMultiplier(value));
        
        // Redstone
        value = multipliers.getDouble("redstone", 2.0);
        player.sendMessage("§c◆ §f" + langManager.getMessage("symbols.redstone", player) + ": §c" + formatMultiplier(value));
        
        player.sendMessage("");
        player.sendMessage("§7" + langManager.getMessage("help.usage", player));
        
        double minBet = config.getDouble("minimum-bet", 100);
        double maxBet = config.getDouble("maximum-bet", 10000);
        
        Map<String, String> replacements = new HashMap<>();
        replacements.put("min", formatNumber(minBet));
        replacements.put("max", formatNumber(maxBet));
        
        player.sendMessage("§7" + langManager.getMessage("help.bet_range", player, replacements));
        player.sendMessage("");
    }
    
    private String formatMultiplier(double value) {
        return value + "x";
    }
    
    private String formatNumber(double amount) {
        if (amount >= 1000000) {
            return String.format("%.1fM", amount / 1000000);
        } else if (amount >= 1000) {
            return String.format("%.1fK", amount / 1000);
        }
        return String.format("%.0f", amount);
    }
}