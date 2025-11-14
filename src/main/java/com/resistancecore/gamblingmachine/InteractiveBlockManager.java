package com.resistancecore.gamblingmachine;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class InteractiveBlockManager {
    private static InteractiveBlockManager instance;
    private final File configFile;
    private FileConfiguration config;
    
    // Map to store interactive blocks: key is UUID, value is InteractiveBlock object
    private final Map<UUID, InteractiveBlock> interactiveBlocks = new HashMap<>();
    
    private InteractiveBlockManager() {
        configFile = new File(GamblingMachinePlugin.getInstance().getDataFolder(), "interactive_blocks.yml");
        loadConfig();
    }
    
    public static InteractiveBlockManager getInstance() {
        if (instance == null) {
            instance = new InteractiveBlockManager();
        }
        return instance;
    }
    
    private void loadConfig() {
        if (!configFile.exists()) {
            try {
                configFile.createNewFile();
            } catch (IOException e) {
                GamblingMachinePlugin.getInstance().getLogger().severe("Could not create interactive_blocks.yml");
                e.printStackTrace();
            }
        }
        
        config = YamlConfiguration.loadConfiguration(configFile);
        loadInteractiveBlocks();
    }
    
    private void loadInteractiveBlocks() {
        interactiveBlocks.clear();
        
        ConfigurationSection blocksSection = config.getConfigurationSection("interactive-blocks");
        if (blocksSection == null) {
            return;
        }
        
        for (String key : blocksSection.getKeys(false)) {
            ConfigurationSection blockSection = blocksSection.getConfigurationSection(key);
            if (blockSection == null) continue;
            
            UUID uuid = UUID.fromString(key);
            String worldName = blockSection.getString("world");
            int x = blockSection.getInt("x");
            int y = blockSection.getInt("y");
            int z = blockSection.getInt("z");
            double betAmount = blockSection.getDouble("bet-amount");
            
            World world = Bukkit.getWorld(worldName);
            if (world == null) continue;
            
            Location location = new Location(world, x, y, z);
            InteractiveBlock block = new InteractiveBlock(uuid, location, betAmount);
            interactiveBlocks.put(uuid, block);
        }
        
        GamblingMachinePlugin.getInstance().getLogger().info("Loaded " + interactiveBlocks.size() + " interactive blocks");
    }
    
    public void saveConfig() {
        if (config == null) {
            return;
        }
        
        // Clear existing blocks section
        config.set("interactive-blocks", null);
        
        // Save all blocks
        for (Map.Entry<UUID, InteractiveBlock> entry : interactiveBlocks.entrySet()) {
            InteractiveBlock block = entry.getValue();
            String path = "interactive-blocks." + entry.getKey();
            
            config.set(path + ".world", block.getLocation().getWorld().getName());
            config.set(path + ".x", block.getLocation().getBlockX());
            config.set(path + ".y", block.getLocation().getBlockY());
            config.set(path + ".z", block.getLocation().getBlockZ());
            config.set(path + ".bet-amount", block.getBetAmount());
        }
        
        try {
            config.save(configFile);
        } catch (IOException e) {
            GamblingMachinePlugin.getInstance().getLogger().severe("Could not save interactive_blocks.yml");
            e.printStackTrace();
        }
    }
    
    public InteractiveBlock getInteractiveBlock(Location location) {
        for (InteractiveBlock block : interactiveBlocks.values()) {
            if (isSameBlock(block.getLocation(), location)) {
                return block;
            }
        }
        return null;
    }
    
    private boolean isSameBlock(Location loc1, Location loc2) {
        return loc1.getWorld().equals(loc2.getWorld()) &&
               loc1.getBlockX() == loc2.getBlockX() &&
               loc1.getBlockY() == loc2.getBlockY() &&
               loc1.getBlockZ() == loc2.getBlockZ();
    }
    
    public void registerBlock(Location location, double betAmount) {
        // Check if block already exists
        if (getInteractiveBlock(location) != null) {
            return;
        }
        
        UUID uuid = UUID.randomUUID();
        InteractiveBlock block = new InteractiveBlock(uuid, location, betAmount);
        interactiveBlocks.put(uuid, block);
        saveConfig();
    }
    
    public boolean unregisterBlock(Location location) {
        InteractiveBlock block = getInteractiveBlock(location);
        if (block == null) {
            return false;
        }
        
        interactiveBlocks.remove(block.getUuid());
        saveConfig();
        return true;
    }
    
    public int getInteractiveBlockCount() {
        return interactiveBlocks.size();
    }
    
    public static class InteractiveBlock {
        private final UUID uuid;
        private final Location location;
        private final double betAmount;
        
        public InteractiveBlock(UUID uuid, Location location, double betAmount) {
            this.uuid = uuid;
            this.location = location;
            this.betAmount = betAmount;
        }
        
        public UUID getUuid() {
            return uuid;
        }
        
        public Location getLocation() {
            return location;
        }
        
        public double getBetAmount() {
            return betAmount;
        }
    }
}