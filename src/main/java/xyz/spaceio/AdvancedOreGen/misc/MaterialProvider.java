/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  dev.lone.itemsadder.api.CustomStack
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.enchantments.Enchantment
 *  org.bukkit.inventory.ItemFlag
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package xyz.spaceio.AdvancedOreGen.misc;

import dev.lone.itemsadder.api.CustomStack;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class MaterialProvider {
    public static HashMap<String, Material> itemBlockTranslations = new HashMap();
    static int versionNumber;

    public static void init(int n) {
        versionNumber = n;
        itemBlockTranslations.put("POTATO", MaterialProvider.get("POTATOES", "POTATO"));
        itemBlockTranslations.put("CARROT", MaterialProvider.get("CARROTS", "CARROT"));
        if (n > 8) {
            itemBlockTranslations.put("BEETROOT", MaterialProvider.get("BEETROOTS", "BEETROOT_BLOCK"));
        }
        itemBlockTranslations.put("COCOA", MaterialProvider.get("COCOA", "COCOA"));
    }

    private static boolean useLegacyMaterial() {
        try {
            return versionNumber > 12;
        }
        catch (Exception exception) {
            return false;
        }
    }

    public static boolean hasCustomModelData(ItemStack itemStack) {
        if (itemStack.hasItemMeta() && versionNumber > 13) {
            try {
                return (Boolean)ItemMeta.class.getMethod("hasCustomModelData", new Class[0]).invoke(itemStack.getItemMeta(), new Object[0]);
            }
            catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException exception) {
                exception.printStackTrace();
                return false;
            }
        }
        return false;
    }

    public static int getCustoModelData(ItemStack itemStack) {
        if (itemStack.hasItemMeta() && versionNumber > 13) {
            try {
                if (MaterialProvider.hasCustomModelData(itemStack)) {
                    return (Integer)ItemMeta.class.getMethod("getCustomModelData", new Class[0]).invoke(itemStack.getItemMeta(), new Object[0]);
                }
                return -1;
            }
            catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException exception) {
                exception.printStackTrace();
                return -1;
            }
        }
        return -1;
    }

    public static void setCustomModelData(ItemStack itemStack, int n) {
        if (itemStack.hasItemMeta() && versionNumber > 13) {
            ItemMeta itemMeta = itemStack.getItemMeta();
            try {
                ItemMeta.class.getMethod("setCustomModelData", Integer.class).invoke(itemMeta, n);
            }
            catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException exception) {
                exception.printStackTrace();
            }
            itemStack.setItemMeta(itemMeta);
        }
    }

    public static boolean isCustomItem(ItemStack itemStack) {
        if (!Bukkit.getPluginManager().isPluginEnabled("ItemsAdder")) {
            return false;
        }
        if (itemStack == null || itemStack.getType() == Material.AIR) {
            return false;
        }
        return CustomStack.byItemStack((ItemStack)itemStack) != null;
    }

    public static String getCustomItemName(ItemStack itemStack) {
        if (MaterialProvider.isCustomItem(itemStack)) {
            return CustomStack.byItemStack((ItemStack)itemStack).getNamespacedID();
        }
        return null;
    }

    public static ItemStack getCustomItem(String string) {
        if (!Bukkit.getPluginManager().isPluginEnabled("ItemsAdder")) {
            return null;
        }
        return CustomStack.getInstance((String)string).getItemStack();
    }

    public static Material get(String string) {
        try {
            if (MaterialProvider.useLegacyMaterial() && MaterialProvider.enumContains("LEGACY_" + string)) {
                return Material.valueOf((String)("LEGACY_" + string));
            }
            return Material.valueOf((String)string);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            illegalArgumentException.printStackTrace();
            return null;
        }
    }

    public static Material get(String string, String string2) {
        if (MaterialProvider.useLegacyMaterial()) {
            return Material.valueOf((String)string);
        }
        return Material.valueOf((String)string2);
    }

    private static boolean enumContains(String string) {
        try {
            Material.valueOf((String)string);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return false;
        }
        return true;
    }

    public static Material translateFruitCropsToBlock(Material material) {
        Optional<Map.Entry> optional = itemBlockTranslations.entrySet().stream().filter(entry -> material.name().contains((CharSequence)entry.getKey())).findAny();
        if (optional.isPresent()) {
            return (Material)optional.get().getValue();
        }
        return material;
    }

    public static boolean isCrop(Material material) {
        Optional<Map.Entry> optional = itemBlockTranslations.entrySet().stream().filter(entry -> material.name().contains((CharSequence)entry.getKey())).findAny();
        return optional.isPresent();
    }

    public static boolean isReady(Block block) {
        byte by;
        int n;
        return block.getType().name().contains("COCOA") ? (n = block.getData() >> 2) == 2 : (by = block.getData()) == 7;
    }

    public static ItemStack addGlow(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.addEnchant(Enchantment.LURE, 1, false);
        itemMeta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
}

