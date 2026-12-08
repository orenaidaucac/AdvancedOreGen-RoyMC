/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.ClickType
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package xyz.spaceio.AdvancedOreGen.GUI;

import java.util.ArrayList;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.spaceio.AdvancedOreGen.GUI.ActionData;
import xyz.spaceio.AdvancedOreGen.GUI.Gui;
import xyz.spaceio.AdvancedOreGen.GeneratorConfig;
import xyz.spaceio.AdvancedOreGen.ItemFactory;
import xyz.spaceio.AdvancedOreGen.Main;
import xyz.spaceio.AdvancedOreGen.misc.MaterialProvider;

public class EditGui {
    public static Gui gui;
    private static Material[] materialDisplayList;
    public static boolean changingOrder;

    public static Material[] getMaterialDisplayList() {
        return materialDisplayList;
    }

    public static void setMaterialDisplayList(Material[] materialArray) {
        materialDisplayList = materialArray;
    }

    public static void update() {
        Material material;
        GeneratorConfig generatorConfig2;
        int n;
        int n2 = 9;
        for (n = 9; n < 54; n += 9) {
            if (Main.getGeneratorManager().list.size() >= n) continue;
            n2 = n;
            break;
        }
        gui = new Gui("\u00a7a\u00a7lChoose a generator!", n2, Main.getGuiFactory());
        gui.clear();
        n = 0;
        for (GeneratorConfig generatorConfig2 : Main.getGeneratorManager().list) {
            int n3 = n;
            material = generatorConfig2.getIconItem();
            if (Main.getConfigFile().contains("afk-generator-name") && generatorConfig2.getName().equals(Main.getConfigFile().getString("afk-generator-name"))) {
                n3 = 7;
                material = Material.GLASS;
            }
            ArrayList<ActionData> arrayList = new ArrayList<ActionData>();
            arrayList.add(new ActionData(Gui.ActionType.run_command_player, "oregen generator remove " + generatorConfig2.getName(), ClickType.RIGHT));
            arrayList.add(new ActionData(Gui.ActionType.run_command_player, "oregen edit", ClickType.RIGHT));
            arrayList.add(new ActionData(Gui.ActionType.run_command_player, "oregen edit " + generatorConfig2.getName(), ClickType.LEFT));
            ItemStack itemStack = new ItemStack(material);
            ArrayList<String> arrayList2 = new ArrayList<String>();
            arrayList2.add("\u00a7cBlocks to generate: \u00a7r" + (generatorConfig2.getItemList() != null ? generatorConfig2.getItemList().size() : 0));
            arrayList2.add("\u00a7cPermission: \u00a7r" + generatorConfig2.getPermission());
            arrayList2.add("\u00a7cUnlock island level: \u00a7r" + generatorConfig2.getUnlock_islandLevel());
            arrayList2.add("\u00a7cRight-Click: \u00a7eremove generator");
            ItemMeta itemMeta = itemStack.getItemMeta();
            itemMeta.setLore(arrayList2);
            itemMeta.setDisplayName("\u00a7e" + generatorConfig2.getName());
            itemStack.setItemMeta(itemMeta);
            gui.addItem(itemStack, n3, arrayList);
            ++n;
        }
        ArrayList arrayList = new ArrayList();
        arrayList.add(new ActionData(Gui.ActionType.run_command_player, "oregen generator add default oregen.default 0"));
        arrayList.add(new ActionData(Gui.ActionType.run_command_player, "oregen edit"));
        generatorConfig2 = ItemFactory.createItem(MaterialProvider.get("WOOD_BUTTON"), 1, (byte)0, "\u00a7eAdd generator", "\u00a77adds a new generator to the gui", "\u00a77but you need to change the name after created");
        gui.addItem((ItemStack)generatorConfig2, n2 - 1, arrayList);
        ArrayList<ActionData> arrayList3 = new ArrayList<ActionData>();
        arrayList3.add(new ActionData(Gui.ActionType.run_command_player, "oregen settings"));
        material = ItemFactory.createItem(Material.COMPARATOR, 1, (byte)0, "\u00a7ePlugin Settings", "\u00a77Toggle global plugin options");
        gui.addItem((ItemStack)material, n2 - 2, arrayList3);
    }

    public static void open(Player player) {
        EditGui.update();
        gui.open(player);
    }

    static {
        materialDisplayList = new Material[]{Material.COBBLESTONE, Material.IRON_ORE, Material.GOLD_ORE, Material.DIAMOND_ORE, Material.LAPIS_ORE, Material.IRON_BLOCK, Material.GOLD_BLOCK, Material.DIAMOND_BLOCK};
        changingOrder = false;
    }
}

