/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.inventory.InventoryClickEvent
 */
package xyz.spaceio.spaceitem;

import org.bukkit.event.inventory.InventoryClickEvent;
import xyz.spaceio.spacegui.GUIView;
import xyz.spaceio.spaceitem.SpaceItem;

public class ClickAction {
    public InventoryClickEvent clickEvent;
    public GUIView view;

    public ClickAction(InventoryClickEvent inventoryClickEvent, GUIView gUIView) {
        this.clickEvent = inventoryClickEvent;
        this.view = gUIView;
    }

    public SpaceItem getClickedItem() {
        return null;
    }

    public GUIView getView() {
        return this.view;
    }
}

