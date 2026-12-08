/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.configuration.file.FileConfiguration
 */
package xyz.spaceio.AdvancedOreGen;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import xyz.spaceio.AdvancedOreGen.GeneratorConfig;
import xyz.spaceio.AdvancedOreGen.GeneratorItem;
import xyz.spaceio.AdvancedOreGen.GeneratorManager;
import xyz.spaceio.AdvancedOreGen.Main;

public class GeneratorParser {
    private static NumberFormat formatter = DecimalFormat.getInstance(Locale.US);

    public static void saveGeneratorsToYml(FileConfiguration fileConfiguration, GeneratorManager generatorManager) {
        fileConfiguration.set("generators", null);
        generatorManager.getGeneratorsWithID().forEach((n, generatorConfig) -> {
            String string = "generators.generator" + n;
            fileConfiguration.set(string + ".label", (Object)generatorConfig.getName());
            fileConfiguration.set(string + ".iconMaterial", (Object)generatorConfig.getIconItem().name());
            fileConfiguration.set(string + ".permission", (Object)generatorConfig.getPermission());
            fileConfiguration.set(string + ".unlock_islandLevel", (Object)generatorConfig.getUnlock_islandLevel());
            fileConfiguration.set(string + ".conditions.cobblestone", (Object)generatorConfig.isReplaceCobblestone());
            fileConfiguration.set(string + ".conditions.basalt", (Object)generatorConfig.isReplaceBasalt());
            fileConfiguration.set(string + ".price", (Object)generatorConfig.getPrice());
            fileConfiguration.set(string + ".blocks", generatorConfig.getItemList());
        });
        List<Object> list = new ArrayList();
        if (generatorManager.manuallySelectedGenerators != null) {
            list = generatorManager.manuallySelectedGenerators.entrySet().stream().map(entry -> ((UUID)entry.getKey()).toString() + ":" + (String)entry.getValue()).collect(Collectors.toList());
        }
        fileConfiguration.set("playerGenerators", list);
    }

    public static void loadGeneratorsFromYml(Main main, FileConfiguration fileConfiguration, GeneratorManager generatorManager) {
        int n = 0;
        for (String string2 : fileConfiguration.getConfigurationSection("generators").getKeys(false)) {
            double d = 0.0;
            GeneratorConfig generatorConfig = new GeneratorConfig(fileConfiguration.getString("generators." + string2 + ".label", string2), fileConfiguration.getString("generators." + string2 + ".permission"), fileConfiguration.getInt("generators." + string2 + ".unlock_islandLevel"));
            generatorConfig.setReplaceCobblestone(fileConfiguration.getBoolean("generators." + string2 + ".conditions.cobblestone", true));
            generatorConfig.setReplaceBasalt(fileConfiguration.getBoolean("generators." + string2 + ".conditions.basalt", true));
            generatorConfig.setPriceNoSave(fileConfiguration.getDouble("generators." + string2 + ".price", 0.0));
            if (fileConfiguration.contains("generators." + string2 + ".iconMaterial")) {
                generatorConfig.setIconItem(Material.valueOf((String)fileConfiguration.getString("generators." + string2 + ".iconMaterial", string2)));
            }
            List list = fileConfiguration.getList("generators." + string2 + ".blocks");
            for (Object e : list) {
                try {
                    GeneratorItem generatorItem;
                    if (e instanceof String) {
                        generatorItem = new GeneratorItem((String)e);
                        generatorConfig.getItemList().add(generatorItem);
                        continue;
                    }
                    generatorItem = (GeneratorItem)e;
                    generatorConfig.getItemList().add(generatorItem);
                }
                catch (Exception exception) {
                    exception.printStackTrace();
                    main.sendConsole(String.format("&cConfig error: Could not read block entry &a\"%s\" &cfor generator &a%s&c. Please check you config.yml", list.toString(), string2));
                }
            }
            generatorManager.add(generatorConfig, false);
            ++n;
        }
        Map<UUID, String> map = fileConfiguration.getStringList("playerGenerators").stream().collect(Collectors.toMap(string -> UUID.fromString(string.split(":")[0]), string -> string.split(":")[1]));
        generatorManager.manuallySelectedGenerators = new HashMap(map);
        generatorManager.sort();
    }
}

