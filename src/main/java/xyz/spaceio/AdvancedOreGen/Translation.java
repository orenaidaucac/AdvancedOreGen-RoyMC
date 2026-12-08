/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.plugin.Plugin
 */
package xyz.spaceio.AdvancedOreGen;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import xyz.spaceio.AdvancedOreGen.Main;

public class Translation {
    private static FileConfiguration translationFile;
    private static File translationFileHandle;

    public static void init(String string, Plugin plugin) throws IOException {
        translationFileHandle = new File("plugins/AdvancedOreGen/" + string);
        File file = new File("plugins/AdvancedOreGen/");
        if (!file.exists()) {
            file.mkdirs();
        }
        if (!translationFileHandle.exists()) {
            FileOutputStream fileOutputStream = new FileOutputStream(new File(plugin.getDataFolder() + "/" + string));
            InputStream inputStream = Main.class.getClassLoader().getResourceAsStream(string);
            byte[] byArray = new byte[4096];
            int n = 0;
            while ((n = inputStream.read(byArray)) > 0) {
                fileOutputStream.write(byArray, 0, n);
            }
            fileOutputStream.close();
        }
        translationFile = YamlConfiguration.loadConfiguration((File)translationFileHandle);
        Translation.migrateTranslations();
    }

    private static void migrateTranslations() {
        boolean bl = false;
        if (!translationFile.contains("generator_gui.generator_item.lore_price")) {
            translationFile.set("generator_gui.generator_item.lore_price", (Object)"&6Price: &e%s");
            bl = true;
        }
        if (!translationFile.contains("generator_gui.generator_item.lore_click_to_buy")) {
            translationFile.set("generator_gui.generator_item.lore_click_to_buy", (Object)"&7Click to purchase!");
            bl = true;
        }
        if (!translationFile.contains("generator_gui.action.purchase_success")) {
            translationFile.set("generator_gui.action.purchase_success", (Object)"&aSuccessfully purchased %s for %s!");
            bl = true;
        }
        if (!translationFile.contains("generator_gui.action.insufficient_funds")) {
            translationFile.set("generator_gui.action.insufficient_funds", (Object)"&cInsufficient funds! Need %s, have %s.");
            bl = true;
        }
        if (!translationFile.contains("generator_gui.action.insufficient_island_level")) {
            translationFile.set("generator_gui.action.insufficient_island_level", (Object)"&cYou need island level %d first!");
            bl = true;
        }
        if (!translationFile.contains("generator_gui.action.purchase_error")) {
            translationFile.set("generator_gui.action.purchase_error", (Object)"&cPurchase failed. Contact an admin.");
            bl = true;
        }
        String[][] adminDefaults = new String[][]{
            {"admin.no_perms", "&cYou do not have permission! (&a%s&c)"},
            {"admin.island_info_not_ssb", "&cSuperiorSkyblock2 hook is not active!"},
            {"admin.island_info_not_found", "&cNo SuperiorSkyblock2 island found at this location or for player &e%s&c!"},
            {"admin.island_info_header", "&6&l=== AdvancedOreGen Island Info ==="},
            {"admin.island_info_uuid", "&7Island UUID: &f%s"},
            {"admin.island_info_owner", "&7Owner: &e%s"},
            {"admin.island_info_generator", "&7Active Generator: &a%s"},
            {"admin.island_info_source_member", "&7Source Member: &b%s &7(&f%s&7)"},
            {"admin.island_info_permission", "&7Matched Permission: &e%s"},
            {"admin.island_info_updated", "&7Last Updated: &f%s"},
            {"admin.island_info_expiry", "&7Earliest Temp Expiry: &d%s"},
            {"admin.island_info_expiry_none", "None"},
            {"admin.island_info_status_refreshing", "&7Cache Status: &eRefreshing asynchronously..."},
            {"admin.island_info_status_ready", "&7Cache Status: &aUp to date"}
        };
        for (String[] pair : adminDefaults) {
            if (!translationFile.contains(pair[0])) {
                translationFile.set(pair[0], (Object)pair[1]);
                bl = true;
            }
        }
        if (bl) {
            try {
                translationFile.save(translationFileHandle);
            }
            catch (IOException iOException) {
                iOException.printStackTrace();
            }
        }
    }

    public static String get(String string) {
        if (translationFile.contains(string)) {
            return translationFile.getString(string).replace("&", "\u00a7");
        }
        return "string not configured in translation! " + string;
    }

    public static String get(String string, Object ... objectArray) {
        String string2 = Translation.get(string);
        return String.format(string2, objectArray);
    }

    public static Optional<String> getOpt(String string) {
        if (translationFile.contains(string)) {
            String string2 = translationFile.getString(string);
            if (string2.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(string2.replace("&", "\u00a7"));
        }
        return Optional.empty();
    }

    public static Optional<String> getOpt(String string2, Object ... objectArray) {
        Optional<String> optional = Translation.getOpt(string2);
        return optional.map(string -> String.format(string, objectArray));
    }
}

