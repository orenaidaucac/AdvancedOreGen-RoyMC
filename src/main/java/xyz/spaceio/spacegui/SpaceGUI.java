/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryType
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 */
package xyz.spaceio.spacegui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import xyz.spaceio.spacegui.GUIView;
import xyz.spaceio.spacegui.ItemPane;
import xyz.spaceio.spaceitem.ClickAction;
import xyz.spaceio.spaceitem.SpaceItem;

public class SpaceGUI
extends ItemPane {
    private int size = 9;
    private String title = "";
    private long cooldownMillis = 200L;
    private List<BiConsumer<Player, ClickAction>> clickActions = new ArrayList<BiConsumer<Player, ClickAction>>();

    public SpaceGUI() {
        super(9, 6, 0, 0);
    }

    public SpaceGUI size(int n) {
        this.size = n - n % 9;
        this.setSize(9, n / 9);
        return this;
    }

    public SpaceGUI title(String string) {
        this.title = string;
        return this;
    }

    public long getCooldownMillis() {
        return this.cooldownMillis;
    }

    public void setCooldownMillis(long l) {
        this.cooldownMillis = l;
    }

    public Inventory update(Player player) {
        Inventory inventory = Bukkit.createInventory(null, (int)this.size, (String)this.title);
        super.setSize(9, this.size);
        HashMap<Integer, ItemStack> hashMap = super.getItemStacks(player);
        hashMap.forEach((n, itemStack) -> {
            if (n < inventory.getSize()) {
                inventory.setItem(n.intValue(), itemStack);
            }
        });
        return inventory;
    }

    public GUIView build(Player player) {
        Inventory inventory = this.update(player);
        return new GUIView(player, this, inventory);
    }

    public void open(Player player) {
        GUIView gUIView = this.build(player);
        gUIView.show();
    }

    public void addAction(BiConsumer<Player, ClickAction> biConsumer) {
        this.clickActions.add(biConsumer);
    }

    public void onClick(InventoryClickEvent inventoryClickEvent, GUIView gUIView) {
        this.clickActions.forEach(biConsumer -> biConsumer.accept((Player)inventoryClickEvent.getWhoClicked(), new ClickAction(inventoryClickEvent, gUIView)));
        Map<Integer, SpaceItem> map = super.getItems();
        if (!map.containsKey(inventoryClickEvent.getSlot())) {
            return;
        }
        if (inventoryClickEvent.getClickedInventory() != null && inventoryClickEvent.getClickedInventory().getType() != InventoryType.PLAYER) {
            map.get(inventoryClickEvent.getSlot()).performActions((Player)inventoryClickEvent.getWhoClicked(), new ClickAction(inventoryClickEvent, gUIView));
        }
    }
}

