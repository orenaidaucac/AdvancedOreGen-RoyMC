/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 */
package xyz.spaceio.spacegui;

import java.util.Optional;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import xyz.spaceio.spacegui.GUIProvider;
import xyz.spaceio.spacegui.SpaceGUI;
import xyz.spaceio.spaceitem.SpaceItem;

public class GUIView {
    public Inventory inventory;
    public SpaceGUI spaceGUI;
    Player viewer;
    private long lastClicked;
    private GUIView previousView;

    public GUIView(Player player, SpaceGUI spaceGUI, Inventory inventory) {
        this.viewer = player;
        this.spaceGUI = spaceGUI;
        this.inventory = inventory;
        this.getPreviousView();
    }

    public Optional<GUIView> getPreviousView() {
        return Optional.ofNullable(this.previousView);
    }

    public boolean matchesInventory(Inventory inventory) {
        return this.inventory.equals(inventory);
    }

    public void onClick(InventoryClickEvent inventoryClickEvent) {
        if (!this.isCooldown()) {
            this.spaceGUI.onClick(inventoryClickEvent, this);
            this.lastClicked = System.currentTimeMillis();
        }
        if (inventoryClickEvent.getClickedInventory() != null && inventoryClickEvent.getClickedInventory().equals(this.inventory)) {
            inventoryClickEvent.setCancelled(true);
        }
    }

    public boolean isCooldown() {
        return System.currentTimeMillis() - this.lastClicked < this.spaceGUI.getCooldownMillis();
    }

    public void update(SpaceItem spaceItem) {
        ItemStack itemStack = spaceItem.getFormatted(this.viewer);
        this.inventory.setItem(this.spaceGUI.getSlot(spaceItem), itemStack);
    }

    public void updateSlot(int n, SpaceItem spaceItem) {
        this.inventory.getItem(n).setItemMeta(spaceItem.getItemStack().getItemMeta());
    }

    public void setPreviousView(GUIView gUIView) {
        this.previousView = gUIView;
    }

    public void show() {
        GUIProvider.registerView(this);
        this.viewer.openInventory(this.inventory);
    }

    public void update() {
        Inventory inventory = this.spaceGUI.update(this.viewer);
        this.inventory.setContents(inventory.getContents());
        this.viewer.updateInventory();
    }

    public SpaceGUI getSpaceGUI() {
        return this.spaceGUI;
    }

    public String toString() {
        return "GUIView [inventory=" + this.inventory + ", spaceGUI=" + this.spaceGUI + ", viewer=" + this.viewer + ", previousView=" + this.previousView + "]";
    }
}

