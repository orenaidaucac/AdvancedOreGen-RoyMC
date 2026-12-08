package xyz.spaceio.AdvancedOreGen;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.milkbowl.vault.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.jetbrains.annotations.Nullable;
import xyz.spaceio.AdvancedOreGen.GUI.EditGui;
import xyz.spaceio.AdvancedOreGen.GeneratorCache;
import xyz.spaceio.AdvancedOreGen.GeneratorConfig;
import xyz.spaceio.AdvancedOreGen.Main;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class GeneratorManager {
    private transient SkyblockAPIHook api;
    @SerializedName(value="generators")
    public HashMap<String, GeneratorConfig> generators = new HashMap<String, GeneratorConfig>();
    @SerializedName(value="list")
    public List<GeneratorConfig> list = new ArrayList<GeneratorConfig>();
    @SerializedName(value="manuallySelectedGenerators")
    public HashMap<UUID, String> manuallySelectedGenerators = new HashMap<UUID, String>();
    public transient GeneratorCache generatorCache;

    public GeneratorManager(SkyblockAPIHook skyblockAPIHook, GeneratorCache generatorCache) {
        this.api = skyblockAPIHook;
        this.generatorCache = generatorCache;
    }

    public HashMap<String, GeneratorConfig> getGenerators() {
        return this.generators;
    }

    public Map<Integer, GeneratorConfig> getGeneratorsWithID() {
        return this.getGenerators().entrySet().stream().collect(Collectors.toMap(entry -> ((GeneratorConfig)entry.getValue()).getId(), Map.Entry::getValue)).entrySet().stream().sorted(Map.Entry.comparingByKey()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (generatorConfig, generatorConfig2) -> generatorConfig, LinkedHashMap::new));
    }

    public void setGenerators(HashMap<String, GeneratorConfig> hashMap) {
        this.generators = hashMap;
    }

    public void setAPI(SkyblockAPIHook skyblockAPIHook) {
        this.api = skyblockAPIHook;
    }

    public boolean exist(String string) {
        return this.generators.containsKey(string);
    }

    public void add(GeneratorConfig generatorConfig, boolean bl) {
        generatorConfig.setId(this.getNextId());
        if (generatorConfig.getIconItem() == null) {
            Material material = EditGui.getMaterialDisplayList().length > this.generators.size() ? EditGui.getMaterialDisplayList()[this.generators.size()] : Material.STONE;
            generatorConfig.setIconItem(material);
        }
        this.generators.put(generatorConfig.getName(), generatorConfig);
        this.sort();
        if (bl) {
            Main.saveGeneratorsToYMLOnDisk();
        }
    }

    public boolean remove(String string) {
        if (!this.generators.containsKey(string)) {
            return false;
        }
        this.generators.remove(string);
        this.sort();
        Main.saveGeneratorsToYMLOnDisk();
        return true;
    }

    public void sort() {
        if (this.list == null) {
            this.list = new ArrayList<GeneratorConfig>();
        }
        this.list.clear();
        int n = 0;
        int max = this.generators.size();
        while (this.list.size() < max && n <= 1000) {
            for (GeneratorConfig object : this.generators.values()) {
                if (object.getId() == n) {
                    this.list.add(object);
                }
            }
            ++n;
        }
        if (this.list.size() < max) {
            for (GeneratorConfig object : this.generators.values()) {
                if (!this.list.contains(object)) {
                    this.list.add(object);
                }
            }
        }
        HashMap<String, GeneratorConfig> hashMap = new HashMap<String, GeneratorConfig>();
        for (GeneratorConfig generatorConfig : this.generators.values()) {
            generatorConfig.setName(generatorConfig.getName().replaceAll(" ", "_"));
            hashMap.put(generatorConfig.getName(), generatorConfig);
        }
        this.generators = hashMap;
    }

    public int getNextId() {
        int n = 0;
        for (GeneratorConfig generatorConfig : this.generators.values()) {
            if (generatorConfig.getId() <= n) continue;
            n = generatorConfig.getId();
        }
        return n + 1;
    }

    public GeneratorConfig getGeneratorForPlayer(Player player, World world, Material material) {
        if (player == null) {
            return !this.list.isEmpty() ? this.list.get(0) : null;
        }
        return getGeneratorForPlayerOrOffline((OfflinePlayer) player, world, material);
    }

    public GeneratorConfig getGeneratorForUUID(UUID uUID, World world, Material material) {
        if (uUID == null) {
            return !this.list.isEmpty() ? this.list.get(0) : null;
        }
        Player onlinePlayer = Bukkit.getPlayer(uUID);
        if (onlinePlayer != null && onlinePlayer.isOnline()) {
            return getGeneratorForPlayerOrOffline((OfflinePlayer) onlinePlayer, world, material);
        }
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uUID);
        if (offlinePlayer != null) {
            return getGeneratorForPlayerOrOffline(offlinePlayer, world, material);
        }
        if (this.generatorCache != null && this.generatorCache.isCached(uUID)) {
            GeneratorConfig cached = this.generators.get(this.generatorCache.getGenerator(uUID));
            if (cached != null) return cached;
        }
        return !this.list.isEmpty() ? this.list.get(0) : null;
    }

    public GeneratorConfig getGeneratorForPlayerOrOffline(OfflinePlayer offlinePlayer, World world, Material material) {
        if (this.list.isEmpty()) {
            return null;
        }

        UUID uuid = offlinePlayer.getUniqueId();
        GeneratorConfig fallback = this.list.get(0);

        Predicate<GeneratorConfig> predicate;
        if (material == null) {
            predicate = config -> true;
        } else if (material == Material.COBBLESTONE) {
            boolean hasAnyCobble = this.list.stream().anyMatch(GeneratorConfig::isReplaceCobblestone);
            predicate = hasAnyCobble ? GeneratorConfig::isReplaceCobblestone : (config -> true);
        } else if (material == Material.BASALT) {
            boolean hasAnyBasalt = this.list.stream().anyMatch(GeneratorConfig::isReplaceBasalt);
            predicate = hasAnyBasalt ? GeneratorConfig::isReplaceBasalt : (config -> true);
        } else {
            predicate = config -> true;
        }

        if (this.manuallySelectedGenerators.containsKey(uuid)) {
            String selectedName = this.manuallySelectedGenerators.get(uuid);
            Optional<GeneratorConfig> selectedOpt = this.getGeneratorByName(selectedName);
            if (selectedOpt.isPresent()) {
                GeneratorConfig selected = selectedOpt.get();
                if (predicate.test(selected) && this.canUse(offlinePlayer, world, selected)) {
                    if (this.generatorCache != null) {
                        this.generatorCache.addGenerator(uuid, selected.getName());
                    }
                    return selected;
                }
            }
        }

        Optional<GeneratorConfig> bestOpt = this.list.stream()
                .filter(config -> !this.getAfkGenerator().isPresent() || !config.getName().equals(this.getAfkGenerator().get().getName()))
                .filter(predicate)
                .filter(config -> this.canUse(offlinePlayer, world, config))
                .reduce((first, second) -> second);

        GeneratorConfig result = bestOpt.orElse(fallback);
        if (this.generatorCache != null) {
            this.generatorCache.addGenerator(uuid, result.getName());
        }
        return result;
    }

    public boolean canUse(OfflinePlayer offlinePlayer, World world, GeneratorConfig generatorConfig) {
        if (generatorConfig == null) return false;
        if (generatorConfig.getPermission() == null || generatorConfig.getPermission().trim().isEmpty()) {
            return true;
        }

        int n = 0;
        if (this.api != null) {
            try {
                n = this.api.getIslandLevel(offlinePlayer.getUniqueId(), world != null ? world.getName() : "");
            } catch (Throwable ignored) {}
        }
        if (n < 0) {
            n = 0;
        }
        if (n < generatorConfig.getUnlock_islandLevel()) {
            return false;
        }

        String perm = generatorConfig.getPermission().trim();

        if (offlinePlayer.isOnline()) {
            Player onlinePlayer = offlinePlayer.getPlayer();
            if (onlinePlayer != null) {
                if (onlinePlayer.isOp() || onlinePlayer.hasPermission(perm)) {
                    return true;
                }
            }
        }

        if (Bukkit.getPluginManager().isPluginEnabled("Vault")) {
            try {
                RegisteredServiceProvider<Permission> rsp = Main.getInstance().getServer().getServicesManager().getRegistration(Permission.class);
                if (rsp != null && rsp.getProvider() != null) {
                    Permission provider = rsp.getProvider();
                    String worldName = world != null ? world.getName() : null;
                    if (provider.playerHas(worldName, offlinePlayer, perm) || offlinePlayer.isOp()) {
                        return true;
                    }
                }
            } catch (Throwable ignored) {}
        } else if (offlinePlayer.isOnline()) {
            Player onlinePlayer = offlinePlayer.getPlayer();
            if (onlinePlayer != null && (onlinePlayer.hasPermission(perm) || onlinePlayer.isOp())) {
                return true;
            }
        }

        return false;
    }

    public SkyblockAPIHook getAPI() {
        return this.api;
    }

    public void setGeneratorForPlayer(UUID uUID, String string) {
        this.manuallySelectedGenerators.put(uUID, string);
    }

    @Nullable
    public String getSelectedGenerator(UUID uUID) {
        return this.manuallySelectedGenerators.get(uUID);
    }

    public Optional<GeneratorConfig> getAfkGenerator() {
        if (Main.getConfigFile().contains("afk-generator-name")) {
            String string = Main.getConfigFile().getString("afk-generator-name");
            return this.list.stream().filter(generatorConfig -> generatorConfig.getName().equals(string)).findAny();
        }
        return Optional.empty();
    }

    public Optional<GeneratorConfig> getGeneratorByName(String string) {
        return this.list.stream().filter(generatorConfig -> generatorConfig.getName().equals(string)).findAny();
    }

    public void changeName(GeneratorConfig generatorConfig, String string) {
        this.generators.put(string, Main.getGeneratorManager().generators.remove(generatorConfig.getName()));
        generatorConfig.setName(string);
        Main.saveGeneratorsToYMLOnDisk();
    }
}
