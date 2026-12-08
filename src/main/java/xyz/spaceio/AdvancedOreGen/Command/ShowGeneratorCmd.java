package xyz.spaceio.AdvancedOreGen.Command;

import java.util.Optional;
import java.util.UUID;
import org.bukkit.command.CommandSender;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.entity.Player;
import xyz.spaceio.AdvancedOreGen.GUI.DisplayGeneratorsGUI;
import xyz.spaceio.AdvancedOreGen.Main;
import xyz.spaceio.AdvancedOreGen.Translation;
import xyz.spaceio.hooks.HookSuperiorSkyblock;

public class ShowGeneratorCmd
extends BukkitCommand {
    private Main plugin;

    public ShowGeneratorCmd(Main main, String string) {
        super(string);
        this.plugin = main;
        this.setPermission("advancedoregen.showgenerator");
        this.setDescription("Shows the current ore generator");
        this.setUsage(string);
    }

    public boolean execute(CommandSender commandSender, String string, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            return true;
        }
        Player player = (Player)commandSender;
        if (!player.hasPermission("advancedoregen.showgenerator")) {
            commandSender.sendMessage(Translation.get("generator_command.no_perms"));
            return true;
        }
        if (this.plugin.getConfig().getBoolean("show-generator-only-on-own-island")) {
            boolean allowed = false;
            if (this.plugin.getSkyblockAPI() instanceof HookSuperiorSkyblock) {
                HookSuperiorSkyblock ssbHook = (HookSuperiorSkyblock) this.plugin.getSkyblockAPI();
                allowed = ssbHook.isPlayerOnOwnIslandOrMember(player.getLocation(), player.getUniqueId());
            } else if (this.plugin.getSkyblockAPI() != null) {
                Optional<UUID> optional = this.plugin.getSkyblockAPI().getIslandOwner(player.getLocation());
                if (optional.isPresent() && optional.get().equals(player.getUniqueId())) {
                    allowed = true;
                }
            } else {
                allowed = true;
            }

            if (!allowed) {
                commandSender.sendMessage(Translation.get("generator_command.must_be_owner"));
                return true;
            }
        }
        DisplayGeneratorsGUI gui = new DisplayGeneratorsGUI(Main.getGeneratorManager(), player);
        gui.gui.open(player);
        return true;
    }
}
