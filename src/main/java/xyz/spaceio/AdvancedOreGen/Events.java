package xyz.spaceio.AdvancedOreGen;

import dev.lone.itemsadder.api.CustomBlock;
import dev.lone.itemsadder.api.ItemsAdder;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.Levelled;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.event.block.BlockFromToEvent;
import xyz.spaceio.AdvancedOreGen.BlockProvider;
import xyz.spaceio.AdvancedOreGen.GeneratorConfig;
import xyz.spaceio.AdvancedOreGen.GeneratorItem;
import xyz.spaceio.AdvancedOreGen.Main;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class Events implements Listener {
    public static class MinerRecord {
        private final UUID uuid;
        private final long time;

        public MinerRecord(UUID uuid, long time) {
            this.uuid = uuid;
            this.time = time;
        }

        public UUID getUuid() {
            return this.uuid;
        }

        public long getTime() {
            return this.time;
        }
    }

    private final HashMap<UUID, Long> afkTimes = new HashMap<UUID, Long>();
    private final HashMap<UUID, Location> lastPlayerLocations = new HashMap<UUID, Location>();
    private final HashMap<UUID, Location> lastBlockLocations = new HashMap<UUID, Location>();
    private final ConcurrentHashMap<String, MinerRecord> recentMiners = new ConcurrentHashMap<String, MinerRecord>();
    private transient SkyblockAPIHook api;
    private transient Main main;
    boolean fence_generator_enabled;
    boolean basalt_generator_enabled;
    boolean water_lava_fix = true;
    boolean allowFastGenerator;
    String afk_generator_name;
    boolean use18;
    boolean useLegacyGetType = false;
    boolean useLegacyBlockPlaceMethod = false;
    Method legacyBlockPlaceMethod;
    boolean levelledMethodAvailable = false;
    private BlockProvider blockProvider;
    private static final BlockFace[] FACES = new BlockFace[]{BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST, BlockFace.UP, BlockFace.DOWN};
    private final BlockFace[] blockFaces = new BlockFace[]{BlockFace.NORTH, BlockFace.WEST, BlockFace.EAST, BlockFace.SOUTH};
    private final BlockFace[] faces = new BlockFace[]{BlockFace.SELF, BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST};

    public Events(SkyblockAPIHook skyblockAPIHook, Main main, FileConfiguration fileConfiguration, BlockProvider blockProvider) {
        this.api = skyblockAPIHook;
        this.main = main;
        this.afk_generator_name = fileConfiguration.contains("afk-generator-name") ? fileConfiguration.getString("afk-generator-name") : "";
        this.fence_generator_enabled = fileConfiguration.getBoolean("fence-generator-enabled");
        this.water_lava_fix = fileConfiguration.getBoolean("water-lava-fix");
        this.allowFastGenerator = fileConfiguration.getBoolean("allow-fast-generators");
        this.basalt_generator_enabled = fileConfiguration.getBoolean("enable-basalt-generator");
        this.blockProvider = blockProvider;
        this.use18 = main.getVersionAsInt() < 13;
        this.useLegacyBlockPlaceMethod = Arrays.stream(Block.class.getMethods()).anyMatch(method -> method.getName().equals("setTypeIdAndData"));
        if (this.useLegacyBlockPlaceMethod) {
            try {
                this.legacyBlockPlaceMethod = Block.class.getMethod("setTypeIdAndData", Integer.TYPE, Byte.TYPE, Boolean.TYPE);
            }
            catch (NoSuchMethodException | SecurityException exception) {
                exception.printStackTrace();
            }
        }
        try {
            Class.forName("org.bukkit.block.data.Levelled");
            this.levelledMethodAvailable = true;
        }
        catch (ClassNotFoundException classNotFoundException) {
            this.levelledMethodAvailable = false;
        }
        this.useLegacyGetType = Arrays.stream(Block.class.getMethods()).anyMatch(method -> method.getName().equals("getTypeId"));
    }

    public static void onBreakExtra(Block block, Cancellable cancellable) {
        if (Bukkit.getPluginManager().isPluginEnabled("ItemsAdder") && CustomBlock.byAlreadyPlaced(block) != null) {
            cancellable.setCancelled(true);
            ItemsAdder.getCustomBlockLoot(block).forEach(itemStack -> block.getWorld().dropItemNaturally(block.getLocation(), itemStack));
            block.getLocation().getWorld().playSound(block.getLocation(), Sound.BLOCK_STONE_BREAK, 1.0f, 1.0f);
            BlockState blockState = block.getState();
            blockState.setType(Material.STONE);
            blockState.update(true);
            CustomBlock.remove(block.getLocation());
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onBlockBreak(BlockBreakEvent blockBreakEvent) {
        if (blockBreakEvent.getBlock() == null || blockBreakEvent.getPlayer() == null) return;
        Location blockLoc = blockBreakEvent.getBlock().getLocation();
        String locKey = toLocKey(blockLoc);
        this.recentMiners.put(locKey, new MinerRecord(blockBreakEvent.getPlayer().getUniqueId(), System.currentTimeMillis()));

        if (this.afk_generator_name.length() > 0 && Main.isOreGenerator(blockLoc)) {
            UUID uUID = blockBreakEvent.getPlayer().getUniqueId();
            Location pLoc = blockBreakEvent.getPlayer().getLocation();
            if (this.lastPlayerLocations.containsKey(uUID)) {
                Location location = this.lastPlayerLocations.get(uUID);
                if (location.getBlockX() != pLoc.getBlockX() || location.getBlockY() != pLoc.getBlockY() || location.getBlockZ() != pLoc.getBlockZ() || location.getYaw() != pLoc.getYaw()) {
                    this.lastPlayerLocations.put(uUID, pLoc);
                    this.lastBlockLocations.put(uUID, blockLoc);
                    this.afkTimes.put(uUID, System.currentTimeMillis());
                }
            } else {
                this.lastPlayerLocations.put(uUID, pLoc);
                this.lastBlockLocations.put(uUID, blockLoc);
                this.afkTimes.put(uUID, System.currentTimeMillis());
            }
        }
    }

    private Player getRecentMiner(Location loc) {
        if (loc == null) return null;
        String key = toLocKey(loc);
        MinerRecord rec = this.recentMiners.get(key);
        if (rec != null) {
            if (System.currentTimeMillis() - rec.getTime() < 5000) {
                Player p = Bukkit.getPlayer(rec.getUuid());
                if (p != null && p.isOnline()) {
                    return p;
                }
            } else {
                this.recentMiners.remove(key);
            }
        }
        return null;
    }

    private String toLocKey(Location loc) {
        if (loc == null || loc.getWorld() == null) return "";
        return loc.getWorld().getName() + "," + loc.getBlockX() + "," + loc.getBlockY() + "," + loc.getBlockZ();
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=false)
    public void onForm(BlockFormEvent blockFormEvent) {
        if (this.use18 && !this.water_lava_fix) {
            return;
        }
        if (blockFormEvent.getNewState().getType() == Material.LAVA && this.water_lava_fix) {
            blockFormEvent.setCancelled(true);
            Block blockDown = blockFormEvent.getBlock().getRelative(BlockFace.DOWN);
            if (blockDown.getType() == Material.WATER) {
                this.generateRandomBlock(blockDown.getState(), blockDown, blockFormEvent.getNewState().getType());
            }
        }
        if (blockFormEvent.getNewState().getType() == Material.OBSIDIAN && this.allowFastGenerator) {
            blockFormEvent.setCancelled(true);
            for (BlockFace blockFace : this.faces) {
                Block block = blockFormEvent.getBlock().getRelative(blockFace);
                if (block.getType() != Material.WATER) continue;
                this.generateRandomBlock(block.getState(), block, null);
            }
        }
        if (blockFormEvent.getNewState().getType() == Material.COBBLESTONE || (blockFormEvent.getNewState().getType() == Material.BASALT && this.basalt_generator_enabled)) {
            this.generateRandomBlock(blockFormEvent.getNewState(), null, blockFormEvent.getNewState().getType());
        }
    }

    @EventHandler(priority=EventPriority.LOWEST, ignoreCancelled=true)
    public void onFromTo(BlockFromToEvent blockFromToEvent) {
        if (this.isGenerator(blockFromToEvent) && (!this.water_lava_fix || this.fence_generator_enabled)) {
            blockFromToEvent.setCancelled(true);
            this.generateRandomBlock(blockFromToEvent.getToBlock().getState(), blockFromToEvent.getToBlock(), Material.COBBLESTONE);
            blockFromToEvent.getBlock().getState().update();
        }
    }

    public void generateRandomBlock(BlockState blockState, Block block, Material material) {
        Location location = block != null ? block.getLocation() : blockState.getLocation();
        Player miner = this.getRecentMiner(location);

        GeneratorItem generatorItem = this.blockProvider.resolveBlock(location, material, miner);
        if (generatorItem == null) {
            GeneratorConfig defaultCfg = this.blockProvider.getDefaultItem();
            generatorItem = defaultCfg != null ? defaultCfg.getRandom() : null;
        }
        if (generatorItem == null) {
            generatorItem = new GeneratorItem("COBBLESTONE", (byte) 0, 0.0);
        }

        UUID checkUUID = miner != null ? miner.getUniqueId() : null;
        if (checkUUID == null && this.api != null) {
            try {
                Optional<UUID> ownerOpt = this.api.getIslandOwner(location);
                if (ownerOpt.isPresent()) {
                    checkUUID = ownerOpt.get();
                }
            } catch (Throwable ignored) {}
        }

        if (checkUUID != null) {
            Player p = Bukkit.getPlayer(checkUUID);
            if (p != null && p.isOnline()) {
                String worldPerm = "oregen.world." + location.getWorld().getName();
                if (p.isPermissionSet(worldPerm) && !p.hasPermission(worldPerm)) {
                    return;
                }
            }
            if (this.afkTimes.containsKey(checkUUID)) {
                Long lastActive = this.afkTimes.get(checkUUID);
                Location lastLoc = this.lastBlockLocations.get(checkUUID);
                if (lastActive != null && location.equals(lastLoc) && (System.currentTimeMillis() - lastActive) > (long)(Main.getConfigFile().getInt("afk-after-x-seconds") * 1000) && Main.getGeneratorManager().getAfkGenerator().isPresent()) {
                    generatorItem = Main.getGeneratorManager().getAfkGenerator().get().getRandom();
                }
            }
        }

        this.replaceBlock(blockState, block, generatorItem);
        Main.updateOreGenerator(location);
    }

    private void replaceBlock(BlockState blockState, Block block, GeneratorItem generatorItem) {
        if (generatorItem == null) return;
        Material mat = Material.getMaterial(generatorItem.getName());
        if (mat == null) {
            mat = Material.COBBLESTONE;
        }

        if (this.use18) {
            if (block != null) {
                try {
                    this.legacyBlockPlaceMethod.invoke(block, mat.getId(), generatorItem.getDamage(), true);
                }
                catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException ignored) {}
                if (this.main.getHook() != null) {
                    this.main.getHook().sendBlockAcknowledge(block);
                }
            } else {
                blockState.setType(mat);
                blockState.setRawData(generatorItem.getDamage().byteValue());
                if (this.main.getHook() != null) {
                    this.main.getHook().sendBlockAcknowledge(blockState.getBlock());
                }
            }
        } else {
            if (Bukkit.getPluginManager().isPluginEnabled("ItemsAdder") && generatorItem.getCustomItemName() != null) {
                try {
                    CustomBlock customBlock = CustomBlock.getInstance(generatorItem.getCustomItemName());
                    if (customBlock != null) {
                        blockState.setType(customBlock.getBaseBlockData().getMaterial());
                        blockState.update();
                        customBlock.place(blockState.getLocation());
                    } else if (block != null) {
                        block.setType(mat);
                    } else {
                        blockState.setType(mat);
                    }
                } catch (Throwable t) {
                    if (block != null) block.setType(mat);
                    else blockState.setType(mat);
                }
            } else if (block != null) {
                block.setType(mat);
            } else {
                blockState.setType(mat);
            }
            if (this.main.getHook() != null) {
                Block targetBlock = block != null ? block : blockState.getBlock();
                if (targetBlock != null) {
                    this.main.getHook().sendBlockAcknowledge(targetBlock);
                }
            }
        }
    }

    private boolean isGenerator(BlockFromToEvent blockFromToEvent) {
        Type type = this.getType(blockFromToEvent.getBlock());
        if (type == null) return false;
        if (type == Type.WATER_STAT && !this.fence_generator_enabled) return false;
        if (blockFromToEvent.getFace() == BlockFace.DOWN && this.water_lava_fix) return false;

        Block block = blockFromToEvent.getToBlock();
        Location location = block.getLocation();
        if (this.water_lava_fix && (type == Type.LAVA || type == Type.LAVA_STAT) && !this.isSurroundedByWater(location)) {
            return false;
        }
        if ((block.getType() == Material.AIR || this.getType(block) == Type.WATER || this.getType(block) == Type.WATER_STAT) && this.generatesCobble(type, block)) {
            return true;
        }
        return false;
    }

    public boolean isSurroundedByWater(Location location) {
        for (BlockFace blockFace : this.blockFaces) {
            Type t = this.getType(location.getBlock().getRelative(blockFace));
            if (t != Type.WATER && t != Type.WATER_STAT) continue;
            return true;
        }
        return false;
    }

    public Type getType(Block block) {
        if (this.levelledMethodAvailable) {
            if (block.getBlockData() != null && block.getBlockData() instanceof Levelled) {
                Levelled levelled = (Levelled)block.getBlockData();
                if (levelled.getLevel() == 0) {
                    if (levelled.getMaterial() == Material.WATER) {
                        return Type.WATER_STAT;
                    }
                    if (levelled.getMaterial() == Material.LAVA) {
                        return Type.LAVA_STAT;
                    }
                } else {
                    if (levelled.getMaterial() == Material.WATER) {
                        return Type.WATER;
                    }
                    if (levelled.getMaterial() == Material.LAVA) {
                        return Type.LAVA;
                    }
                }
            }
        } else {
            switch (block.getType().name()) {
                case "WATER": {
                    return Type.WATER;
                }
                case "STATIONARY_WATER": {
                    return Type.WATER_STAT;
                }
                case "LAVA": {
                    return Type.LAVA;
                }
                case "STATIONARY_LAVA": {
                    return Type.LAVA_STAT;
                }
            }
        }
        return null;
    }

    public boolean generatesCobble(Type type, Block block) {
        Type type2 = type == Type.WATER_STAT || type == Type.WATER ? Type.LAVA_STAT : Type.WATER_STAT;
        Type type3 = type == Type.WATER_STAT || type == Type.WATER ? Type.LAVA : Type.WATER;
        for (BlockFace blockFace : this.faces) {
            Block block2 = block.getRelative(blockFace, 1);
            if (this.getType(block2) != type2 && this.getType(block2) != type3 && (!block2.getType().name().endsWith("FENCE") || !this.fence_generator_enabled)) continue;
            return true;
        }
        return false;
    }

    private static enum Type {
        WATER,
        WATER_STAT,
        LAVA,
        LAVA_STAT;
    }
}
