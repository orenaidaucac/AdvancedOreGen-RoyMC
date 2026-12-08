/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  me.sedattr.skyblockapi.cache.IslandCache
 *  me.sedattr.skyblockapi.model.IIsland
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 */
package xyz.spaceio.hooks;

import java.util.Optional;
import java.util.UUID;
import me.sedattr.skyblockapi.cache.IslandCache;
import me.sedattr.skyblockapi.model.IIsland;
import org.bukkit.Location;
import org.bukkit.block.Block;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class HookDeluxeSkyblock
implements SkyblockAPIHook {
    @Override
    public int getIslandLevel(UUID uUID, String string) {
        IIsland iIsland = IslandCache.getIsland((UUID)uUID);
        if (iIsland != null) {
            return iIsland.getLevel();
        }
        return 0;
    }

    @Override
    public Optional<UUID> getIslandOwner(Location location) {
        IIsland iIsland = IslandCache.getIslandInLocation((Location)location);
        if (iIsland != null) {
            return Optional.of(iIsland.getOwnerUUID());
        }
        return Optional.empty();
    }

    @Override
    public String[] getSkyBlockWorldNames() {
        return (String[])IslandCache.getLoadedIslands().values().stream().flatMap(iIsland -> iIsland.getLocations().values().stream()).map(location -> location.getWorld().getName()).distinct().toArray(String[]::new);
    }

    @Override
    public void sendBlockAcknowledge(Block block) {
    }
}

