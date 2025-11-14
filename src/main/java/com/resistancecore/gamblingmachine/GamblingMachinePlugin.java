package com.resistancecore.gamblingmachine;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class GamblingMachinePlugin extends JavaPlugin {
    private static Economy econ = null;
    private static GamblingMachinePlugin instance;
    private static FileConfiguration config;
    private static SlotMachineListener slotMachineListener;
    
    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        config = getConfig();
        
        if (!setupEconomy()) {
            getLogger().severe("Vault not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        
        // Initialize Language Manager (before other components)
        LanguageManager.getInstance();
        
        // Initialize Interactive Block Manager
        InteractiveBlockManager.getInstance();
        
        // Register commands and listeners
        slotMachineListener = new SlotMachineListener();
        getServer().getPluginManager().registerEvents(slotMachineListener, this);
        getServer().getPluginManager().registerEvents(new InteractiveBlockListener(), this);
        
        getCommand("slots").setExecutor(new SlotMachineCommand());
        getCommand("slotadmin").setExecutor(new SlotAdminCommand());
        getCommand("slotblock").setExecutor(new SlotBlockCommand());
        getCommand("slotlang").setExecutor(new SlotLangCommand());
        
        // Log startup
        getLogger().info("GamblingMachine has been enabled!");
        getLogger().info("Loaded " + config.getDouble("multipliers.diamond") + "x multiplier for diamond jackpot");
        getLogger().info("Loaded " + InteractiveBlockManager.getInstance().getInteractiveBlockCount() + " interactive blocks");
        getLogger().info("Default language: " + LanguageManager.getInstance().getServerDefaultLanguage());
    }
    
    @Override
    public void onDisable() {
        // Save any pending changes
        if (InteractiveBlockManager.getInstance() != null) {
            InteractiveBlockManager.getInstance().saveConfig();
        }
        
        if (LanguageManager.getInstance() != null) {
            LanguageManager.getInstance().savePlayerPreferences();
        }
        
        getLogger().info("GamblingMachine has been disabled!");
    }
    
    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        econ = rsp.getProvider();
        return true;
    }
    
    public static Economy getEconomy() {
        return econ;
    }
    
    public static GamblingMachinePlugin getInstance() {
        return instance;
    }
    
    public static FileConfiguration getPluginConfig() {
        return config;
    }
    
    public static SlotMachineListener getSlotMachineListener() {
        return slotMachineListener;
    }
    
    public void reloadPluginConfig() {
        reloadConfig();
        config = getConfig();
    }
}