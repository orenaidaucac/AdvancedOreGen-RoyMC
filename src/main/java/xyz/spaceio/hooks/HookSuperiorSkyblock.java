package xyz.spaceio.hooks;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.island.Island;
import com.bgsoftware.superiorskyblock.api.world.Dimension;
import com.bgsoftware.superiorskyblock.api.wrappers.SuperiorPlayer;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class HookSuperiorSkyblock implements SkyblockAPIHook {

    public HookSuperiorSkyblock(Plugin plugin) {
        Plugin ssb = Bukkit.getPluginManager().getPlugin("SuperiorSkyblock2");
        if (ssb != null) {
            for (RegisteredListener registeredListener : HandlerList.getRegisteredListeners(ssb)) {
                try {
                    Listener listener = registeredListener.getListener();
                    String className = listener.getClass().getName();
                    if (className.contains("GeneratorsListener") || className.contains("GeneratorListener")) {
                        HandlerList.unregisterAll(listener);
                        plugin.getLogger().info(String.format("Unregistered inbuilt-generator listener from SuperiorSkyblock2: %s", className));
                    }
                } catch (Throwable t) {
                    plugin.getLogger().warning("Error while unregistering SuperiorSkyblock2 inbuilt-generator: " + t.getMessage());
                }
            }
        }
    }

    @Override
    public int getIslandLevel(UUID uUID, String string) {
        try {
            SuperiorPlayer sPlayer = SuperiorSkyblockAPI.getPlayer(uUID);
            if (sPlayer == null) return 0;
            Island island = sPlayer.getIsland();
            if (island == null) return 0;
            Object levelObj = island.getIslandLevel();
            if (levelObj instanceof BigDecimal) {
                return ((BigDecimal) levelObj).intValue();
            } else if (levelObj instanceof BigInteger) {
                return ((BigInteger) levelObj).intValue();
            } else if (levelObj instanceof Number) {
                return ((Number) levelObj).intValue();
            }
        } catch (Throwable ignored) {}
        return 0;
    }

    @Override
    public Optional<UUID> getIslandOwner(Location location) {
        try {
            Island island = SuperiorSkyblockAPI.getIslandAt(location);
            if (island != null && island.getOwner() != null) {
                return Optional.of(island.getOwner().getUniqueId());
            }
        } catch (Throwable ignored) {}
        return Optional.empty();
    }

    public boolean isPlayerOnOwnIslandOrMember(Location location, UUID uuid) {
        try {
            Island island = SuperiorSkyblockAPI.getIslandAt(location);
            if (island != null) {
                SuperiorPlayer sPlayer = SuperiorSkyblockAPI.getPlayer(uuid);
                if (sPlayer != null) {
                    if (island.getOwner() != null && island.getOwner().getUniqueId().equals(uuid)) {
                        return true;
                    }
                    if (island.isMember(sPlayer)) {
                        return true;
                    }
                    if (island.getCoopPlayers() != null && island.getCoopPlayers().contains(sPlayer)) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    @Override
    public String[] getSkyBlockWorldNames() {
        List<String> worldNames = new ArrayList<>();
        try {
            if (SuperiorSkyblockAPI.getGrid() != null && SuperiorSkyblockAPI.getGrid().getRegisteredWorlds() != null) {
                for (World world : SuperiorSkyblockAPI.getGrid().getRegisteredWorlds()) {
                    if (world != null && !worldNames.contains(world.getName())) {
                        worldNames.add(world.getName());
                    }
                }
            }
        } catch (Throwable ignored) {}

        try {
            Island spawnIsland = SuperiorSkyblockAPI.getSpawnIsland();
            if (spawnIsland != null) {
                boolean found = false;
                try {
                    Method m = spawnIsland.getClass().getMethod("getVisitorsLocation");
                    Location loc = (Location) m.invoke(spawnIsland);
                    if (loc != null && loc.getWorld() != null && !worldNames.contains(loc.getWorld().getName())) {
                        worldNames.add(loc.getWorld().getName());
                        found = true;
                    }
                } catch (Throwable ignored) {}

                if (!found) {
                    try {
                        for (Dimension dim : Dimension.values()) {
                            Location loc = spawnIsland.getVisitorsLocation(dim);
                            if (loc != null && loc.getWorld() != null && !worldNames.contains(loc.getWorld().getName())) {
                                worldNames.add(loc.getWorld().getName());
                            }
                        }
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}

        if (worldNames.isEmpty()) {
            for (World w : Bukkit.getWorlds()) {
                worldNames.add(w.getName());
            }
        }
        return worldNames.toArray(new String[0]);
    }

    @Override
    public void sendBlockAcknowledge(Block block) {
        if (block == null) return;
        try {
            Island island = SuperiorSkyblockAPI.getIslandAt(block.getLocation());
            if (island != null) {
                island.handleBlockPlace(block);
            }
        } catch (Throwable ignored) {}
    }
}
