/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.md_5.bungee.api.ChatColor
 *  org.apache.commons.lang.WordUtils
 *  org.bukkit.Material
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package xyz.spaceio.spacegui.helpers;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.md_5.bungee.api.ChatColor;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.spaceio.spacegui.helpers.CustomHeads;
import xyz.spaceio.spaceitem.DecorationMaterial;

public class StackBuilder {
    private Material type;
    private int amount = 1;
    private byte data = 0;
    private String displayname;
    private List<String> lore;
    private boolean formatColorCodes = true;
    private DecorationMaterial decorationMaterial;
    private CustomHeads.CustomHead customHead;

    public StackBuilder(Material material) {
        this.type = material;
    }

    public StackBuilder(DecorationMaterial decorationMaterial) {
        this.decorationMaterial = decorationMaterial;
    }

    public StackBuilder(CustomHeads.CustomHead customHead) {
        this.customHead = customHead;
    }

    public StackBuilder setAmount(int n) {
        this.amount = n;
        return this;
    }

    public StackBuilder setDisplayname(String string) {
        this.displayname = string;
        return this;
    }

    public StackBuilder setLore(List<String> list, Object object) {
        return this.setLore(list.stream().map(string -> String.format(string, object)).collect(Collectors.toList()));
    }

    public StackBuilder setLore(List<String> list) {
        this.lore = new LinkedList<String>(list);
        return this;
    }

    public StackBuilder setLore(String ... stringArray) {
        this.setLore(Arrays.asList(stringArray));
        return this;
    }

    public StackBuilder addToLore(String ... stringArray) {
        for (String string : stringArray) {
            this.lore.add(string);
        }
        return this;
    }

    public StackBuilder wrapLore() {
        List list = this.lore.stream().map(string -> WordUtils.wrap((String)string, (int)32).split(System.lineSeparator())).flatMap(Arrays::stream).collect(Collectors.toList());
        String string2 = "";
        Pattern pattern = Pattern.compile("([&\u00a7].)(?!.*[&\u00a7].)");
        int n = 0;
        for (String string3 : list) {
            Matcher matcher;
            if (string2.length() > 0) {
                string3 = string2 + string3;
                list.set(n, string3);
            }
            if ((matcher = pattern.matcher(string3)).find()) {
                string2 = matcher.group();
            }
            ++n;
        }
        this.lore = list;
        return this;
    }

    public StackBuilder setDoFormatColorCodes(boolean bl) {
        this.formatColorCodes = bl;
        return this;
    }

    public ItemStack build() {
        ItemStack itemStack;
        if (this.customHead != null) {
            itemStack = this.customHead.get();
        } else if (this.decorationMaterial != null) {
            itemStack = this.decorationMaterial.get();
        } else {
            itemStack = new ItemStack(this.type, this.amount);
            if (this.data != 0) {
                itemStack = new ItemStack(this.type, this.amount, (short)this.data);
            }
        }
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (this.displayname != null) {
            if (this.formatColorCodes) {
                this.displayname = ChatColor.translateAlternateColorCodes((char)'&', (String)this.displayname);
            }
            itemMeta.setDisplayName(this.displayname);
        }
        if (this.lore != null) {
            if (this.formatColorCodes) {
                this.lore = this.lore.stream().map(string -> ChatColor.translateAlternateColorCodes((char)'&', (String)string)).collect(Collectors.toList());
            }
            itemMeta.setLore(this.lore);
        }
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
}

