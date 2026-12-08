/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.configuration.serialization.ConfigurationSerializable
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package xyz.spaceio.spaceitem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.bukkit.Material;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.spaceio.spacegui.helpers.StackBuilder;
import xyz.spaceio.spaceitem.ClickAction;

public class SpaceItem
implements ConfigurationSerializable {
    private ItemStack itemStack;
    protected List<BiConsumer<Player, ClickAction>> actions = new ArrayList<BiConsumer<Player, ClickAction>>();
    private String label;
    private Function<Player, Object>[] format;
    private Supplier<ItemStack> dynamicItemstack;
    private ItemStack formattedItem;

    public SpaceItem setStack(ItemStack itemStack) {
        this.itemStack = itemStack;
        return this;
    }

    public SpaceItem setStack(Supplier<ItemStack> supplier) {
        this.dynamicItemstack = supplier;
        return this;
    }

    public SpaceItem setStack(StackBuilder stackBuilder) {
        this.setStack(stackBuilder.build());
        return this;
    }

    public SpaceItem setStack(Material material) {
        StackBuilder stackBuilder = new StackBuilder(material);
        this.setStack(stackBuilder);
        return this;
    }

    public void formatLore(Object ... objectArray) {
        if (this.itemStack.hasItemMeta() && this.itemStack.getItemMeta().hasLore()) {
            String string = this.itemStack.getItemMeta().getLore().stream().collect(Collectors.joining(".###."));
            String string2 = String.format(string, objectArray);
            ItemMeta itemMeta = this.itemStack.getItemMeta();
            itemMeta.setLore(Arrays.stream(string2.split(".###.")).collect(Collectors.toList()));
            this.itemStack.setItemMeta(itemMeta);
        }
    }

    public SpaceItem addAction(BiConsumer<Player, ClickAction> biConsumer) {
        this.actions.add(biConsumer);
        return this;
    }

    public SpaceItem clearActions() {
        this.actions.clear();
        return this;
    }

    public void performActions(Player player, ClickAction clickAction) {
        this.actions.forEach(biConsumer -> biConsumer.accept(player, clickAction));
    }

    public ItemStack getFormatted(Player player) {
        if (this.format != null && this.itemStack.hasItemMeta() && this.itemStack.getItemMeta().hasDisplayName()) {
            ItemMeta itemMeta = this.itemStack.getItemMeta();
            Object[] objectArray = Arrays.stream(this.format).map(function -> function.apply(player)).toArray(Object[]::new);
            itemMeta.setDisplayName(String.format(itemMeta.getDisplayName(), objectArray));
            ItemStack itemStack = this.itemStack.clone();
            itemStack.setItemMeta(itemMeta);
            return itemStack;
        }
        return this.getItemStack();
    }

    public void format(Player player) {
        this.formattedItem = this.getFormatted(player);
    }

    public ItemStack getItemStack() {
        if (this.dynamicItemstack != null) {
            return this.dynamicItemstack.get();
        }
        return this.itemStack;
    }

    public ItemStack getFormattedItemStack() {
        return this.formattedItem;
    }

    public String getLabel() {
        return this.label;
    }

    public SpaceItem setLabel(String string) {
        this.label = string;
        return this;
    }

    public SpaceItem setFormat(Function<Player, Object>[] functionArray) {
        this.format = functionArray;
        return this;
    }

    public SpaceItem setFormat(Function<Player, Object> function) {
        Function[] functionArray = new Function[]{function};
        return this.setFormat(functionArray);
    }

    public Supplier<ItemStack> getDynamicStack() {
        return this.dynamicItemstack;
    }

    public static SpaceItem deserialize(Map<String, Object> map) {
        return new SpaceItem().setStack((ItemStack)map.get("itemstack")).setLabel((String)map.get("label"));
    }

    public static SpaceItem valueOf(Map<String, Object> map) {
        return SpaceItem.deserialize(map);
    }

    public Map<String, Object> serialize() {
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        hashMap.put("label", this.label);
        hashMap.put("itemstack", this.itemStack);
        return hashMap;
    }
}

