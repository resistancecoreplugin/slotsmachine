package com.resistancecore.gamblingmachine;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

public class InteractiveBlockListener implements Listener {
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteract(PlayerInteractEvent event) {
        // Ignore off-hand interactions to prevent double triggering
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        
        // Only handle right-click interactions with blocks
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }
        
        // Check if the block is a button or lever
        Material type = event.getClickedBlock().getType();
        if (!isButtonOrLever(type)) {
            return;
        }
        
        Player player = event.getPlayer();
        Location location = event.getClickedBlock().getLocation();
        
        // Check if this block is registered in our system
        InteractiveBlockManager.InteractiveBlock block = 
            InteractiveBlockManager.getInstance().getInteractiveBlock(location);
        
        if (block == null) {
            return;
        }
        
        // Player clicked a registered block, start slot machine
        double betAmount = block.getBetAmount();
        
        // Check if player has permission to use slots
        if (!player.hasPermission("gamblingmachine.use")) {
            player.sendMessage("§cYou don't have permission to use slot machines!");
            return;
        }
        
        // Check if player has enough money
        if (!GamblingMachinePlugin.getEconomy().has(player, betAmount)) {
            player.sendMessage("§cYou don't have enough money! You need $" + String.format("%.0f", betAmount));
            return;
        }
        
        // Let the player know what's happening
        player.sendMessage("§6§l[Slots] §r§7Starting slot machine with bet of §6$" + String.format("%.0f", betAmount) + "§7!");
        
        // Withdraw money and start slot machine
        GamblingMachinePlugin.getEconomy().withdrawPlayer(player, betAmount);
        
        // Create the slot machine and register it with the listener
        SlotMachine slotMachine = new SlotMachine(player, betAmount);
        GamblingMachinePlugin.getSlotMachineListener().registerSlotMachine(player, slotMachine);
        
        // Start spinning
        slotMachine.spin();
        
        // Event is handled by our plugin
        event.setCancelled(true);
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) {
            return;
        }
        
        Location location = event.getBlock().getLocation();
        InteractiveBlockManager.InteractiveBlock block = 
            InteractiveBlockManager.getInstance().getInteractiveBlock(location);
        
        if (block != null) {
            // This is a registered block being broken
            Player player = event.getPlayer();
            
            // Only admins can break registered blocks
            if (!player.hasPermission("gamblingmachine.admin")) {
                player.sendMessage("§cThis block is registered as a slot machine! You don't have permission to break it.");
                event.setCancelled(true);
                return;
            }
            
            // Admin is breaking the block, unregister it
            InteractiveBlockManager.getInstance().unregisterBlock(location);
            player.sendMessage("§aSlot machine block has been unregistered and removed.");
        }
    }
    
    private boolean isButtonOrLever(Material type) {
        return type == Material.STONE_BUTTON || 
               type == Material.OAK_BUTTON || 
               type == Material.SPRUCE_BUTTON || 
               type == Material.BIRCH_BUTTON || 
               type == Material.JUNGLE_BUTTON || 
               type == Material.ACACIA_BUTTON || 
               type == Material.DARK_OAK_BUTTON || 
               type == Material.CRIMSON_BUTTON || 
               type == Material.WARPED_BUTTON || 
               type == Material.POLISHED_BLACKSTONE_BUTTON || 
               type == Material.LEVER;
    }
}