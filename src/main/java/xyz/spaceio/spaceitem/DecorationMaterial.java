/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package xyz.spaceio.spaceitem;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public enum DecorationMaterial {
    WHITE_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 0, "WHITE_STAINED_GLASS_PANE", " "),
    ORANGE_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 1, "ORANGE_STAINED_GLASS_PANE", " "),
    MAGENTA_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 2, "MAGENTA_STAINED_GLASS_PANE", " "),
    LIGHT_BLUE_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 3, "LIGHT_BLUE_STAINED_GLASS_PANE", " "),
    YELLOW_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 4, "YELLOW_STAINED_GLASS_PANE", " "),
    LIME_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 5, "LIME_STAINED_GLASS_PANE", " "),
    PINK_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 6, "PINK_STAINED_GLASS_PANE", " "),
    GRAY_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 7, "GRAY_STAINED_GLASS_PANE", " "),
    LIGHT_GRAY_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 8, "LIGHT_GRAY_STAINED_GLASS_PANE", " "),
    CYAN_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 9, "CYAN_STAINED_GLASS_PANE", " "),
    PURPLE_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 10, "PURPLE_STAINED_GLASS_PANE", " "),
    BLUE_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 11, "BLUE_STAINED_GLASS_PANE", " "),
    BROWN_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 12, "BROWN_STAINED_GLASS_PANE", " "),
    GREEN_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 13, "GREEN_STAINED_GLASS_PANE", " "),
    RED_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 14, "RED_STAINED_GLASS_PANE", " "),
    BLACK_STAINED_GLASS_PANE("STAINED_GLASS_PANE", 15, "BLACK_STAINED_GLASS_PANE", " ");

    String material12;
    byte damage12;
    String material13;
    String displayname;

    private DecorationMaterial(String string2, byte by, String string3, String string4) {
        this.material12 = string2;
        this.damage12 = by;
        this.material13 = string3;
        this.displayname = string4;
    }

    public ItemStack get() {
        String string = Bukkit.getServer().getBukkitVersion().split("-")[0];
        int n = Integer.parseInt(string.split("\\.")[0] + string.split("\\.")[1]);
        ItemStack itemStack = n > 12 ? new ItemStack(Material.valueOf((String)this.material13)) : new ItemStack(Material.valueOf((String)this.material12), 1, (short)this.damage12);
        if (this.displayname != null) {
            ItemMeta itemMeta = itemStack.getItemMeta();
            itemMeta.setDisplayName(this.displayname);
            itemStack.setItemMeta(itemMeta);
        }
        return itemStack;
    }
}

