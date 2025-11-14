package com.resistancecore.gamblingmachine;

import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.security.SecureRandom;
import java.util.*;
import java.util.HashMap;
import java.util.Map;

public class SlotMachine {
    private static final Material[] SLOT_ITEMS = {
        Material.DIAMOND,           // Jackpot
        Material.GOLD_INGOT,       // High value
        Material.EMERALD,          // Medium-high value
        Material.IRON_INGOT,       // Medium value
        Material.COPPER_INGOT,     // Low-medium value
        Material.COAL,             // Low value
        Material.REDSTONE          // Lowest value
    };
    
    private final Map<Material, Double> multiplierMap = new HashMap<>();
    private final Map<Material, Double> weightMap = new HashMap<>();
    private static final int[] SLOTS = {11, 13, 15};
    
    private final Player player;
    private final double betAmount;
    private final Inventory inventory;
    private int spins = 0;
    private final List<Material> finalResults = new ArrayList<>();
    private boolean isSpinning = false;
    private final Random RANDOM = new SecureRandom();
    private final FileConfiguration config;
    private final String prefix;
    private final float soundVolume;
    private final float spinPitchIncrement;
    private BukkitRunnable spinningTask = null;
    private boolean inventoryClosed = false;
    
    public static final String INVENTORY_TITLE = "✦ Slot Machine ✦"; // Static title for reference
    private final LanguageManager langManager = LanguageManager.getInstance();
    
    public SlotMachine(Player player, double betAmount) {
        this.player = player;
        this.betAmount = betAmount;
        this.config = GamblingMachinePlugin.getInstance().getConfig();
        this.prefix = config.getString("messages.prefix", "§6§l[Slots]");
        this.soundVolume = (float) config.getDouble("sounds.volume", 1.0);
        this.spinPitchIncrement = (float) config.getDouble("sounds.spin-pitch-increment", 0.05);
        
        loadMultipliers();
        loadWeights();
        
        this.inventory = Bukkit.createInventory(null, 27, prefix + " §r§l" + INVENTORY_TITLE);
        setupInventory();
    }
    
    private void loadMultipliers() {
        ConfigurationSection multiplierSection = config.getConfigurationSection("multipliers");
        if (multiplierSection != null) {
            multiplierMap.put(Material.DIAMOND, multiplierSection.getDouble("diamond", 100.0));
            multiplierMap.put(Material.GOLD_INGOT, multiplierSection.getDouble("gold", 50.0));
            multiplierMap.put(Material.EMERALD, multiplierSection.getDouble("emerald", 25.0));
            multiplierMap.put(Material.IRON_INGOT, multiplierSection.getDouble("iron", 10.0));
            multiplierMap.put(Material.COPPER_INGOT, multiplierSection.getDouble("copper", 5.0));
            multiplierMap.put(Material.COAL, multiplierSection.getDouble("coal", 3.0));
            multiplierMap.put(Material.REDSTONE, multiplierSection.getDouble("redstone", 2.0));
        }
    }
    
    private void loadWeights() {
        ConfigurationSection weightSection = config.getConfigurationSection("weights");
        if (weightSection != null) {
            weightMap.put(Material.DIAMOND, weightSection.getDouble("diamond", 1.0));
            weightMap.put(Material.GOLD_INGOT, weightSection.getDouble("gold", 3.0));
            weightMap.put(Material.EMERALD, weightSection.getDouble("emerald", 5.0));
            weightMap.put(Material.IRON_INGOT, weightSection.getDouble("iron", 10.0));
            weightMap.put(Material.COPPER_INGOT, weightSection.getDouble("copper", 15.0));
            weightMap.put(Material.COAL, weightSection.getDouble("coal", 30.0));
            weightMap.put(Material.REDSTONE, weightSection.getDouble("redstone", 36.0));
        }
    }
    
    private void setupInventory() {
        Material[] borderPattern = {
            Material.YELLOW_STAINED_GLASS_PANE,
            Material.ORANGE_STAINED_GLASS_PANE
        };
        
        for (int i = 0; i < inventory.getSize(); i++) {
            if (!isSlotPosition(i)) {
                inventory.setItem(i, createItem(
                    borderPattern[i % 2],
                    "§6§l✦",
                    Arrays.asList("§7Bet Amount: §6" + betAmount + " coins")
                ));
            }
        }
        
        for (int slot : SLOTS) {
            inventory.setItem(slot, createItem(SLOT_ITEMS[0], "§6§lSpinning...", null));
        }
    }
    
    private boolean isSlotPosition(int pos) {
        return Arrays.stream(SLOTS).anyMatch(slot -> slot == pos);
    }
    
    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore != null) meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }
    
    public void spin() {
        if (isSpinning) return;
        isSpinning = true;
        inventoryClosed = false;
        player.openInventory(inventory);
        startSpinningAnimation();
    }
    
    private Material getWeightedRandomItem() {
        double totalWeight = weightMap.values().stream().mapToDouble(Double::doubleValue).sum();
        double random = RANDOM.nextDouble() * totalWeight;
        double weightSum = 0.0;
        
        for (Material item : SLOT_ITEMS) {
            weightSum += weightMap.getOrDefault(item, 1.0);
            if (random <= weightSum) {
                return item;
            }
        }
        
        return SLOT_ITEMS[SLOT_ITEMS.length - 1];
    }
    
    private void startSpinningAnimation() {
        finalResults.clear();
        spins = 0;
        
        // Pre-calculate results with proper weighting
        for (int i = 0; i < SLOTS.length; i++) {
            Material result = getWeightedRandomItem();
            finalResults.add(result);
        }
        
        spinningTask = new BukkitRunnable() {
            private boolean allSlotsStoppedSpinning = false;
            private int delayAfterStoppingSpins = 0;
            
            @Override
            public void run() {
                String expectedTitle = prefix + " §r§l" + INVENTORY_TITLE;
                
                // Check if inventory was closed or spinning was stopped
                if (!isSpinning) {
                    this.cancel();
                    spinningTask = null;
                    return;
                }
                
                // Check if player closed inventory
                if (inventoryClosed || !player.getOpenInventory().getTitle().equals(expectedTitle)) {
                    this.cancel();
                    spinningTask = null;
                    
                    // Even if inventory is closed, we should still show the result
                    updateAllSlotsToFinal();
                    showFinalResults();
                    return;
                }

                // Check if we've reached max spins
                if (spins >= 45) {
                    // Force update all slots to show final results
                    updateAllSlotsToFinal();
                    
                    // If this is the first time we've reached max spins
                    if (!allSlotsStoppedSpinning) {
                        allSlotsStoppedSpinning = true;
                        // Let's wait a moment for players to see the final results
                        delayAfterStoppingSpins = 0;
                    } else {
                        // Wait for a short delay (2 ticks here = 0.1 seconds)
                        delayAfterStoppingSpins++;
                        if (delayAfterStoppingSpins >= 2) {
                            this.cancel();
                            spinningTask = null;
                            showFinalResults();
                            return;
                        }
                    }
                } else {
                    // Normal spinning animation
                    updateSlots();
                    playSpinSound();
                    spins++;
                }
            }
        };
        
        spinningTask.runTaskTimer(GamblingMachinePlugin.getInstance(), 0L, spins > 35 ? 4L : 2L);
    }

    private void updateSlots() {
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack item;
            if ((spins >= 35 && i == 0) || (spins >= 40 && i == 1) || (spins >= 45 && i == 2)) {
                Material finalMaterial = finalResults.get(i);
                item = createLockedItem(finalMaterial, "§6§l" + getSymbolName(finalMaterial));
            } else {
                // Use weighted random for animation too
                Material randomMaterial = getWeightedRandomItem();
                item = createLockedItem(randomMaterial, "§6§lSpinning...");
            }
            inventory.setItem(SLOTS[i], item);
        }
    }
    
    // New method to update all slots to show their final results
    private void updateAllSlotsToFinal() {
        for (int i = 0; i < SLOTS.length; i++) {
            Material finalMaterial = finalResults.get(i);
            ItemStack item = createLockedItem(finalMaterial, "§6§l" + getSymbolName(finalMaterial));
            inventory.setItem(SLOTS[i], item);
        }
    }

    private ItemStack createLockedItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setUnbreakable(true);
            meta.addItemFlags(org.bukkit.inventory.ItemFlag.HIDE_UNBREAKABLE);
            item.setItemMeta(meta);
        }
        return item;
    }
    
    private void playSpinSound() {
        float pitch = Math.min(2.0f, 0.5f + (spins * 0.05f));
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, pitch);
    }
    
    public void setInventoryClosed() {
        this.inventoryClosed = true;
    }
    
    public boolean isSpinning() {
        return isSpinning;
    }
    
    private void showFinalResults() {
        boolean isWin = checkWin();
        if (isWin) {
            handleWin();
        } else {
            handleLoss();
        }
        isSpinning = false;
    }
    
    private boolean checkWin() {
        if (finalResults.isEmpty()) return false;
        Material firstItem = finalResults.get(0);
        return finalResults.stream().allMatch(item -> item.equals(firstItem));
    }
    
    private void handleWin() {
        Material winningItem = finalResults.get(0);
        double multiplier = multiplierMap.getOrDefault(winningItem, 2.0);
        double winAmount = betAmount * multiplier;
        
        if (config.getBoolean("sounds.enabled", true)) {
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, soundVolume, 1.0f);
            player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_BLAST, soundVolume, 0.5f);
        }
        
        player.spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 2, 0), 50, 0.5, 0.5, 0.5, 0.1);
        
        String symbolName = getSymbolName(winningItem);
        String formattedAmount = formatNumber(winAmount);
        
        // Get translated messages
        String winTitle = langManager.getMessage("slots.win_title", player);
        Map<String, String> replacements = new HashMap<>();
        replacements.put("amount", formattedAmount);
        
        // Only send title if player is still online
        if (player.isOnline()) {
            // Compact title message with translations
            player.sendTitle(
                "§6✦ §a§l" + winTitle + " §6✦",  // Translated main title
                "§6+" + formattedAmount, // Simpler subtitle
                10, 40, 20
            );
        }
        
        // Chat messages with translations
        player.sendMessage("");  // Empty line for spacing
        player.sendMessage(prefix + " §a" + langManager.getMessage("slots.win_message", player, replacements));
        
        replacements.clear();
        replacements.put("symbol", symbolName);
        player.sendMessage(prefix + " §7" + langManager.getMessage("slots.win_symbol", player, replacements));
        player.sendMessage("");  // Empty line for spacing
        
        GamblingMachinePlugin.getEconomy().depositPlayer(player, winAmount);
    }

    private void handleLoss() {
        if (config.getBoolean("sounds.enabled", true)) {
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, soundVolume * 0.5f, 0.5f);
        }
        
        String formattedAmount = formatNumber(betAmount);
        
        // Get translated messages
        String loseTitle = langManager.getMessage("slots.lose_title", player);
        
        Map<String, String> replacements = new HashMap<>();
        replacements.put("amount", formattedAmount);
        
        // Only send title if player is still online
        if (player.isOnline()) {
            // Compact loss message with translations
            player.sendTitle(
                "§c§l" + loseTitle,  // Translated title
                "§7-" + formattedAmount,  // Simpler subtitle
                10, 40, 20
            );
        }
        
        // Single line chat message with translation
        player.sendMessage(prefix + " §c" + langManager.getMessage("slots.lose_message", player, replacements));
    }
    
    private String formatNumber(double amount) {
        if (amount >= 1000000) {
            return String.format("%.1fM", amount / 1000000);
        } else if (amount >= 1000) {
            return String.format("%.1fK", amount / 1000);
        } else {
            return String.format("%.0f", amount);
        }
    }
    
    private String getSymbolName(Material material) {
        String key = switch (material) {
            case DIAMOND -> "symbols.diamond";
            case GOLD_INGOT -> "symbols.gold";
            case EMERALD -> "symbols.emerald";
            case IRON_INGOT -> "symbols.iron";
            case COPPER_INGOT -> "symbols.copper";
            case COAL -> "symbols.coal";
            case REDSTONE -> "symbols.redstone";
            default -> "";
        };
        
        return langManager.getMessage(key, player);
    }
}