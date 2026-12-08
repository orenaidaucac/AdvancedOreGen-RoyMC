/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package xyz.spaceio.AdvancedOreGen.GUI;

import java.util.ArrayList;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.spaceio.AdvancedOreGen.GUI.Gui;
import xyz.spaceio.AdvancedOreGen.GeneratorConfig;
import xyz.spaceio.AdvancedOreGen.GeneratorItem;
import xyz.spaceio.AdvancedOreGen.Main;
import xyz.spaceio.AdvancedOreGen.misc.MaterialProvider;

public class DisplayGeneratorGUI {
    public Gui gui;

    public DisplayGeneratorGUI(GeneratorConfig generatorConfig) {
        this.gui = new Gui("\u00a72Generator: " + generatorConfig.getName(), this.getMinSize(generatorConfig.getItemList().size()), Main.getGuiFactory());
        this.buildGUI(generatorConfig);
    }

    public void updateGUI(GeneratorConfig generatorConfig) {
        this.gui = new Gui("\u00a72Generator: " + generatorConfig.getName(), this.getMinSize(generatorConfig.getItemList().size()), Main.getGuiFactory());
        this.buildGUI(generatorConfig);
    }

    private void buildGUI(GeneratorConfig generatorConfig) {
        int n = 9;
        for (GeneratorItem generatorItem : generatorConfig.getItemList()) {
            if (generatorItem == null || generatorItem.getName() == null) continue;
            ItemStack itemStack = this.getFormattedItem(MaterialProvider.get(generatorItem.getName()), generatorItem.getDamage(), generatorItem.getChance());
            this.gui.addItem(itemStack, n, null);
            ++n;
        }
        ItemStack itemStack = new ItemStack(MaterialProvider.get("STAINED_GLASS_PANE"), 1, 7);
        for (int i = 0; i < 9; ++i) {
            this.gui.addItem(itemStack, i, null);
            this.gui.addItem(itemStack, this.gui.inv.getSize() - i - 1, null);
        }
    }

    private int getMinSize(int n) {
        int n2 = 9;
        for (int i = 9; i < 54; i += 9) {
            if (n - 1 >= i) continue;
            n2 = i;
            break;
        }
        return n2 + 18;
    }

    private ItemStack getFormattedItem(Material material, byte by, double d) {
        ItemStack itemStack = new ItemStack(material, 1, (short)by);
        ItemMeta itemMeta = itemStack.getItemMeta();
        ArrayList<String> arrayList = new ArrayList<String>();
        arrayList.add("\u00a72Chance: \u00a7a" + d + " \u00a72%");
        itemMeta.setLore(arrayList);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
}

