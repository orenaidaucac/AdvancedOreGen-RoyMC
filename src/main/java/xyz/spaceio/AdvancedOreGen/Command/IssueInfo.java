/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.plugin.Plugin
 */
package xyz.spaceio.AdvancedOreGen.Command;

import java.io.IOException;
import java.util.HashMap;
import org.bukkit.plugin.Plugin;
import xyz.spaceio.AdvancedOreGen.Command.Paste;

public class IssueInfo {
    public static HashMap<String, Object> data;
    public static Plugin pl;

    public IssueInfo(Plugin plugin) {
        pl = plugin;
        IssueInfo.collectBasicIssueData();
    }

    public static void collectBasicIssueData() {
        data = new HashMap();
        data.put("java-version", System.getProperty("java.runtime.version"));
        data.put("os-name", System.getProperty("os.name"));
        data.put("os-arch", System.getProperty("os.arch"));
        data.put("os-version", System.getProperty("os.versio"));
        data.put("online-mode", pl.getServer().getOnlineMode());
        data.put("bukkit-version", pl.getServer().getBukkitVersion());
        StringBuilder stringBuilder = new StringBuilder();
        for (Plugin plugin : pl.getServer().getPluginManager().getPlugins()) {
            stringBuilder.append(plugin.getName() + ": " + plugin.getDescription().getVersion() + ", ");
        }
        data.put("plugins", stringBuilder.toString());
    }

    public static String submit() {
        StringBuilder stringBuilder = new StringBuilder();
        for (String string : data.keySet()) {
            stringBuilder.append(string + ": " + String.valueOf(data.get(string)) + "\n");
        }
        Paste.setDeveloperKey("a903927d40c4206f85cc2408d6447ac8");
        try {
            Paste.PasteResult pasteResult = new Paste(stringBuilder.toString(), "Issue on " + pl.getName(), Paste.Visibility.UNLISTED, Paste.Expire.NEVER, Paste.Language.TEXT).upload();
            return pasteResult.getPasteURL();
        }
        catch (IOException iOException) {
            iOException.printStackTrace();
            return "error";
        }
    }
}

