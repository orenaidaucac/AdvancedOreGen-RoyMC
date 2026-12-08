/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  xyz.spaceio.skyblock.SpaceSkyblock
 *  xyz.spaceio.skyblock.islands.Island
 */
package xyz.spaceio.hooks;

import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import xyz.spaceio.hooks.SkyblockAPIHook;
import xyz.spaceio.skyblock.SpaceSkyblock;
import xyz.spaceio.skyblock.islands.Island;

public class HookSpaceSkyblock
implements SkyblockAPIHook {
    private SpaceSkyblock api = (SpaceSkyblock)Bukkit.getPluginManager().getPlugin("SpaceSkyblock");

    @Override
    public int getIslandLevel(UUID uUID, String string) {
        Optional optional = this.api.getIslandManager().getIslandOf(uUID, string);
        if (optional.isPresent()) {
            return ((Island)optional.get()).getLevel();
        }
        return 0;
    }

    @Override
    public Optional<UUID> getIslandOwner(Location location) {
        Optional optional = this.api.getIslandManager().getIslandByLocation(location);
        Optional<UUID> optional2 = Optional.empty();
        if (optional.isPresent() && ((Island)optional.get()).getOwner() != null) {
            optional2 = Optional.of(((Island)optional.get()).getOwner());
        }
        return optional2;
    }

    @Override
    public String[] getSkyBlockWorldNames() {
        return (String[])this.api.getIslandManager().getSkyWorlds().stream().toArray(String[]::new);
    }

    @Override
    public void sendBlockAcknowledge(Block block) {
    }
}

