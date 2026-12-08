/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandMap
 *  org.bukkit.command.ConsoleCommandSender
 *  org.bukkit.command.SimpleCommandMap
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.configuration.serialization.ConfigurationSerialization
 *  org.bukkit.entity.Player
 *  org.bukkit.event.HandlerList
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.PluginManager
 *  org.bukkit.plugin.SimplePluginManager
 *  org.bukkit.plugin.java.JavaPlugin
 */
package xyz.spaceio.AdvancedOreGen;

import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandMap;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.SimplePluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.spaceio.AdvancedOreGen.BlockProvider;
import xyz.spaceio.AdvancedOreGen.Command.Cmd;
import xyz.spaceio.AdvancedOreGen.Command.IssueInfo;
import xyz.spaceio.AdvancedOreGen.Command.ShowGeneratorCmd;
import xyz.spaceio.AdvancedOreGen.Command.TabCompleter;
import xyz.spaceio.AdvancedOreGen.EconomyManager;
import xyz.spaceio.AdvancedOreGen.Events;
import xyz.spaceio.AdvancedOreGen.GUI.ConfigGUI;
import xyz.spaceio.AdvancedOreGen.GUI.DisplayGeneratorGUI;
import xyz.spaceio.AdvancedOreGen.GUI.GuiFactory;
import xyz.spaceio.AdvancedOreGen.GeneratorCache;
import xyz.spaceio.AdvancedOreGen.GeneratorConfig;
import xyz.spaceio.AdvancedOreGen.GeneratorItem;
import xyz.spaceio.AdvancedOreGen.GeneratorManager;
import xyz.spaceio.AdvancedOreGen.GeneratorParser;
import xyz.spaceio.AdvancedOreGen.JSONConfig;
import xyz.spaceio.AdvancedOreGen.MinionsEvents;
import xyz.spaceio.AdvancedOreGen.Translation;
import xyz.spaceio.AdvancedOreGen.island.SuperiorSkyblockOreService;
import xyz.spaceio.AdvancedOreGen.misc.MaterialProvider;
import xyz.spaceio.AdvancedOreGen.misc.NamePlaceholder;
import xyz.spaceio.AdvancedOreGen.util.FoliaScheduler;
import xyz.spaceio.hooks.HookInfo;
import xyz.spaceio.hooks.HookSuperiorSkyblock;
import xyz.spaceio.hooks.HookVanilla;
import xyz.spaceio.hooks.SkyblockAPIHook;
import xyz.spaceio.metrics.Metrics;
import xyz.spaceio.spacegui.GUIProvider;

public class Main
extends JavaPlugin {
    private static GeneratorManager generatorManager;
    private static GuiFactory guiFactory;
    private static EconomyManager economyManager;
    private static List<String> disabledWorlds;
    private static ConsoleCommandSender clogger;
    private static ConfigGUI configGUI;
    private static Plugin plugin;
    private static HashMap<String, DisplayGeneratorGUI> displayGuis;
    private SkyblockAPIHook skyblockAPI;
    private SuperiorSkyblockOreService superiorSkyblockOreService;
    private final String PREFIX = "\u00a76[AdvancedOreGen] ";
    private static FileConfiguration cfg;
    private static Events events;
    public static BlockProvider blockProvider;
    public final File fileGeneratorCache = new File(this.getDataFolder() + "/data", "cache.json");
    static Set<String> oreGenLocs;
    static HashMap<UUID, Player> map;

    public void onEnable() {
        clogger = this.getServer().getConsoleSender();
        plugin = this;
        ConfigurationSerialization.registerClass(GeneratorItem.class, (String)"GeneratorEntry");
        try {
            this.loadConfig();
        }
        catch (Exception iOException) {
            iOException.printStackTrace();
        }
        cfg = this.getConfig();
        this.migrateConfig();
        this.loadHook();
        GUIProvider.registerPlugin((Plugin)this);
        MaterialProvider.init(this.getVersionAsInt());
        new File(this.getDataFolder() + "/data").mkdir();
        generatorManager = new GeneratorManager(this.skyblockAPI, this.loadGeneratorCache());
        guiFactory = new GuiFactory((Plugin)this);
        economyManager = new EconomyManager();
        if (cfg.getBoolean("generator-shop-enabled", false) && !economyManager.isEconomyEnabled()) {
            this.sendConsole("\u00a7cGenerator shop is enabled but Vault/Economy plugin not found! Shop features disabled.");
        }
        if (!cfg.contains("generators") && new File(this.getDataFolder().getPath() + "/GeneratorManager.json").exists()) {
            this.migrateJsonToYml();
        }
        if (cfg.contains("generators")) {
            GeneratorParser.loadGeneratorsFromYml(this, cfg, generatorManager);
        }
        this.loadTranslations();
        blockProvider = new BlockProvider(this);
        PluginManager pluginManager = Bukkit.getPluginManager();
        events = new Events(this.skyblockAPI, this, this.getConfig(), blockProvider);
        pluginManager.registerEvents((Listener)events, (Plugin)this);
        if (pluginManager.isPluginEnabled("JetsMinions")) {
            pluginManager.registerEvents((Listener)new MinionsEvents(), plugin);
        }
        Bukkit.getPluginCommand((String)"oregen").setExecutor((CommandExecutor)new Cmd(this));
        Bukkit.getPluginCommand((String)"oregen").setTabCompleter((org.bukkit.command.TabCompleter)new TabCompleter(this));
        disabledWorlds = this.getConfig().getStringList("disabled-worlds");
        configGUI = new ConfigGUI();
        pluginManager.registerEvents((Listener)configGUI, (Plugin)this);
        this.registerGeneratorCommand(cfg.getString("show-generator-command"));
        this.loadDisplayGuis();
        new IssueInfo((Plugin)this);
        IssueInfo.data.put("config", this.getConfig().saveToString());
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new NamePlaceholder(this).register();
        }
        if (this.skyblockAPI instanceof HookSuperiorSkyblock) {
            this.superiorSkyblockOreService = new SuperiorSkyblockOreService(this);
            this.superiorSkyblockOreService.start();
        }
        new Metrics((Plugin)this);
    }

    private void loadTranslations() {
        try {
            Translation.init("translations.yml", (Plugin)this);
        }
        catch (Exception iOException) {
            iOException.printStackTrace();
            this.sendConsole("\u00a7cFailed to load translations.yml!");
        }
    }

    private GeneratorCache loadGeneratorCache() {
        if (this.fileGeneratorCache.exists()) {
            Gson gson = new Gson();
            try {
                gson.fromJson((Reader)new FileReader(this.fileGeneratorCache), GeneratorCache.class);
            }
            catch (FileNotFoundException fileNotFoundException) {
                throw new RuntimeException(fileNotFoundException);
            }
        }
        return new GeneratorCache();
    }

    private void saveGeneratorCache() {
        try {
            Gson gson = new Gson();
            FileWriter fileWriter = new FileWriter(this.fileGeneratorCache);
            gson.toJson((Object)Main.generatorManager.generatorCache, (Appendable)fileWriter);
            fileWriter.flush();
            fileWriter.close();
        }
        catch (IOException iOException) {
            throw new RuntimeException(iOException);
        }
    }

    private void migrateJsonToYml() {
        this.sendConsole("\u00a7aMigrating JSON to YML...");
        JSONConfig jSONConfig = new JSONConfig(generatorManager, generatorManager.getClass(), (Plugin)this);
        if (jSONConfig.get() != null) {
            generatorManager = (GeneratorManager)jSONConfig.get();
            generatorManager.sort();
            generatorManager.setAPI(this.skyblockAPI);
        }
        GeneratorParser.saveGeneratorsToYml(cfg, generatorManager);
        this.saveConfig();
        this.sendConsole("\u00a7aDone!");
    }

    public static void saveGeneratorsToYMLOnDisk() {
        GeneratorParser.saveGeneratorsToYml(cfg, generatorManager);
        plugin.saveConfig();
    }

    public static InputStream getFile(String string) {
        return plugin.getResource(string);
    }

    public int getVersionAsInt() {
        String[] stringArray = Bukkit.getMinecraftVersion().split("\\.");
        int n = this.parse(stringArray, 0);
        int n2 = this.parse(stringArray, 1);
        int n3 = this.parse(stringArray, 2);
        if (n >= 26) {
            n = 2;
        }
        String string = n2 + "" + n3;
        if (n > 1) {
            string = n + string;
        }
        return Integer.parseInt(string);
    }

    private int parse(String[] stringArray, int n) {
        if (n >= stringArray.length) {
            return 0;
        }
        String string = stringArray[n].replaceAll("\\D.*", "");
        return string.isEmpty() ? 0 : Integer.parseInt(string);
    }

    private void loadDisplayGuis() {
        if (displayGuis == null) {
            displayGuis = new HashMap();
        }
        for (GeneratorConfig generatorConfig : Main.generatorManager.generators.values()) {
            if (displayGuis.containsKey(generatorConfig.getName())) {
                displayGuis.get(generatorConfig.getName()).updateGUI(generatorConfig);
                continue;
            }
            displayGuis.put(generatorConfig.getName(), new DisplayGeneratorGUI(generatorConfig));
        }
    }

    public void showGeneratorSettingsToPlayer(GeneratorConfig generatorConfig, Player player) {
        if (displayGuis.containsKey(generatorConfig.getName())) {
            displayGuis.get(generatorConfig.getName()).updateGUI(generatorConfig);
            Main.displayGuis.get((Object)generatorConfig.getName()).gui.show(player);
        }
    }

    public SkyblockAPIHook getHook() {
        return this.skyblockAPI;
    }

    private void loadHook() {
        Object object;
        if (cfg.getBoolean("force-vanilla-hook")) {
            this.skyblockAPI = new HookVanilla();
            this.sendConsole("\u00a7aUsing the vanilla hook! (Configured in config.yml)");
            return;
        }
        if (cfg.contains("force-hook")) {
            try {
                HookInfo forcedHook = HookInfo.valueOf(cfg.getString("force-hook"));
                this.skyblockAPI = this.createNewHookInstance(forcedHook);
                this.sendConsole(String.format("&aUsing %s as SkyBlock-Plugin, hook class: %s", forcedHook.name(), forcedHook.getHookClass().getName()));
            }
            catch (Exception exception) {
                exception.printStackTrace();
                String object2 = String.join((CharSequence)",", Arrays.stream(HookInfo.values()).map(Enum::name).toList());
                this.sendConsole(String.format("&cFailed to force hook for %s, available hooks: %s", cfg.getString("force-hook"), object2));
            }
        }
        object = null;
        for (HookInfo hookInfo : HookInfo.values()) {
            String string = hookInfo.name().replace("Legacy", "");
            if (!Bukkit.getServer().getPluginManager().isPluginEnabled(string)) continue;
            try {
                this.sendConsole(String.format("&aUsing %s as SkyBlock-Plugin, hook class: %s", string, hookInfo.getHookClass().getName()));
                this.skyblockAPI = this.createNewHookInstance(hookInfo);
                if (this.skyblockAPI != null) {
                    break;
                }
            }
            catch (Throwable reflectiveOperationException) {
                object = reflectiveOperationException;
            }
        }
        if (this.skyblockAPI == null) {
            if (object != null) {
                ((Throwable)object).printStackTrace();
            }
            this.sendConsole("\u00a7cYou are not using any supported skyblock plugin! Will use the vanilla range check hook instead.");
            this.skyblockAPI = new HookVanilla();
        }
    }

    private SkyblockAPIHook createNewHookInstance(HookInfo hookInfo) {
        try {
            Constructor<?>[] constructorArray = hookInfo.getHookClass().getDeclaredConstructors();
            if (constructorArray.length > 0) {
                Constructor<?> constructor = constructorArray[0];
                if (constructor.getParameterCount() > 0) {
                    return (SkyblockAPIHook) constructor.newInstance(this);
                }
                return (SkyblockAPIHook) constructor.newInstance();
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
        return null;
    }

    public void onDisable() {
        if (this.superiorSkyblockOreService != null) {
            this.superiorSkyblockOreService.stop();
            this.superiorSkyblockOreService = null;
        }
        FoliaScheduler.cancelAllTasks((Plugin)this);
        HandlerList.unregisterAll((Plugin)this);
        this.saveGeneratorCache();
        Main.saveGeneratorsToYMLOnDisk();
    }

    public List<World> getActiveWorlds() {
        return Arrays.stream(this.skyblockAPI.getSkyBlockWorldNames()).map(string -> Bukkit.getWorld((String)string)).collect(Collectors.toList());
    }

    public static GuiFactory getGuiFactory() {
        return guiFactory;
    }

    public static GeneratorManager getGeneratorManager() {
        return generatorManager;
    }

    public static synchronized void updateOreGenerator(Location location) {
        if (!oreGenLocs.contains(Main.locToString(location))) {
            oreGenLocs.add(Main.locToString(location));
        }
    }

    public static boolean isOreGenerator(Location location) {
        return oreGenLocs.contains(Main.locToString(location));
    }

    public static String locToString(Location location) {
        String w = location.getWorld() != null ? location.getWorld().getName() : ""; return w + "," + location.getBlockX() + "," + location.getBlockY() + "," + location.getBlockZ();
    }

    public void reload() {
        if (this.superiorSkyblockOreService != null) {
            this.superiorSkyblockOreService.stop();
            this.superiorSkyblockOreService = null;
        }
        FoliaScheduler.cancelAllTasks((Plugin)this);
        this.reloadConfig();
        cfg = this.getConfig();
        disabledWorlds = this.getConfig().getStringList("disabled-worlds");
        this.loadTranslations();
        Main.setGeneratorManager(new GeneratorManager(this.getSkyblockAPI(), this.loadGeneratorCache()));
        GeneratorParser.loadGeneratorsFromYml(this, this.getConfig(), Main.getGeneratorManager());
        if (blockProvider != null) {
            blockProvider.clear();
        }
        if (events != null) {
            HandlerList.unregisterAll((Listener)events);
        }
        events = new Events(this.skyblockAPI, this, this.getConfig(), blockProvider);
        Bukkit.getPluginManager().registerEvents((Listener)events, (Plugin)this);
        if (this.skyblockAPI instanceof HookSuperiorSkyblock) {
            this.superiorSkyblockOreService = new SuperiorSkyblockOreService(this);
            this.superiorSkyblockOreService.start();
        }
        this.loadDisplayGuis();
    }

    public void loadConfig() throws IOException {
        File file = new File("plugins/AdvancedOreGen/config.yml");
        File file2 = new File("plugins/AdvancedOreGen/");
        if (!file2.exists()) {
            file2.mkdirs();
        }
        if (!file.exists()) {
            FileOutputStream fileOutputStream = new FileOutputStream(new File(this.getDataFolder() + "/config.yml"));
            InputStream inputStream = this.getClassLoader().getResourceAsStream("config.yml");
            byte[] byArray = new byte[4096];
            int n = 0;
            while ((n = inputStream.read(byArray)) > 0) {
                fileOutputStream.write(byArray, 0, n);
            }
            fileOutputStream.close();
        }
    }

    private void migrateConfig() {
        boolean bl = false;
        if (!cfg.contains("generator-shop-enabled")) {
            cfg.set("generator-shop-enabled", (Object)false);
            bl = true;
        }
        if (!cfg.contains("water-lava-fix")) {
            cfg.set("water-lava-fix", (Object)true);
            bl = true;
        }
        if (!cfg.contains("fence-generator-enabled")) {
            cfg.set("fence-generator-enabled", (Object)false);
            bl = true;
        }
        if (!cfg.contains("allow-fast-generators")) {
            cfg.set("allow-fast-generators", (Object)false);
            bl = true;
        }
        if (!cfg.contains("enable-basalt-generator")) {
            cfg.set("enable-basalt-generator", (Object)false);
            bl = true;
        }
        if (!cfg.contains("show-generator-only-on-own-island")) {
            cfg.set("show-generator-only-on-own-island", (Object)true);
            bl = true;
        }
        if (bl) {
            this.saveConfig();
            this.sendConsole("&aConfig migrated with new options.");
        }
    }

    public SkyblockAPIHook getSkyblockAPI() {
        return this.skyblockAPI;
    }

    public SuperiorSkyblockOreService getSuperiorSkyblockOreService() {
        return this.superiorSkyblockOreService;
    }

    public void registerGeneratorCommand(String string) {
        try {
            CommandMap commandMap = null;
            try {
                commandMap = (CommandMap) Bukkit.getServer().getClass().getMethod("getCommandMap").invoke(Bukkit.getServer());
            } catch (Throwable ignored) {
                Field field = Bukkit.getServer().getClass().getDeclaredField("commandMap");
                field.setAccessible(true);
                commandMap = (CommandMap) field.get(Bukkit.getServer());
            }
            if (commandMap != null) {
                try {
                    Field knownField = SimpleCommandMap.class.getDeclaredField("knownCommands");
                    knownField.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    HashMap<String, Command> knownCommands = (HashMap<String, Command>) knownField.get(commandMap);
                    knownCommands.remove(string);
                } catch (Throwable ignored) {
                }
                ShowGeneratorCmd showGeneratorCmd = new ShowGeneratorCmd(this, string);
                commandMap.register(string, (Command) showGeneratorCmd);
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void sendConsole(String string) {
        clogger.sendMessage("\u00a76[AdvancedOreGen] " + string.replace("&", "\u00a7"));
    }

    public static List<String> getDisabledWorlds() {
        return disabledWorlds;
    }

    public static void setDisabledWorlds(List<String> list) {
        disabledWorlds = list;
    }

    public static Plugin getInstance() {
        return plugin;
    }

    public static FileConfiguration getConfigFile() {
        return cfg;
    }

    public static void setGeneratorManager(GeneratorManager generatorManager) {
        Main.generatorManager = generatorManager;
    }

    public void setSkyblockAPI(SkyblockAPIHook skyblockAPIHook) {
        this.skyblockAPI = skyblockAPIHook;
    }

    public static ConfigGUI getConfigGUI() {
        return configGUI;
    }

    public static HashMap<String, DisplayGeneratorGUI> getDisplayGuis() {
        return displayGuis;
    }

    public static Events getEvents() {
        return events;
    }

    public static EconomyManager getEconomyManager() {
        return economyManager;
    }

    public static boolean isShopEnabled() {
        return cfg.getBoolean("generator-shop-enabled", false) && economyManager != null && economyManager.isEconomyEnabled();
    }

    static {
        disabledWorlds = new ArrayList<String>();
        oreGenLocs = ConcurrentHashMap.newKeySet();
        map = new HashMap();
    }

    }
