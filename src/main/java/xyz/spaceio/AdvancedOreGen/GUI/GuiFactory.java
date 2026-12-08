/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.plugin.Plugin
 */
package xyz.spaceio.AdvancedOreGen.GUI;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;
import xyz.spaceio.AdvancedOreGen.GUI.Gui;

public class GuiFactory
implements Listener {
    List<Gui> registeredGuis = new ArrayList<Gui>();

    public GuiFactory(Plugin plugin) {
        Bukkit.getPluginManager().registerEvents((Listener)this, plugin);
    }

    public void registerGui(Gui gui) {
        this.registeredGuis.add(gui);
    }

    public void unregisterGui(Gui gui) {
        this.registeredGuis.remove(gui);
    }

    @EventHandler
    public void onClick(InventoryClickEvent inventoryClickEvent) {
        if (inventoryClickEvent.getInventory() != null && inventoryClickEvent.getWhoClicked() != null) {
            try {
                this.registeredGuis.stream().forEach(gui -> {
                    if (this.areEqual(inventoryClickEvent.getInventory(), gui.inv)) {
                        gui.onInteract(inventoryClickEvent);
                    }
                });
            }
            catch (ConcurrentModificationException concurrentModificationException) {
                // empty catch block
            }
        }
    }

    public boolean areEqual(Inventory inventory, Inventory inventory2) {
        return inventory.equals(inventory2);
    }
}

