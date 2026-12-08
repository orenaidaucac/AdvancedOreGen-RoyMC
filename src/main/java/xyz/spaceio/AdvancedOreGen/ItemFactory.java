/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package xyz.spaceio.AdvancedOreGen;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ItemFactory {
    public static ItemStack createItem(Material material, int n, byte by, String ... stringArray) {
        ItemStack itemStack = new ItemStack(material, n, (short)by);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (stringArray.length > 0) {
            itemMeta.setDisplayName(stringArray[0]);
        }
        if (stringArray.length > 1) {
            ArrayList<String> arrayList = new ArrayList<String>();
            for (int i = 1; stringArray.length > i; ++i) {
                arrayList.add(stringArray[i]);
            }
            itemMeta.setLore(arrayList);
        }
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public static ItemStack setVar(ItemStack itemStack, String string, String string2) {
        ItemStack itemStack2 = itemStack.clone();
        if (itemStack2 != null && itemStack2.hasItemMeta()) {
            ItemMeta itemMeta = itemStack2.getItemMeta();
            if (itemMeta.hasDisplayName()) {
                itemMeta.setDisplayName(itemMeta.getDisplayName().replace(string, string2));
            }
            if (itemMeta.hasLore()) {
                List list = itemMeta.getLore().stream().map(string3 -> string3.replace(string, string2)).collect(Collectors.toList());
                itemMeta.setLore(list);
            }
            itemStack2.setItemMeta(itemMeta);
        }
        return itemStack2;
    }
}

