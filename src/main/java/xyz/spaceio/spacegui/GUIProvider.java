/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.serialization.ConfigurationSerialization
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Listener
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.plugin.Plugin
 */
package xyz.spaceio.spacegui;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;
import xyz.spaceio.spacegui.GUIListener;
import xyz.spaceio.spacegui.GUIView;
import xyz.spaceio.spaceitem.SpaceItem;

public class GUIProvider {
    private static HashMap<Player, GUIView> registeredGUIs = new HashMap();

    public static void registerPlugin(Plugin plugin) {
        plugin.getServer().getPluginManager().registerEvents((Listener)new GUIListener(), plugin);
        ConfigurationSerialization.registerClass(SpaceItem.class);
    }

    public static void registerView(GUIView gUIView) {
        if (registeredGUIs.containsKey(gUIView.viewer) && !gUIView.getPreviousView().isPresent()) {
            gUIView.setPreviousView(registeredGUIs.get(gUIView.viewer));
        }
        registeredGUIs.put(gUIView.viewer, gUIView);
    }

    public static Set<GUIView> getRegisterdViews() {
        return new HashSet<GUIView>(registeredGUIs.values());
    }

    public static Optional<GUIView> getViewByInventory(Inventory inventory) {
        Optional<GUIView> optional = GUIProvider.getRegisterdViews().stream().filter(gUIView -> gUIView.matchesInventory(inventory)).findFirst();
        return optional;
    }

    public static void destroy(GUIView gUIView) {
        GUIProvider.destroyView(gUIView.viewer);
    }

    public static void destroyView(Player player) {
        registeredGUIs.remove(player);
    }
}

