/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 */
package xyz.spaceio.AdvancedOreGen.Command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import xyz.spaceio.AdvancedOreGen.Main;

public class TabCompleter
implements org.bukkit.command.TabCompleter {
    public TabCompleter(Main main) {
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length == 1) {
            return this.getList("edit", "order", "generator", "islandinfo", "reload");
        }
        if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("islandinfo")) {
            return null;
        }
        if (stringArray.length == 2 && stringArray[0].equals("edit")) {
            return new ArrayList<String>(Main.getGeneratorManager().getGenerators().keySet());
        }
        if (stringArray[0].equals("generator")) {
            if (stringArray.length == 2) {
                return this.getList("add", "remove", "set");
            }
            if (stringArray[1].equals("remove")) {
                return new ArrayList<String>();
            }
            if (stringArray.length == 3) {
                return new ArrayList<String>(Main.getGeneratorManager().getGenerators().keySet());
            }
            if (stringArray.length == 4) {
                return this.getList("oregen.");
            }
            if (stringArray.length == 5) {
                return this.getList("0", "100", "1000", "10000");
            }
        }
        return null;
    }

    private List<String> getList(String ... stringArray) {
        ArrayList<String> arrayList = new ArrayList<String>();
        Collections.addAll(arrayList, stringArray);
        return arrayList;
    }
}

