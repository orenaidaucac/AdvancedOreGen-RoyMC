/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  pl.islandworld.IslandWorld
 *  pl.islandworld.entity.SimpleIsland
 */
package xyz.spaceio.hooks;

import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import pl.islandworld.IslandWorld;
import pl.islandworld.entity.SimpleIsland;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class HookIslandWorld
implements SkyblockAPIHook {
    private IslandWorld api = (IslandWorld)Bukkit.getPluginManager().getPlugin("IslandWorld");

    @Override
    public int getIslandLevel(UUID uUID, String string) {
        SimpleIsland simpleIsland = this.api.getUUIDList().getOrDefault(uUID, null);
        return simpleIsland != null ? simpleIsland.getLevel() : 0;
    }

    @Override
    public Optional<UUID> getIslandOwner(Location location) {
        Optional<UUID> optional = Optional.empty();
        SimpleIsland simpleIsland = this.api.getCoordList().getOrDefault(this.api.hashMeFromLoc(location), null);
        if (simpleIsland != null) {
            optional = Optional.of(simpleIsland.getOwnerUUID());
        }
        return optional;
    }

    @Override
    public String[] getSkyBlockWorldNames() {
        return new String[]{this.api.getIslandWorld().getName()};
    }

    @Override
    public void sendBlockAcknowledge(Block block) {
    }
}

