package com.resistancecore.gamblingmachine;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class SlotMachineListener implements Listener {
    private final String inventoryTitleCheck;
    private final Map<Player, SlotMachine> activeSlotMachines;
    
    public SlotMachineListener() {
        FileConfiguration config = GamblingMachinePlugin.getInstance().getConfig();
        String prefix = config.getString("messages.prefix", "§6§l[Slots]");
        this.inventoryTitleCheck = prefix + " §r§l" + SlotMachine.INVENTORY_TITLE;
        this.activeSlotMachines = new HashMap<>();
    }
    
    /**
     * Register an active slot machine for a player
     * @param player The player using the slot machine
     * @param slotMachine The slot machine instance
     */
    public void registerSlotMachine(Player player, SlotMachine slotMachine) {
        activeSlotMachines.put(player, slotMachine);
    }
    
    /**
     * Unregister an active slot machine for a player
     * @param player The player to unregister
     */
    public void unregisterSlotMachine(Player player) {
        activeSlotMachines.remove(player);
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(inventoryTitleCheck)) {
            return;
        }
        
        event.setCancelled(true);
        event.setResult(Event.Result.DENY);
        
        if (event.getCurrentItem() != null) {
            event.getCurrentItem().setAmount(event.getCurrentItem().getAmount());
        }
        
        if (event.getCursor() != null) {
            event.setCursor(null);
        }
        
        // Prevent any inventory interaction
        event.setCurrentItem(null);
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTitle().equals(inventoryTitleCheck)) {
            event.setCancelled(true);
            event.setResult(Event.Result.DENY);
        }
    }
    
    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getView().getTitle().equals(inventoryTitleCheck)) {
            Player player = (Player) event.getPlayer();
            player.playSound(player.getLocation(), Sound.BLOCK_CHEST_CLOSE, 1.0f, 1.0f);
            
            // Check if player has an active slot machine
            SlotMachine slotMachine = activeSlotMachines.get(player);
            if (slotMachine != null && slotMachine.isSpinning()) {
                // Notify the slot machine that inventory was closed
                slotMachine.setInventoryClosed();
                
                // We'll keep the slot machine in active map until the spin is complete
                // and results have been shown
            } else {
                // No active spinning machine, safe to remove from map
                unregisterSlotMachine(player);
            }
        }
    }
}