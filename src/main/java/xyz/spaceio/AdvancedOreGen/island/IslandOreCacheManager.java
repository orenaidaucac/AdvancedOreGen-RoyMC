package xyz.spaceio.AdvancedOreGen.island;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import org.bukkit.plugin.Plugin;
import xyz.spaceio.AdvancedOreGen.util.FoliaScheduler;

public class IslandOreCacheManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type STORAGE_TYPE = new TypeToken<Map<UUID, IslandOreCacheEntry>>() {}.getType();

    private final File cacheFile;
    private final ConcurrentHashMap<UUID, IslandOreCacheEntry> cache = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, AtomicLong> islandEpochs = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Set<UUID>> memberToIslands = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Set<UUID>> islandMembers = new ConcurrentHashMap<>();
    private final AtomicBoolean dirty = new AtomicBoolean(false);

    public IslandOreCacheManager(Plugin plugin) {
        this(plugin.getDataFolder());
    }

    public IslandOreCacheManager(File dataFolder) {
        File dataDir = new File(dataFolder, "data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        this.cacheFile = new File(dataDir, "island-cache.json");
    }

    public IslandOreCacheEntry get(UUID islandId) {
        return islandId == null ? null : this.cache.get(islandId);
    }

    public long getEpoch(UUID islandId) {
        return this.islandEpochs.computeIfAbsent(islandId, k -> new AtomicLong(0L)).get();
    }

    public long incrementEpoch(UUID islandId) {
        return this.islandEpochs.computeIfAbsent(islandId, k -> new AtomicLong(0L)).incrementAndGet();
    }

    public boolean tryCommit(UUID islandId, long expectedEpoch, IslandOreCacheEntry entry, Collection<UUID> members) {
        if (islandId == null || entry == null) {
            return false;
        }
        long currentEpoch = getEpoch(islandId);
        if (currentEpoch != expectedEpoch) {
            return false;
        }
        entry.setRefreshing(false);
        this.cache.put(islandId, entry);
        updateMemberIndex(islandId, members);
        this.dirty.set(true);
        return true;
    }

    public void updateMemberIndex(UUID islandId, Collection<UUID> members) {
        Set<UUID> oldMembers = this.islandMembers.remove(islandId);
        if (oldMembers != null) {
            for (UUID oldMember : oldMembers) {
                Set<UUID> islands = this.memberToIslands.get(oldMember);
                if (islands != null) {
                    islands.remove(islandId);
                    if (islands.isEmpty()) {
                        this.memberToIslands.remove(oldMember);
                    }
                }
            }
        }
        if (members != null && !members.isEmpty()) {
            Set<UUID> newSet = ConcurrentHashMap.newKeySet();
            newSet.addAll(members);
            this.islandMembers.put(islandId, newSet);
            for (UUID member : newSet) {
                this.memberToIslands.computeIfAbsent(member, k -> ConcurrentHashMap.newKeySet()).add(islandId);
            }
        }
    }

    public Set<UUID> getIslandsForMember(UUID memberUuid) {
        if (memberUuid == null) {
            return Set.of();
        }
        Set<UUID> set = this.memberToIslands.get(memberUuid);
        return set != null ? Set.copyOf(set) : Set.of();
    }

    public List<UUID> getAllCachedIslandIds() {
        return new ArrayList<>(this.cache.keySet());
    }

    public void removeIsland(UUID islandId) {
        if (islandId == null) {
            return;
        }
        incrementEpoch(islandId);
        this.cache.remove(islandId);
        updateMemberIndex(islandId, null);
        this.dirty.set(true);
    }

    public void markRefreshing(UUID islandId, boolean refreshing) {
        IslandOreCacheEntry entry = this.cache.get(islandId);
        if (entry != null) {
            entry.setRefreshing(refreshing);
        }
    }

    public void loadSync() {
        if (!this.cacheFile.exists()) {
            return;
        }
        try (Reader reader = new FileReader(this.cacheFile)) {
            Map<UUID, IslandOreCacheEntry> loaded = GSON.fromJson(reader, STORAGE_TYPE);
            if (loaded != null) {
                this.cache.clear();
                this.cache.putAll(loaded);
                for (IslandOreCacheEntry entry : this.cache.values()) {
                    if (entry != null && entry.getIslandId() != null) {
                        this.islandEpochs.computeIfAbsent(entry.getIslandId(), k -> new AtomicLong(0L));
                        if (entry.getMemberUuids() != null && !entry.getMemberUuids().isEmpty()) {
                            updateMemberIndex(entry.getIslandId(), entry.getMemberUuids());
                        } else if (entry.getSourceMemberUuid() != null) {
                            this.memberToIslands
                                    .computeIfAbsent(entry.getSourceMemberUuid(), k -> ConcurrentHashMap.newKeySet())
                                    .add(entry.getIslandId());
                        }
                    }
                }
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    public void saveAsync(Plugin plugin) {
        if (!this.dirty.compareAndSet(true, false)) {
            return;
        }
        Map<UUID, IslandOreCacheEntry> snapshot = new ConcurrentHashMap<>(this.cache);
        FoliaScheduler.runAsync(plugin, () -> writeSnapshot(snapshot));
    }

    public void saveSync() {
        this.dirty.set(false);
        writeSnapshot(new ConcurrentHashMap<>(this.cache));
    }

    private synchronized void writeSnapshot(Map<UUID, IslandOreCacheEntry> snapshot) {
        try {
            File parent = this.cacheFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (Writer writer = new FileWriter(this.cacheFile)) {
                GSON.toJson(snapshot, STORAGE_TYPE, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void clearAll() {
        this.cache.clear();
        this.islandEpochs.clear();
        this.memberToIslands.clear();
        this.islandMembers.clear();
        this.dirty.set(false);
    }
}
