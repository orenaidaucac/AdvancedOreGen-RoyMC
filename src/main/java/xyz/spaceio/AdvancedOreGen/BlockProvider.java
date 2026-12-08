package xyz.spaceio.AdvancedOreGen;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import xyz.spaceio.AdvancedOreGen.GeneratorConfig;
import xyz.spaceio.AdvancedOreGen.GeneratorItem;
import xyz.spaceio.AdvancedOreGen.GeneratorManager;
import xyz.spaceio.AdvancedOreGen.Main;
import xyz.spaceio.hooks.HookSuperiorSkyblock;

public class BlockProvider {
    private final transient Main main;
    private final ConcurrentHashMap<Location, GeneratorItem> preProcessed = new ConcurrentHashMap<Location, GeneratorItem>();

    public BlockProvider(Main main) {
        this.main = main;
    }

    public GeneratorItem getPreProcessed(Location location) {
        if (location != null && this.preProcessed.containsKey(location)) {
            return this.preProcessed.get(location);
        }
        return null;
    }

    public void addPreProcessed(Location location, GeneratorItem generatorItem) {
        if (location != null && generatorItem != null) {
            this.preProcessed.put(location, generatorItem);
        }
    }

    @Nullable
    public GeneratorItem resolveBlock(@NotNull Location location, @NotNull Material material, @Nullable Player miner) {
        if (location.getWorld() != null && Main.getDisabledWorlds().contains(location.getWorld().getName())) {
            return null;
        }

        GeneratorManager gm = Main.getGeneratorManager();
        if (gm == null || gm.list.isEmpty()) {
            return null;
        }

        if (this.main.getSuperiorSkyblockOreService() != null) {
            GeneratorConfig ssbConfig = this.main.getSuperiorSkyblockOreService().resolveGenerator(location, material);
            if (ssbConfig != null) {
                GeneratorItem item = ssbConfig.getRandom();
                if (item != null && Material.getMaterial(item.getName()) != null) {
                    return item;
                }
                return new GeneratorItem("COBBLESTONE", (byte) 0, 0.0);
            }
        }

        GeneratorConfig bestConfig = null;

        if (miner != null && miner.isOnline()) {
            bestConfig = gm.getGeneratorForPlayer(miner, location.getWorld(), material);
        }

        if (bestConfig == null || bestConfig.getId() <= 1) {
            Player nearest = findNearestPlayer(location, 7.0);
            if (nearest != null) {
                GeneratorConfig nearConfig = gm.getGeneratorForPlayer(nearest, location.getWorld(), material);
                if (nearConfig != null && (bestConfig == null || nearConfig.getId() > bestConfig.getId())) {
                    bestConfig = nearConfig;
                }
            }
        }

        if (this.main.getSkyblockAPI() != null) {
            try {
                Optional<UUID> ownerOpt = this.main.getSkyblockAPI().getIslandOwner(location);
                if (ownerOpt.isPresent()) {
                    GeneratorConfig ownerConfig = gm.getGeneratorForUUID(ownerOpt.get(), location.getWorld(), material);
                    if (ownerConfig != null && (bestConfig == null || ownerConfig.getId() > bestConfig.getId())) {
                        bestConfig = ownerConfig;
                    }
                }
            } catch (Throwable ignored) {}
        }

        if (bestConfig == null) {
            bestConfig = getDefaultItem();
        }

        if (bestConfig != null) {
            GeneratorItem item = bestConfig.getRandom();
            if (item != null && Material.getMaterial(item.getName()) != null) {
                return item;
            }
        }

        return new GeneratorItem("COBBLESTONE", (byte) 0, 0.0);
    }

    private Player findNearestPlayer(Location location, double maxDistance) {
        if (location.getWorld() == null) return null;
        double maxDistSq = maxDistance * maxDistance;
        Player nearest = null;
        double nearestDistSq = Double.MAX_VALUE;
        for (Player p : location.getWorld().getPlayers()) {
            if (p != null && p.isOnline()) {
                double distSq = p.getLocation().distanceSquared(location);
                if (distSq <= maxDistSq && distSq < nearestDistSq) {
                    nearest = p;
                    nearestDistSq = distSq;
                }
            }
        }
        return nearest;
    }

    @Nullable
    public GeneratorItem processNext(@NotNull Location location, @NotNull Material material) {
        return resolveBlock(location, material, null);
    }

    public GeneratorConfig getDefaultItem() {
        if (Main.getGeneratorManager() == null || Main.getGeneratorManager().list.isEmpty()) {
            return null;
        }
        return Main.getGeneratorManager().list.get(0);
    }

    public void clear() {
        this.preProcessed.clear();
    }

    public ConcurrentHashMap<Location, GeneratorItem> getPreProcessed() {
        return this.preProcessed;
    }
}
