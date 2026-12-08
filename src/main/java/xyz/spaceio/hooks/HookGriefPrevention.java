/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  me.ryanhamshire.GriefPrevention.Claim
 *  me.ryanhamshire.GriefPrevention.GriefPrevention
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.generator.WorldInfo
 */
package xyz.spaceio.hooks;

import java.util.Optional;
import java.util.UUID;
import me.ryanhamshire.GriefPrevention.Claim;
import me.ryanhamshire.GriefPrevention.GriefPrevention;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.generator.WorldInfo;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class HookGriefPrevention
implements SkyblockAPIHook {
    private GriefPrevention griefPrevention = GriefPrevention.instance;

    @Override
    public int getIslandLevel(UUID uUID, String string) {
        return 0;
    }

    @Override
    public Optional<UUID> getIslandOwner(Location location) {
        Claim claim = this.griefPrevention.dataStore.getClaimAt(location, false, null);
        if (claim != null && claim.ownerID != null) {
            return Optional.of(claim.ownerID);
        }
        return Optional.empty();
    }

    @Override
    public String[] getSkyBlockWorldNames() {
        return (String[])Bukkit.getWorlds().stream().filter(world -> this.griefPrevention.claimsEnabledForWorld(world)).map(WorldInfo::getName).toArray(String[]::new);
    }

    @Override
    public void sendBlockAcknowledge(Block block) {
    }
}

