package xyz.spaceio.AdvancedOreGen.island;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.events.IslandCreateEvent;
import com.bgsoftware.superiorskyblock.api.events.IslandDisbandEvent;
import com.bgsoftware.superiorskyblock.api.events.IslandGenerateBlockEvent;
import com.bgsoftware.superiorskyblock.api.events.IslandJoinEvent;
import com.bgsoftware.superiorskyblock.api.events.IslandKickEvent;
import com.bgsoftware.superiorskyblock.api.events.IslandLeaveEvent;
import com.bgsoftware.superiorskyblock.api.events.IslandTransferEvent;
import com.bgsoftware.superiorskyblock.api.island.Island;
import com.bgsoftware.superiorskyblock.api.wrappers.SuperiorPlayer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.luckperms.api.model.user.User;
import net.luckperms.api.query.QueryOptions;
import net.milkbowl.vault.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import xyz.spaceio.AdvancedOreGen.GeneratorConfig;
import xyz.spaceio.AdvancedOreGen.GeneratorManager;
import xyz.spaceio.AdvancedOreGen.Main;
import xyz.spaceio.AdvancedOreGen.util.FoliaScheduler;

/**
 * Manages SuperiorSkyblock2 island OreGen resolution using LuckPerms async lookups and in-memory caching.
 */
public class SuperiorSkyblockOreService implements Listener {

    private final Main plugin;
    private final IslandOreCacheManager cacheManager;
    private final Set<UUID> inFlightRefreshes = ConcurrentHashMap.newKeySet();
    private LuckPermsBridge luckPermsBridge;
    private FoliaScheduler.TaskHandle refreshTimer;
    private FoliaScheduler.TaskHandle saveTimer;

    public SuperiorSkyblockOreService(Main plugin) {
        this.plugin = plugin;
        this.cacheManager = new IslandOreCacheManager(plugin);
    }

    public void start() {
        this.cacheManager.loadSync();

        if (Bukkit.getPluginManager().isPluginEnabled("LuckPerms")) {
            try {
                this.luckPermsBridge = new LuckPermsBridge();
                this.luckPermsBridge.registerListeners(this::handleMemberPermissionChange, this::handleGroupPermissionChange);
                this.plugin.sendConsole("&aHooked into LuckPerms API for async offline island permission checks.");
            } catch (Throwable t) {
                this.luckPermsBridge = null;
                this.plugin.sendConsole("&eFailed to initialize LuckPerms bridge: " + t.getMessage());
            }
        } else {
            this.plugin.sendConsole("&eLuckPerms not found. Offline island member permissions may be limited.");
        }

        Bukkit.getPluginManager().registerEvents(this, this.plugin);

        long refreshSeconds = Math.max(5L, Main.getConfigFile().getLong("island-cache.refresh-interval-seconds", 30L));
        long saveSeconds = Math.max(30L, Main.getConfigFile().getLong("island-cache.save-interval-seconds", 300L));

        this.refreshTimer = FoliaScheduler.runAsyncTimer(this.plugin, this::runPeriodicRefresh, refreshSeconds * 20L, refreshSeconds * 20L);
        this.saveTimer = FoliaScheduler.runAsyncTimer(this.plugin, () -> this.cacheManager.saveAsync(this.plugin), saveSeconds * 20L, saveSeconds * 20L);
    }

    public void stop() {
        if (this.refreshTimer != null) {
            this.refreshTimer.cancel();
            this.refreshTimer = null;
        }
        if (this.saveTimer != null) {
            this.saveTimer.cancel();
            this.saveTimer = null;
        }
        if (this.luckPermsBridge != null) {
            this.luckPermsBridge.unregisterListeners();
            this.luckPermsBridge = null;
        }
        HandlerList.unregisterAll(this);
        this.cacheManager.saveSync();
        this.inFlightRefreshes.clear();
    }

    /**
     * Resolves the GeneratorConfig for a SuperiorSkyblock2 location strictly from in-memory cache.
     * Never blocks the calling thread or queries databases. Never uses the miner's personal level.
     */
    public GeneratorConfig resolveGenerator(Location location, Material material) {
        if (location == null || location.getWorld() == null) {
            return getDefaultGenerator(material);
        }

        Island island = null;
        try {
            island = SuperiorSkyblockAPI.getIslandAt(location);
        } catch (Throwable ignored) {
        }

        if (island == null) {
            return null;
        }

        UUID islandId = island.getUniqueId();
        IslandOreCacheEntry entry = this.cacheManager.get(islandId);
        long now = System.currentTimeMillis();

        if (entry == null) {
            triggerIslandRefresh(island, location.getWorld().getName());
            return getDefaultGenerator(material);
        }

        if (entry.isTempExpired(now)) {
            triggerIslandRefresh(island, location.getWorld().getName());
            return getDefaultGenerator(material);
        }

        GeneratorConfig resolved = findMatchingGeneratorByName(entry.getGeneratorName(), material);
        if (resolved == null) {
            triggerIslandRefresh(island, location.getWorld().getName());
            return getDefaultGenerator(material);
        }
        return resolved;
    }

    public IslandOreCacheEntry getCacheEntry(UUID islandId) {
        return this.cacheManager.get(islandId);
    }

    public void triggerIslandRefresh(Island island, String worldName) {
        if (island == null || !this.plugin.isEnabled()) {
            return;
        }
        UUID islandId = island.getUniqueId();
        if (!this.inFlightRefreshes.add(islandId)) {
            return;
        }

        this.cacheManager.markRefreshing(islandId, true);
        long expectedEpoch = this.cacheManager.getEpoch(islandId);

        Map<UUID, String> officialMembers = collectOfficialMembers(island);
        int islandLevel = 0;
        try {
            if (island.getIslandLevel() != null) {
                islandLevel = island.getIslandLevel().intValue();
            }
        } catch (Throwable ignored) {
        }

        GeneratorManager gm = Main.getGeneratorManager();
        if (gm == null || gm.list.isEmpty()) {
            this.inFlightRefreshes.remove(islandId);
            this.cacheManager.markRefreshing(islandId, false);
            return;
        }

        String afkName = gm.getAfkGenerator().map(GeneratorConfig::getName).orElse(null);
        List<GeneratorConfig> candidates = new ArrayList<>();
        for (GeneratorConfig cfg : gm.list) {
            if (afkName != null && afkName.equals(cfg.getName())) {
                continue;
            }
            candidates.add(cfg);
        }

        final int finalIslandLevel = islandLevel;
        final String targetWorld = worldName != null ? worldName : getDefaultIslandWorldName(island);

        if (this.luckPermsBridge != null) {
            List<UUID> uuids = new ArrayList<>(officialMembers.keySet());
            List<CompletableFuture<User>> futures = new ArrayList<>(uuids.size());
            for (UUID uuid : uuids) {
                futures.add(this.luckPermsBridge.loadUserAsync(uuid).exceptionally(ex -> null));
            }

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).whenComplete((v, ex) -> {
                try {
                    QueryOptions queryOptions = this.luckPermsBridge.buildQueryOptions(targetWorld);
                    int bestIndex = -1;
                    GeneratorConfig bestGen = null;
                    UUID bestMemberUuid = null;
                    String bestMemberName = null;
                    String bestPerm = null;
                    long earliestExpiry = Long.MAX_VALUE;

                    for (int i = 0; i < uuids.size(); i++) {
                        UUID memberUuid = uuids.get(i);
                        User user = futures.get(i).join();
                        if (user == null) {
                            continue;
                        }

                        long memberExpiry = this.luckPermsBridge.findEarliestExpiryMillis(user, queryOptions);
                        if (memberExpiry < earliestExpiry) {
                            earliestExpiry = memberExpiry;
                        }

                        String memberName = officialMembers.get(memberUuid);
                        if (user.getUsername() != null && !user.getUsername().isEmpty()) {
                            memberName = user.getUsername();
                        }

                        for (int gIdx = candidates.size() - 1; gIdx >= 0; gIdx--) {
                            if (gIdx <= bestIndex) {
                                break;
                            }
                            GeneratorConfig gen = candidates.get(gIdx);
                            if (finalIslandLevel < gen.getUnlock_islandLevel()) {
                                continue;
                            }
                            String perm = gen.getPermission();
                            boolean allowed = (perm == null || perm.trim().isEmpty())
                                    || this.luckPermsBridge.hasPermission(user, queryOptions, perm.trim());
                            if (allowed) {
                                bestIndex = gIdx;
                                bestGen = gen;
                                bestMemberUuid = memberUuid;
                                bestMemberName = memberName;
                                bestPerm = (perm == null || perm.trim().isEmpty()) ? "none" : perm.trim();
                                break;
                            }
                        }
                    }

                    commitRefreshResult(islandId, expectedEpoch, bestGen, bestMemberUuid, bestMemberName, bestPerm, earliestExpiry, officialMembers.keySet());
                } finally {
                    this.inFlightRefreshes.remove(islandId);
                    this.cacheManager.markRefreshing(islandId, false);
                }
            });
        } else {
            FoliaScheduler.runAsync(this.plugin, () -> {
                try {
                    int bestIndex = -1;
                    GeneratorConfig bestGen = null;
                    UUID bestMemberUuid = null;
                    String bestMemberName = null;
                    String bestPerm = null;

                    for (Map.Entry<UUID, String> entry : officialMembers.entrySet()) {
                        UUID memberUuid = entry.getKey();
                        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(memberUuid);
                        for (int gIdx = candidates.size() - 1; gIdx >= 0; gIdx--) {
                            if (gIdx <= bestIndex) {
                                break;
                            }
                            GeneratorConfig gen = candidates.get(gIdx);
                            if (finalIslandLevel < gen.getUnlock_islandLevel()) {
                                continue;
                            }
                            String perm = gen.getPermission();
                            if (hasFallbackPermission(offlinePlayer, targetWorld, perm)) {
                                bestIndex = gIdx;
                                bestGen = gen;
                                bestMemberUuid = memberUuid;
                                bestMemberName = entry.getValue();
                                bestPerm = (perm == null || perm.trim().isEmpty()) ? "none" : perm.trim();
                                break;
                            }
                        }
                    }

                    commitRefreshResult(islandId, expectedEpoch, bestGen, bestMemberUuid, bestMemberName, bestPerm, Long.MAX_VALUE, officialMembers.keySet());
                } finally {
                    this.inFlightRefreshes.remove(islandId);
                    this.cacheManager.markRefreshing(islandId, false);
                }
            });
        }
    }

    private void commitRefreshResult(
            UUID islandId,
            long expectedEpoch,
            GeneratorConfig bestGen,
            UUID bestMemberUuid,
            String bestMemberName,
            String bestPerm,
            long earliestExpiry,
            Set<UUID> memberUuids) {

        GeneratorConfig chosen = bestGen != null ? bestGen : getDefaultGenerator(null);
        if (chosen == null) {
            return;
        }

        IslandOreCacheEntry newEntry = new IslandOreCacheEntry(
                islandId,
                chosen.getName(),
                bestMemberUuid,
                bestMemberName != null ? bestMemberName : "N/A",
                bestPerm != null ? bestPerm : "default",
                System.currentTimeMillis(),
                earliestExpiry == Long.MAX_VALUE ? 0L : earliestExpiry,
                memberUuids != null ? ConcurrentHashMap.newKeySet() : Set.of(),
                false
        );
        if (memberUuids != null && !memberUuids.isEmpty()) {
            newEntry.getMemberUuids().addAll(memberUuids);
        }

        this.cacheManager.tryCommit(islandId, expectedEpoch, newEntry, memberUuids);
    }

    private boolean hasFallbackPermission(OfflinePlayer offlinePlayer, String worldName, String perm) {
        if (perm == null || perm.trim().isEmpty()) {
            return true;
        }
        String trimmed = perm.trim();
        if (offlinePlayer.isOnline()) {
            Player p = offlinePlayer.getPlayer();
            if (p != null && (p.isOp() || p.hasPermission(trimmed))) {
                return true;
            }
        }
        if (Bukkit.getPluginManager().isPluginEnabled("Vault")) {
            try {
                RegisteredServiceProvider<Permission> rsp = Bukkit.getServer().getServicesManager().getRegistration(Permission.class);
                if (rsp != null && rsp.getProvider() != null) {
                    return rsp.getProvider().playerHas(worldName, offlinePlayer, trimmed) || offlinePlayer.isOp();
                }
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private Map<UUID, String> collectOfficialMembers(Island island) {
        Map<UUID, String> members = new LinkedHashMap<>();
        try {
            SuperiorPlayer owner = island.getOwner();
            if (owner != null && owner.getUniqueId() != null) {
                members.put(owner.getUniqueId(), owner.getName());
            }
            List<SuperiorPlayer> list = island.getIslandMembers(false);
            if (list != null) {
                for (SuperiorPlayer sp : list) {
                    if (sp != null && sp.getUniqueId() != null) {
                        members.putIfAbsent(sp.getUniqueId(), sp.getName());
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return members;
    }

    private String getDefaultIslandWorldName(Island island) {
        try {
            if (SuperiorSkyblockAPI.getGrid() != null && SuperiorSkyblockAPI.getGrid().getRegisteredWorlds() != null) {
                for (World w : SuperiorSkyblockAPI.getGrid().getRegisteredWorlds()) {
                    if (w != null) {
                        return w.getName();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return !Bukkit.getWorlds().isEmpty() ? Bukkit.getWorlds().get(0).getName() : "world";
    }

    private void handleMemberPermissionChange(UUID memberUuid) {
        Set<UUID> islandIds = this.cacheManager.getIslandsForMember(memberUuid);
        if (islandIds.isEmpty()) {
            return;
        }
        for (UUID islandId : islandIds) {
            invalidateAndRefreshById(islandId);
        }
    }

    private void handleGroupPermissionChange() {
        for (UUID islandId : this.cacheManager.getAllCachedIslandIds()) {
            invalidateAndRefreshById(islandId);
        }
    }

    private void runPeriodicRefresh() {
        long now = System.currentTimeMillis();
        long refreshMs = Math.max(5L, Main.getConfigFile().getLong("island-cache.refresh-interval-seconds", 30L)) * 1000L;

        for (UUID islandId : this.cacheManager.getAllCachedIslandIds()) {
            IslandOreCacheEntry entry = this.cacheManager.get(islandId);
            if (entry == null) {
                continue;
            }
            if (entry.isTempExpired(now) || (now - entry.getUpdatedAt()) >= refreshMs) {
                invalidateAndRefreshById(islandId);
            }
        }
    }

    private void invalidateAndRefreshById(UUID islandId) {
        if (islandId == null || !this.plugin.isEnabled()) {
            return;
        }
        this.cacheManager.incrementEpoch(islandId);
        FoliaScheduler.runGlobal(this.plugin, () -> {
            try {
                Island island = SuperiorSkyblockAPI.getGrid() != null
                        ? SuperiorSkyblockAPI.getGrid().getIslandByUUID(islandId)
                        : null;
                if (island != null) {
                    triggerIslandRefresh(island, getDefaultIslandWorldName(island));
                } else {
                    this.cacheManager.removeIsland(islandId);
                }
            } catch (Throwable ignored) {
            }
        });
    }

    private void onIslandMembershipChanged(Island island) {
        if (island == null) {
            return;
        }
        UUID islandId = island.getUniqueId();
        this.cacheManager.incrementEpoch(islandId);
        triggerIslandRefresh(island, getDefaultIslandWorldName(island));
    }

    public GeneratorConfig getDefaultGenerator(Material material) {
        GeneratorManager gm = Main.getGeneratorManager();
        if (gm == null || gm.list.isEmpty()) {
            return null;
        }
        String defaultName = Main.getConfigFile().getString("island-cache.default-generator", "");
        if (defaultName != null && !defaultName.isEmpty()) {
            Optional<GeneratorConfig> opt = gm.getGeneratorByName(defaultName);
            if (opt.isPresent() && matchesMaterial(opt.get(), material, gm)) {
                return opt.get();
            }
        }
        return findMatchingGenerator(gm, material);
    }

    private GeneratorConfig findMatchingGeneratorByName(String name, Material material) {
        GeneratorManager gm = Main.getGeneratorManager();
        if (gm == null || name == null) {
            return null;
        }
        Optional<GeneratorConfig> opt = gm.getGeneratorByName(name);
        if (opt.isPresent() && matchesMaterial(opt.get(), material, gm)) {
            return opt.get();
        }
        return null;
    }

    private boolean matchesMaterial(GeneratorConfig config, Material material, GeneratorManager gm) {
        if (material == null) {
            return true;
        }
        if (material == Material.COBBLESTONE) {
            boolean any = gm.list.stream().anyMatch(GeneratorConfig::isReplaceCobblestone);
            return !any || config.isReplaceCobblestone();
        }
        if (material == Material.BASALT) {
            boolean any = gm.list.stream().anyMatch(GeneratorConfig::isReplaceBasalt);
            return !any || config.isReplaceBasalt();
        }
        return true;
    }

    private GeneratorConfig findMatchingGenerator(GeneratorManager gm, Material material) {
        Predicate<GeneratorConfig> pred = c -> matchesMaterial(c, material, gm);
        return gm.list.stream().filter(pred).findFirst().orElse(gm.list.get(0));
    }

    // --- SuperiorSkyblock2 Island Events ---

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onIslandCreate(IslandCreateEvent event) {
        onIslandMembershipChanged(event.getIsland());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onIslandJoin(IslandJoinEvent event) {
        onIslandMembershipChanged(event.getIsland());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onIslandKick(IslandKickEvent event) {
        onIslandMembershipChanged(event.getIsland());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onIslandLeave(IslandLeaveEvent event) {
        onIslandMembershipChanged(event.getIsland());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onIslandTransfer(IslandTransferEvent event) {
        onIslandMembershipChanged(event.getIsland());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onIslandDisband(IslandDisbandEvent event) {
        if (event.getIsland() != null) {
            this.cacheManager.removeIsland(event.getIsland().getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onIslandGenerateBlock(IslandGenerateBlockEvent event) {
        if (!Main.getConfigFile().getBoolean("island-cache.override-ssb-generator", true)) {
            return;
        }
        Location loc = event.getLocation();
        if (loc != null && loc.getWorld() != null && !Main.getDisabledWorlds().contains(loc.getWorld().getName())) {
            event.setCancelled(true);
        }
    }
}
