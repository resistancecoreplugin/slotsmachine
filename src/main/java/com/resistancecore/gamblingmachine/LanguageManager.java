package com.resistancecore.gamblingmachine;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LanguageManager {
    private static LanguageManager instance;
    private final GamblingMachinePlugin plugin;
    
    private final Map<String, FileConfiguration> languages = new HashMap<>();
    private final Map<UUID, String> playerLanguages = new HashMap<>();
    
    // Supported languages
    public static final String DEFAULT_LANGUAGE = "en";
    public static final String[] SUPPORTED_LANGUAGES = {
        "en",    // English
        "de",    // German
        "id",    // Indonesian
        "ja",    // Japanese
        "zh",    // Chinese
        "es",    // Spanish
        "fr",    // French
        "ru"     // Russian
    };
    
    private LanguageManager() {
        this.plugin = GamblingMachinePlugin.getInstance();
        loadLanguages();
    }
    
    public static LanguageManager getInstance() {
        if (instance == null) {
            instance = new LanguageManager();
        }
        return instance;
    }
    
    /**
     * Load all language files
     */
    private void loadLanguages() {
        for (String lang : SUPPORTED_LANGUAGES) {
            loadLanguage(lang);
        }
        
        // Load player preferences from file
        loadPlayerPreferences();
        
        plugin.getLogger().info("Loaded " + languages.size() + " languages");
    }
    
    /**
     * Load a specific language file
     */
    private void loadLanguage(String lang) {
        File langFile = new File(plugin.getDataFolder(), "lang/messages_" + lang + ".yml");
        
        // If file doesn't exist, save it from resources
        if (!langFile.exists()) {
            saveDefaultLanguage(lang);
        }
        
        // Load the language file
        if (langFile.exists()) {
            FileConfiguration langConfig = YamlConfiguration.loadConfiguration(langFile);
            languages.put(lang, langConfig);
            plugin.getLogger().info("Loaded language: " + lang);
        } else {
            plugin.getLogger().warning("Failed to load language: " + lang);
            
            // Try to load from jar if file couldn't be created
            InputStream defaultLangStream = plugin.getResource("lang/messages_" + lang + ".yml");
            if (defaultLangStream != null) {
                FileConfiguration defaultLang = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(defaultLangStream, StandardCharsets.UTF_8));
                languages.put(lang, defaultLang);
                plugin.getLogger().info("Loaded language from jar: " + lang);
            }
        }
    }
    
    /**
     * Save default language file from resources
     */
    private void saveDefaultLanguage(String lang) {
        File langFolder = new File(plugin.getDataFolder(), "lang");
        if (!langFolder.exists() && !langFolder.mkdirs()) {
            plugin.getLogger().severe("Failed to create language folder");
            return;
        }
        
        File langFile = new File(langFolder, "messages_" + lang + ".yml");
        if (!langFile.exists()) {
            plugin.saveResource("lang/messages_" + lang + ".yml", false);
        }
    }
    
    /**
     * Get message in the specified language
     */
    public String getMessage(String key, String lang) {
        FileConfiguration langConfig = languages.getOrDefault(lang, languages.get(DEFAULT_LANGUAGE));
        
        // If key doesn't exist in specified language, try default language
        if (langConfig == null || !langConfig.contains(key)) {
            langConfig = languages.get(DEFAULT_LANGUAGE);
            
            // If still not found, return the key itself
            if (langConfig == null || !langConfig.contains(key)) {
                return key;
            }
        }
        
        return langConfig.getString(key, key);
    }
    
    /**
     * Get message for a player (using their preferred language)
     */
    public String getMessage(String key, Player player) {
        String lang = getPlayerLanguage(player);
        return getMessage(key, lang);
    }
    
    /**
     * Get message with replacements
     */
    public String getMessage(String key, Player player, Map<String, String> replacements) {
        String message = getMessage(key, player);
        
        for (Map.Entry<String, String> entry : replacements.entrySet()) {
            message = message.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        
        return message;
    }
    
    /**
     * Get player's preferred language
     */
    public String getPlayerLanguage(Player player) {
        return playerLanguages.getOrDefault(player.getUniqueId(), getServerDefaultLanguage());
    }
    
    /**
     * Set player's preferred language
     */
    public void setPlayerLanguage(Player player, String lang) {
        if (!isValidLanguage(lang)) {
            lang = DEFAULT_LANGUAGE;
        }
        
        playerLanguages.put(player.getUniqueId(), lang);
        savePlayerPreferences();
    }
    
    /**
     * Check if language is supported
     */
    public boolean isValidLanguage(String lang) {
        for (String validLang : SUPPORTED_LANGUAGES) {
            if (validLang.equalsIgnoreCase(lang)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Get the server's default language from config
     */
    public String getServerDefaultLanguage() {
        String configLang = plugin.getConfig().getString("settings.default-language", DEFAULT_LANGUAGE);
        return isValidLanguage(configLang) ? configLang : DEFAULT_LANGUAGE;
    }
    
    /**
     * Get language display name
     */
    public String getLanguageDisplayName(String langCode) {
        switch (langCode.toLowerCase()) {
            case "en": return "English";
            case "de": return "Deutsch (German)";
            case "id": return "Bahasa Indonesia (Indonesian)";
            case "ja": return "日本語 (Japanese)";
            case "zh": return "中文 (Chinese)";
            case "es": return "Español (Spanish)";
            case "fr": return "Français (French)";
            case "ru": return "Русский (Russian)";
            default: return langCode;
        }
    }
    
    /**
     * Load player language preferences from file
     */
    private void loadPlayerPreferences() {
        File prefsFile = new File(plugin.getDataFolder(), "player_languages.yml");
        if (!prefsFile.exists()) {
            return;
        }
        
        FileConfiguration prefsConfig = YamlConfiguration.loadConfiguration(prefsFile);
        for (String uuidStr : prefsConfig.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                String lang = prefsConfig.getString(uuidStr);
                if (isValidLanguage(lang)) {
                    playerLanguages.put(uuid, lang);
                }
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid UUID in player_languages.yml: " + uuidStr);
            }
        }
    }
    
    /**
     * Save player language preferences to file
     */
    public void savePlayerPreferences() {
        File prefsFile = new File(plugin.getDataFolder(), "player_languages.yml");
        FileConfiguration prefsConfig = new YamlConfiguration();
        
        for (Map.Entry<UUID, String> entry : playerLanguages.entrySet()) {
            prefsConfig.set(entry.getKey().toString(), entry.getValue());
        }
        
        try {
            prefsConfig.save(prefsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save player language preferences");
            e.printStackTrace();
        }
    }
}