/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.craftaro.skyblock.SkyBlock
 *  com.craftaro.skyblock.island.Island
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.block.Block
 */
package xyz.spaceio.hooks;

import com.craftaro.skyblock.SkyBlock;
import com.craftaro.skyblock.island.Island;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class HookFabledSkyblock
implements SkyblockAPIHook {
    private SkyBlock api = (SkyBlock)Bukkit.getPluginManager().getPlugin("FabledSkyBlock");

    @Override
    public int getIslandLevel(UUID uUID, String string) {
        Island island;
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer((UUID)uUID);
        if (this.api.getIslandManager() != null && this.api.getIslandManager().getIsland(offlinePlayer) != null && (island = this.api.getIslandManager().getIsland(offlinePlayer)).getLevel() != null) {
            return (int)island.getLevel().getLevel();
        }
        return 0;
    }

    @Override
    public Optional<UUID> getIslandOwner(Location location) {
        Optional<UUID> optional = Optional.empty();
        if (this.api.getIslandManager() != null && this.api.getIslandManager().getIslandAtLocation(location) != null && this.api.getIslandManager().getIslandAtLocation(location).getOwnerUUID() != null) {
            optional = Optional.of(this.api.getIslandManager().getIslandAtLocation(location).getOwnerUUID());
        }
        return optional;
    }

    @Override
    public String[] getSkyBlockWorldNames() {
        if (this.api.getWorldManager() != null) {
            return (String[])Bukkit.getWorlds().stream().filter(world -> this.api.getWorldManager().isIslandWorld(world)).map(world -> world.getName()).toArray(String[]::new);
        }
        return null;
    }

    @Override
    public void sendBlockAcknowledge(Block block) {
        if (block != null && this.api.getIslandManager().getIslandAtLocation(block.getLocation()) != null) {
            this.api.getLevellingManager().updateLevel(this.api.getIslandManager().getIslandAtLocation(block.getLocation()), block.getLocation());
        }
    }
}

