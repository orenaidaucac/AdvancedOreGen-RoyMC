/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  me.clip.placeholderapi.expansion.PlaceholderExpansion
 *  org.bukkit.entity.Player
 */
package xyz.spaceio.AdvancedOreGen.misc;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import xyz.spaceio.AdvancedOreGen.GeneratorConfig;
import xyz.spaceio.AdvancedOreGen.Main;

public class NamePlaceholder
extends PlaceholderExpansion {
    Main aog;

    public NamePlaceholder(Main main) {
        this.aog = main;
    }

    public boolean persist() {
        return true;
    }

    public String getIdentifier() {
        return "oregen";
    }

    public String getAuthor() {
        return "Linus122";
    }

    public String getVersion() {
        return this.aog.getDescription().getVersion();
    }

    public String onPlaceholderRequest(Player player, String string) {
        if (!string.startsWith("generator.")) {
            return null;
        }
        NamePlaceholder namePlaceholder = this;
        GeneratorConfig generatorConfig = namePlaceholder.aog.getGeneratorManager().getGeneratorForUUID(player.getUniqueId(), player.getWorld(), null);
        switch (string.split("\\.")[1]) {
            case "label": 
            case "name": {
                return generatorConfig.getName();
            }
            case "level": {
                return String.valueOf(generatorConfig.getUnlock_islandLevel());
            }
            case "permission": {
                return generatorConfig.getPermission();
            }
        }
        return null;
    }
}

