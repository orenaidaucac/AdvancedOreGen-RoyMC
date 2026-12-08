/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package xyz.spaceio.spacegui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import xyz.spaceio.spaceitem.SpaceItem;

public class ItemPane {
    private Map<Integer, SpaceItem> items = new HashMap<Integer, SpaceItem>();
    private SpaceItem backGroundItem;
    private int locX;
    private int locY;
    private int sizeX;
    private int sizeY;
    private List<ItemPane> itemPanes = new ArrayList<ItemPane>();

    public ItemPane(int n, int n2, int n3, int n4) {
        this.sizeX = n;
        this.sizeY = n2;
        this.locX = n3;
        this.locY = n4;
    }

    public void addItem(SpaceItem spaceItem, int n) {
        if (n < 0) {
            n = this.sizeX * this.sizeY + n;
        }
        this.items.put(n, spaceItem);
    }

    public SpaceItem getOrCreateItem(SpaceItem spaceItem, int n) {
        SpaceItem spaceItem2 = this.getItemWithLabel(spaceItem.getLabel());
        if (spaceItem2 != null) {
            return spaceItem2;
        }
        this.addItem(spaceItem, n);
        return spaceItem;
    }

    public SpaceItem getItemWithLabel(String string) {
        if (string == null) {
            return null;
        }
        for (SpaceItem spaceItem : this.items.values()) {
            if (spaceItem.getLabel() == null || !spaceItem.getLabel().equals(string)) continue;
            return spaceItem;
        }
        return null;
    }

    public SpaceItem getItem(int n) {
        return this.items.get(n);
    }

    public int getSlot(SpaceItem spaceItem) {
        for (Map.Entry<Integer, SpaceItem> entry : this.items.entrySet()) {
            if (spaceItem.getLabel() == null || entry.getValue().getLabel() == null || !spaceItem.getLabel().equals(entry.getValue().getLabel())) continue;
            return entry.getKey();
        }
        return -1;
    }

    public void addRow(SpaceItem spaceItem, int n) {
        if (n == -1) {
            n = this.sizeY - 1;
        }
        for (int i = n * this.sizeX; i < n * this.sizeX + this.sizeX; ++i) {
            this.addItem(spaceItem, i);
        }
    }

    public void fillBackground(SpaceItem spaceItem) {
        this.backGroundItem = spaceItem;
    }

    public void addAll(Map<Integer, SpaceItem> map) {
        this.items = map;
    }

    protected Map<Integer, SpaceItem> getItems() {
        return this.items;
    }

    public void setSize(int n, int n2) {
        this.sizeX = n;
        this.sizeY = n2;
    }

    public HashMap<Integer, ItemStack> getItemStacks(Player player) {
        HashMap<Integer, ItemStack> hashMap = new HashMap<Integer, ItemStack>();
        if (this.backGroundItem != null) {
            this.backGroundItem.format(player);
            for (int i = 0; i < this.sizeX * this.sizeY; ++i) {
                hashMap.put(i, this.backGroundItem.getItemStack());
            }
        }
        this.items.forEach((n, spaceItem) -> {
            if (spaceItem != null) {
                if (spaceItem.getDynamicStack() != null) {
                    hashMap.put((Integer)n, spaceItem.getItemStack());
                } else {
                    spaceItem.format(player);
                    hashMap.put((Integer)n, spaceItem.getFormattedItemStack());
                }
            }
        });
        this.itemPanes.forEach(itemPane -> {
            HashMap<Integer, ItemStack> hashMap2 = itemPane.getItemStacks(player);
            hashMap2.forEach((n, itemStack) -> {
                int n2 = n / itemPane.sizeY;
                int n3 = n % itemPane.sizeX;
                int n4 = n2 + itemPane.locY;
                int n5 = n3 + itemPane.locX;
                int n6 = n4 * this.sizeX + n5;
                hashMap.put(n6, (ItemStack)itemStack);
            });
        });
        return hashMap;
    }

    public void addItemPane(ItemPane itemPane) {
        this.itemPanes.add(itemPane);
    }

    public void clearItems() {
        this.items.clear();
    }
}

