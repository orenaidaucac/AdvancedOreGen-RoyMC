/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryCloseEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 */
package xyz.spaceio.spacegui;

import java.util.Optional;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import xyz.spaceio.spacegui.GUIProvider;
import xyz.spaceio.spacegui.GUIView;

public class GUIListener
implements Listener {
    @EventHandler
    public void onClick(InventoryClickEvent inventoryClickEvent) {
        GUIProvider.getViewByInventory(inventoryClickEvent.getWhoClicked().getOpenInventory().getTopInventory()).ifPresent(gUIView -> gUIView.onClick(inventoryClickEvent));
    }

    @EventHandler
    public void onClose(InventoryCloseEvent inventoryCloseEvent) {
        Optional<GUIView> optional = GUIProvider.getViewByInventory(inventoryCloseEvent.getInventory());
        optional.ifPresent(GUIProvider::destroy);
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent playerQuitEvent) {
        GUIProvider.destroyView(playerQuitEvent.getPlayer());
    }
}

