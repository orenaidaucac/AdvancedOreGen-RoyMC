/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.iridium.iridiumskyblock.api.IridiumSkyblockAPI
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.plugin.Plugin
 */
package xyz.spaceio.hooks;

import com.iridium.iridiumskyblock.api.IridiumSkyblockAPI;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.plugin.Plugin;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class HookIridiumSkyblock
implements SkyblockAPIHook {
    public HookIridiumSkyblock(Plugin plugin) {
    }

    @Override
    public int getIslandLevel(UUID uUID, String string) {
        if (IridiumSkyblockAPI.getInstance() != null) {
            return IridiumSkyblockAPI.getInstance().getUser(Bukkit.getOfflinePlayer((UUID)uUID)).getIsland().map(island -> island.getLevel()).orElse(0);
        }
        return 0;
    }

    @Override
    public Optional<UUID> getIslandOwner(Location location) {
        if (IridiumSkyblockAPI.getInstance() != null) {
            return IridiumSkyblockAPI.getInstance().getIslandViaLocation(location).flatMap(island -> island.getOwner().map(user -> user.getUuid()));
        }
        return Optional.empty();
    }

    @Override
    public String[] getSkyBlockWorldNames() {
        if (IridiumSkyblockAPI.getInstance() != null) {
            return new String[]{IridiumSkyblockAPI.getInstance().getWorld().toString(), IridiumSkyblockAPI.getInstance().getNetherWorld().toString(), IridiumSkyblockAPI.getInstance().getEndWorld().toString()};
        }
        return new String[0];
    }

    @Override
    public void sendBlockAcknowledge(Block block) {
    }
}

