package com.resistancecore.gamblingmachine;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.BlockIterator;

public class SlotBlockCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cOnly players can use this command!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!player.hasPermission("gamblingmachine.admin")) {
            player.sendMessage("§cYou don't have permission to use this command!");
            return true;
        }
        
        if (args.length < 1) {
            sendHelpMessage(player);
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "register":
                return handleRegister(player, args);
                
            case "unregister":
                return handleUnregister(player);
                
            case "info":
                return handleInfo(player);
                
            default:
                sendHelpMessage(player);
                return true;
        }
    }
    
    private boolean handleRegister(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("§cUsage: /slotblock register <betAmount>");
            return true;
        }
        
        try {
            double betAmount = Double.parseDouble(args[1]);
            double minBet = GamblingMachinePlugin.getPluginConfig().getDouble("minimum-bet", 100);
            double maxBet = GamblingMachinePlugin.getPluginConfig().getDouble("maximum-bet", 10000);
            
            if (betAmount < minBet) {
                player.sendMessage("§cMinimum bet is $" + String.format("%.0f", minBet));
                return true;
            }
            
            if (betAmount > maxBet) {
                player.sendMessage("§cMaximum bet is $" + String.format("%.0f", maxBet));
                return true;
            }
            
            Block targetBlock = getTargetBlock(player);
            
            if (targetBlock == null) {
                player.sendMessage("§cYou must be looking at a block to register it!");
                return true;
            }
            
            Material type = targetBlock.getType();
            if (type != Material.STONE_BUTTON && 
                type != Material.OAK_BUTTON && 
                type != Material.SPRUCE_BUTTON && 
                type != Material.BIRCH_BUTTON && 
                type != Material.JUNGLE_BUTTON && 
                type != Material.ACACIA_BUTTON && 
                type != Material.DARK_OAK_BUTTON && 
                type != Material.CRIMSON_BUTTON && 
                type != Material.WARPED_BUTTON && 
                type != Material.POLISHED_BLACKSTONE_BUTTON && 
                type != Material.LEVER) {
                
                player.sendMessage("§cYou can only register buttons or levers!");
                return true;
            }
            
            Location location = targetBlock.getLocation();
            
            // Check if this block is already registered
            if (InteractiveBlockManager.getInstance().getInteractiveBlock(location) != null) {
                player.sendMessage("§cThis block is already registered!");
                return true;
            }
            
            InteractiveBlockManager.getInstance().registerBlock(location, betAmount);
            player.sendMessage("§aBlock registered successfully with bet amount of $" + String.format("%.0f", betAmount));
            
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid bet amount! Please enter a valid number.");
        }
        
        return true;
    }
    
    private boolean handleUnregister(Player player) {
        Block targetBlock = getTargetBlock(player);
        
        if (targetBlock == null) {
            player.sendMessage("§cYou must be looking at a block to unregister it!");
            return true;
        }
        
        Location location = targetBlock.getLocation();
        boolean removed = InteractiveBlockManager.getInstance().unregisterBlock(location);
        
        if (removed) {
            player.sendMessage("§aBlock unregistered successfully!");
        } else {
            player.sendMessage("§cThis block is not registered!");
        }
        
        return true;
    }
    
    private boolean handleInfo(Player player) {
        Block targetBlock = getTargetBlock(player);
        
        if (targetBlock == null) {
            player.sendMessage("§cYou must be looking at a block!");
            return true;
        }
        
        Location location = targetBlock.getLocation();
        InteractiveBlockManager.InteractiveBlock block = InteractiveBlockManager.getInstance().getInteractiveBlock(location);
        
        if (block == null) {
            player.sendMessage("§cThis block is not registered!");
            return true;
        }
        
        player.sendMessage("§6§l=== Block Info ===");
        player.sendMessage("§7Location: §f" + String.format("X:%d Y:%d Z:%d", 
                block.getLocation().getBlockX(), 
                block.getLocation().getBlockY(), 
                block.getLocation().getBlockZ()));
        player.sendMessage("§7World: §f" + block.getLocation().getWorld().getName());
        player.sendMessage("§7Bet Amount: §6$" + String.format("%.0f", block.getBetAmount()));
        
        return true;
    }
    
    private void sendHelpMessage(Player player) {
        player.sendMessage("§6§l=== Gambling Machine Block Commands ===");
        player.sendMessage("§6/slotblock register <betAmount> §7- Register the button/lever you're looking at");
        player.sendMessage("§6/slotblock unregister §7- Unregister the button/lever you're looking at");
        player.sendMessage("§6/slotblock info §7- View information about a registered block");
    }
    
    private Block getTargetBlock(Player player) {
        BlockIterator iterator = new BlockIterator(player, 5);
        Block block = null;
        
        while (iterator.hasNext()) {
            block = iterator.next();
            if (block.getType() != Material.AIR) {
                return block;
            }
        }
        
        return null;
    }
}