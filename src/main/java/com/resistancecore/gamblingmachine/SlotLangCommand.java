package com.resistancecore.gamblingmachine;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SlotLangCommand implements CommandExecutor, TabCompleter {
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cOnly players can use this command!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!player.hasPermission("gamblingmachine.use")) {
            player.sendMessage("§cYou don't have permission to use this command!");
            return true;
        }
        
        LanguageManager langManager = LanguageManager.getInstance();
        
        if (args.length < 1) {
            // Show current language and list available languages
            String currentLang = langManager.getPlayerLanguage(player);
            String currentLangName = langManager.getLanguageDisplayName(currentLang);
            
            player.sendMessage("§6" + langManager.getMessage("language.current", player)
                    .replace("{language}", currentLangName));
            
            player.sendMessage("§6" + langManager.getMessage("language.list", player));
            
            for (String lang : LanguageManager.SUPPORTED_LANGUAGES) {
                String langName = langManager.getLanguageDisplayName(lang);
                String selected = lang.equalsIgnoreCase(currentLang) ? " §a✓" : "";
                player.sendMessage("§7- §e" + lang + " §7- §f" + langName + selected);
            }
            
            player.sendMessage("§7" + langManager.getMessage("language.usage", player));
            return true;
        }
        
        String newLang = args[0].toLowerCase();
        
        if (!langManager.isValidLanguage(newLang)) {
            player.sendMessage("§cInvalid language! Use one of: " + 
                    String.join(", ", LanguageManager.SUPPORTED_LANGUAGES));
            return true;
        }
        
        // Set the new language
        langManager.setPlayerLanguage(player, newLang);
        
        // Get the message in the NEW language
        String message = langManager.getMessage("language.changed", player);
        player.sendMessage("§a" + message);
        
        return true;
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String partial = args[0].toLowerCase();
            return Arrays.stream(LanguageManager.SUPPORTED_LANGUAGES)
                    .filter(lang -> lang.startsWith(partial))
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}