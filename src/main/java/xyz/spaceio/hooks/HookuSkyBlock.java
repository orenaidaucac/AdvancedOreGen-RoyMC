/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  us.talabrek.ultimateskyblock.api.uSkyBlockAPI
 */
package xyz.spaceio.hooks;

import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import us.talabrek.ultimateskyblock.api.uSkyBlockAPI;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class HookuSkyBlock
implements SkyblockAPIHook {
    private uSkyBlockAPI api = (uSkyBlockAPI)Bukkit.getPluginManager().getPlugin("uSkyBlock");

    @Override
    public int getIslandLevel(UUID uUID, String string) {
        return (int)Math.floor(this.api.getIslandLevel(Bukkit.getPlayer((UUID)uUID)));
    }

    @Override
    public Optional<UUID> getIslandOwner(Location location) {
        Optional<UUID> optional = Optional.empty();
        String string = this.api.getIslandInfo(location).getLeader();
        if (Bukkit.getPlayer((String)string) != null && Bukkit.getPlayer((String)string).getUniqueId() != null) {
            optional = Optional.of(Bukkit.getOfflinePlayer((String)string).getUniqueId());
        }
        return optional;
    }

    @Override
    public String[] getSkyBlockWorldNames() {
        this.api.getConfig().getString("options.general.worldName");
        return new String[]{this.api.getConfig().getString("options.general.worldName")};
    }

    @Override
    public void sendBlockAcknowledge(Block block) {
    }
}

