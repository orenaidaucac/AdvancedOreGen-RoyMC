/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.cache.CacheBuilder
 *  com.google.common.cache.CacheLoader
 *  com.google.common.cache.LoadingCache
 *  com.google.common.collect.Maps
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 */
package xyz.spaceio.hooks;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class SkyblockAPICached {
    private SkyblockAPIHook hook;
    LoadingCache<Map.Entry<UUID, String>, Integer> cachedIslandLevel = CacheBuilder.newBuilder().maximumSize(1000L).expireAfterWrite(10L, TimeUnit.SECONDS).build((CacheLoader)new CacheLoader<Map.Entry<UUID, String>, Integer>(){

        public Integer load(Map.Entry<UUID, String> entry) {
            return SkyblockAPICached.this.hook.getIslandLevel(entry.getKey(), entry.getValue());
        }
    });
    LoadingCache<Location, Optional<UUID>> cachedIslandOwner = CacheBuilder.newBuilder().maximumSize(1000L).expireAfterWrite(100L, TimeUnit.SECONDS).build((CacheLoader)new CacheLoader<Location, Optional<UUID>>(){

        public Optional<UUID> load(Location location) {
            return SkyblockAPICached.this.hook.getIslandOwner(location);
        }
    });

    public SkyblockAPICached(SkyblockAPIHook skyblockAPIHook) {
        this.hook = skyblockAPIHook;
    }

    public int getIslandLevel(UUID uUID, String string) {
        Map.Entry entry = Maps.immutableEntry((Object)uUID, (Object)string);
        try {
            return (Integer)this.cachedIslandLevel.get((Object)entry);
        }
        catch (ExecutionException executionException) {
            executionException.printStackTrace();
            return 0;
        }
    }

    public Optional<UUID> getIslandOwner(Location location) {
        try {
            return (Optional)this.cachedIslandOwner.get((Object)location);
        }
        catch (ExecutionException executionException) {
            executionException.printStackTrace();
            return null;
        }
    }

    public String[] getSkyBlockWorldNames() {
        return this.hook.getSkyBlockWorldNames();
    }

    public void sendBlockAcknowledge(Block block) {
        this.hook.sendBlockAcknowledge(block);
    }
}

