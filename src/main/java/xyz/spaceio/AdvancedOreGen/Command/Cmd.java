/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package xyz.spaceio.AdvancedOreGen.Command;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.island.Island;
import com.bgsoftware.superiorskyblock.api.wrappers.SuperiorPlayer;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.spaceio.AdvancedOreGen.Command.IssueInfo;
import xyz.spaceio.AdvancedOreGen.GUI.EditGui;
import xyz.spaceio.AdvancedOreGen.GUI.SettingsGUI;
import xyz.spaceio.AdvancedOreGen.GeneratorConfig;
import xyz.spaceio.AdvancedOreGen.Main;
import xyz.spaceio.AdvancedOreGen.Translation;
import xyz.spaceio.AdvancedOreGen.island.IslandOreCacheEntry;
import xyz.spaceio.AdvancedOreGen.island.SuperiorSkyblockOreService;

public class Cmd
implements CommandExecutor {
    Main main;
    String[] generatorCmds = new String[]{"\u00a7eGenerator commands:", " \u00a73/oregen generator add [name] [permission] <island_level>: \u00a7radds a new generator config to the gui", " \u00a73/oregen generator remove [name]: \u00a7rremoves a generator config from the gui", " \u00a73/oregen generator set [name] [permission] <island_level>: \u00a7rchanges the permission and/or level attribute(s) of a specific generator", " \u00a73/oregen islandinfo [player]: \u00a7rshows the cached OreGen level and source member of an island", " \u00a73/oregen reload: \u00a7rreloads the config.yml."};
    String[] guiCmds = new String[]{"\u00a7eGUI commands:", " \u00a73/oregen edit: \u00a7rshows the GUI where you can choose a generator from", " \u00a73/oregen edit <name>: \u00a7rdirectly edit a generator", " \u00a73/oregen order: \u00a7rlets you reorder the generators."};

    public Cmd(Main main) {
        this.main = main;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string2, String[] stringArray) {
        if (stringArray.length > 0 && stringArray[0].equalsIgnoreCase("islandinfo")) {
            return handleIslandInfo(commandSender, stringArray);
        }
        if (!commandSender.hasPermission("advancedoregen.admin")) {
            commandSender.sendMessage("\u00a7cYou do not have permissions.");
            return true;
        }
        if (stringArray.length > 0) {
            if (stringArray[0].equalsIgnoreCase("generator")) {
                if (stringArray.length == 1) {
                    commandSender.sendMessage(this.generatorCmds);
                    return true;
                }
                if (stringArray[1].equalsIgnoreCase("add")) {
                    if (stringArray.length < 4) {
                        commandSender.sendMessage(this.generatorCmds[1]);
                        return true;
                    }
                    String string3 = stringArray[2];
                    String string4 = stringArray[3];
                    int n = 0;
                    if (stringArray.length > 4) {
                        try {
                            n = Integer.parseInt(stringArray[4]);
                            if (n < 0) {
                                commandSender.sendMessage("\u00a7cArgument <island_level> must be a number >=1!");
                                return true;
                            }
                        }
                        catch (Exception exception) {
                            commandSender.sendMessage("\u00a7cArgument <island_level> must be a number >=1!");
                            return true;
                        }
                    }
                    if (Main.getGeneratorManager().exist(string3)) {
                        commandSender.sendMessage("\u00a7cA generator with that name already exist!");
                        return true;
                    }
                    GeneratorConfig generatorConfig2 = new GeneratorConfig(string3, string4, n);
                    commandSender.sendMessage("\u00a7aCreated a generator named \"\u00a7c" + string3 + "\u00a7a\" with the permission \u00a7c" + string4 + " \u00a7aand a unlock island level of \u00a7c" + n);
                    Main.getGeneratorManager().add(generatorConfig2, true);
                    return true;
                }
                if (stringArray[1].equalsIgnoreCase("set")) {
                    if (stringArray.length < 5) {
                        commandSender.sendMessage(this.generatorCmds[3]);
                        return true;
                    }
                    String string5 = stringArray[2];
                    String string6 = stringArray[3];
                    boolean bl = Main.getGeneratorManager().generators.containsKey(string5);
                    if (!bl) {
                        commandSender.sendMessage("\u00a7cThis generator does not exist!");
                        return true;
                    }
                    GeneratorConfig generatorConfig3 = Main.getGeneratorManager().generators.get(string5);
                    int n = generatorConfig3.getUnlock_islandLevel();
                    if (stringArray.length > 4) {
                        try {
                            n = Integer.parseInt(stringArray[4]);
                            if (n < 0) {
                                commandSender.sendMessage("\u00a7cArgument <island_level> must be a number >=1!");
                                return true;
                            }
                        }
                        catch (Exception exception) {
                            commandSender.sendMessage("\u00a7cArgument <island_level> must be a number >=1!");
                            return true;
                        }
                    }
                    generatorConfig3.setPermission(string6);
                    generatorConfig3.setUnlock_islandLevel(n);
                    commandSender.sendMessage("\u00a7aValues changes to permission: \u00a7c" + string6 + " \u00a7aand unlock island level: \u00a7c" + n + "\u00a7a.");
                    return true;
                }
                if (stringArray[1].equalsIgnoreCase("remove")) {
                    if (stringArray.length < 3) {
                        commandSender.sendMessage(this.generatorCmds[2]);
                        return true;
                    }
                    String string7 = stringArray[2];
                    boolean bl = Main.getGeneratorManager().remove(string7);
                    if (!bl) {
                        commandSender.sendMessage("\u00a7cThis generator does not exist!");
                    } else {
                        commandSender.sendMessage("\u00a7aRemoved generator named \"\u00a7c" + string7 + "\u00a7a\"");
                    }
                    return true;
                }
            } else {
                if (stringArray[0].equalsIgnoreCase("edit")) {
                    if (!(commandSender instanceof Player)) {
                        commandSender.sendMessage("\u00a7cYou have to be a player!");
                        return true;
                    }
                    Player player = (Player)commandSender;
                    if (stringArray.length > 1) {
                        String string8 = stringArray[1];
                        if (!Main.getGeneratorManager().exist(string8)) {
                            commandSender.sendMessage("\u00a7cA generator with this name does not exist!");
                            return true;
                        }
                        if (EditGui.changingOrder) {
                            GeneratorConfig generatorConfig4 = Main.getGeneratorManager().getGenerators().get(string8);
                            int n = generatorConfig4.getId();
                            GeneratorConfig generatorConfig5 = null;
                            int n2 = 100;
                            for (GeneratorConfig generatorConfig6 : Main.getGeneratorManager().getGenerators().values()) {
                                if (generatorConfig6.getId() <= n || generatorConfig6.getId() >= n2) continue;
                                n2 = generatorConfig6.getId();
                                generatorConfig5 = generatorConfig6;
                            }
                            if (generatorConfig5 == null) {
                                generatorConfig5 = Main.getGeneratorManager().getGenerators().values().stream().min(Comparator.comparing(GeneratorConfig::getId)).get();
                            }
                            generatorConfig4.setId(generatorConfig5.getId());
                            generatorConfig5.setId(n);
                            Main.getGeneratorManager().sort();
                            EditGui.open(player);
                        } else {
                            Main.getConfigGUI().open(player, Main.getGeneratorManager().generators.get(string8));
                        }
                    } else {
                        EditGui.changingOrder = false;
                        EditGui.open(player);
                    }
                    return true;
                }
                if (stringArray[0].equalsIgnoreCase("order")) {
                    if (!(commandSender instanceof Player)) {
                        commandSender.sendMessage("\u00a7cYou have to be a player!");
                        return true;
                    }
                    Player player = (Player)commandSender;
                    EditGui.changingOrder = true;
                    EditGui.open(player);
                    return true;
                }
                if (stringArray[0].equalsIgnoreCase("benchmark")) {
                    long l;
                    int n;
                    if (!(commandSender instanceof Player)) {
                        commandSender.sendMessage("\u00a7cYou have to be a player!");
                        return true;
                    }
                    Player player = (Player)commandSender;
                    commandSender.sendMessage("\u00a7aBenchmarking the API performance of your spigot plugin.");
                    commandSender.sendMessage("\u00a72Hook: \u00a7c" + this.main.getSkyblockAPI().getClass().getName());
                    commandSender.sendMessage("\u00a7aSending 1000 api calls...");
                    long l2 = 0L;
                    for (n = 0; n < 1000; ++n) {
                        l = System.nanoTime();
                        this.main.getSkyblockAPI().getIslandOwner(player.getLocation());
                        l2 += System.nanoTime() - l;
                    }
                    commandSender.sendMessage("\u00a72Get island owner average speed: " + l2 / 1000000L + " ms");
                    l2 = 0L;
                    for (n = 0; n < 1000; ++n) {
                        l = System.nanoTime();
                        this.main.getSkyblockAPI().getIslandLevel(player.getUniqueId(), player.getLocation().getWorld().getName());
                        l2 += System.nanoTime() - l;
                    }
                    commandSender.sendMessage("\u00a72Get island level average speed: " + l2 / 1000000L + " ms");
                    return true;
                }
                if (stringArray[0].equalsIgnoreCase("sort")) {
                    int[] nArray = new int[]{1};
                    Main.getGeneratorManager().generators.forEach((string, generatorConfig) -> {
                        int n = stringArray.length > nArray[0] ? Integer.parseInt(stringArray[nArray[0]]) : 0;
                        generatorConfig.setId(n);
                        System.out.println(n);
                        nArray[0] = nArray[0] + 1;
                    });
                    commandSender.sendMessage("Sorted!");
                    Main.getGeneratorManager().sort();
                    return true;
                }
                if (stringArray[0].equalsIgnoreCase("issue")) {
                    commandSender.sendMessage("\u00a7cIssue submitted! Copy the link below!");
                    commandSender.sendMessage(IssueInfo.submit());
                    return true;
                }
                if (stringArray[0].equalsIgnoreCase("reload")) {
                    if (Main.getConfigFile().contains("generators")) {
                        this.main.reload();
                    }
                    commandSender.sendMessage("\u00a7aConfig loaded!");
                    return true;
                }
                if (stringArray[0].equalsIgnoreCase("settings")) {
                    if (!(commandSender instanceof Player)) {
                        commandSender.sendMessage("\u00a7cYou have to be a player!");
                        return true;
                    }
                    SettingsGUI.openFor((Player)commandSender);
                    return true;
                }
                if (stringArray[0].equalsIgnoreCase("info")) {
                    Player player = (Player)commandSender;
                    if (stringArray.length > 1) {
                        String string9 = stringArray[1];
                        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer((String)string9);
                        commandSender.sendMessage(offlinePlayer.getName());
                        commandSender.sendMessage(offlinePlayer.getUniqueId().toString());
                        commandSender.sendMessage("generator:");
                        GeneratorConfig generatorConfig7 = Main.getGeneratorManager().getGeneratorForUUID(offlinePlayer.getUniqueId(), player.getWorld(), null);
                        commandSender.sendMessage(generatorConfig7.getName());
                        commandSender.sendMessage("current island level: " + Main.getGeneratorManager().getAPI().getIslandLevel(player.getUniqueId(), player.getWorld().getName()));
                        commandSender.sendMessage("is ownere at loc: " + this.main.getSkyblockAPI().getIslandOwner(player.getLocation()));
                    }
                    return true;
                }
            }
        }
        this.showHelp(commandSender);
        return true;
    }

    private boolean handleIslandInfo(CommandSender sender, String[] args) {
        if (!sender.hasPermission("advancedoregen.admin.islandinfo")) {
            sender.sendMessage(Translation.get("admin.no_perms", "advancedoregen.admin.islandinfo"));
            return true;
        }
        SuperiorSkyblockOreService service = this.main.getSuperiorSkyblockOreService();
        if (service == null) {
            sender.sendMessage(Translation.get("admin.island_info_not_ssb"));
            return true;
        }

        Island island = null;
        String targetName = "current location";
        if (args.length >= 2) {
            targetName = args[1];
            SuperiorPlayer sp = SuperiorSkyblockAPI.getPlayer(targetName);
            if (sp != null) {
                island = sp.getIsland();
            }
        } else if (sender instanceof Player) {
            Player player = (Player) sender;
            targetName = player.getName();
            island = SuperiorSkyblockAPI.getIslandAt(player.getLocation());
        } else {
            sender.sendMessage("\u00a7cUsage: /oregen islandinfo <player>");
            return true;
        }

        if (island == null) {
            sender.sendMessage(Translation.get("admin.island_info_not_found", targetName));
            return true;
        }

        String ownerName = island.getOwner() != null ? island.getOwner().getName() : "N/A";
        IslandOreCacheEntry entry = service.getCacheEntry(island.getUniqueId());
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        sender.sendMessage(Translation.get("admin.island_info_header"));
        sender.sendMessage(Translation.get("admin.island_info_uuid", island.getUniqueId().toString()));
        sender.sendMessage(Translation.get("admin.island_info_owner", ownerName));

        if (entry == null) {
            String worldName = (sender instanceof Player) ? ((Player) sender).getWorld().getName() : null;
            service.triggerIslandRefresh(island, worldName);
            sender.sendMessage(Translation.get("admin.island_info_generator", "N/A"));
            sender.sendMessage(Translation.get("admin.island_info_status_refreshing"));
            return true;
        }

        String memberUuidStr = entry.getSourceMemberUuid() != null ? entry.getSourceMemberUuid().toString() : "N/A";
        String updatedStr = entry.getUpdatedAt() > 0L ? fmt.format(new Date(entry.getUpdatedAt())) : "N/A";
        String expiryStr = entry.hasTemporaryExpiry()
                ? fmt.format(new Date(entry.getEarliestExpiryAt()))
                : Translation.get("admin.island_info_expiry_none");

        sender.sendMessage(Translation.get("admin.island_info_generator", entry.getGeneratorName()));
        sender.sendMessage(Translation.get("admin.island_info_source_member", entry.getSourceMemberName(), memberUuidStr));
        sender.sendMessage(Translation.get("admin.island_info_permission", entry.getMatchedPermission()));
        sender.sendMessage(Translation.get("admin.island_info_updated", updatedStr));
        sender.sendMessage(Translation.get("admin.island_info_expiry", expiryStr));
        sender.sendMessage(entry.isRefreshing()
                ? Translation.get("admin.island_info_status_refreshing")
                : Translation.get("admin.island_info_status_ready"));
        return true;
    }

    private void showHelp(CommandSender commandSender) {
        commandSender.sendMessage("\u00a7aHelp for AdvancedOreGen \u00a76v" + this.main.getDescription().getVersion());
        commandSender.sendMessage(this.guiCmds);
        commandSender.sendMessage(this.generatorCmds);
    }
}

