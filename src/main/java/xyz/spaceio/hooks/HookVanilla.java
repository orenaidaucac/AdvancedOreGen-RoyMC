/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Player
 */
package xyz.spaceio.hooks;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class HookVanilla
implements SkyblockAPIHook {
    @Override
    public int getIslandLevel(UUID uUID, String string) {
        return 0;
    }

    @Override
    public Optional<UUID> getIslandOwner(Location location) {
        Optional<UUID> optional = Optional.empty();
        List list = location.getWorld().getPlayers().stream().sorted(Comparator.comparingDouble(player -> player.getLocation().distance(location))).collect(Collectors.toList());
        if (list.size() > 0) {
            optional = Optional.of(((Player)list.get(0)).getUniqueId());
        }
        return optional;
    }

    @Override
    public String[] getSkyBlockWorldNames() {
        return (String[])Bukkit.getWorlds().stream().map(world -> world.getName()).toArray(String[]::new);
    }

    @Override
    public void sendBlockAcknowledge(Block block) {
    }
}

