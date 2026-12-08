/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 */
package xyz.spaceio.AdvancedOreGen.GUI;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import xyz.spaceio.AdvancedOreGen.GUI.EditGui;
import xyz.spaceio.AdvancedOreGen.Main;
import xyz.spaceio.spacegui.SpaceGUI;
import xyz.spaceio.spacegui.helpers.StackBuilder;
import xyz.spaceio.spaceitem.BiSwitchItem;
import xyz.spaceio.spaceitem.DecorationMaterial;
import xyz.spaceio.spaceitem.SpaceItem;

public class SettingsGUI
extends SpaceGUI {
    public SettingsGUI() {
        BiSwitchItem biSwitchItem;
        this.size(36).title("\u00a7e\u00a7lPlugin Settings").fillBackground(new SpaceItem().setStack(DecorationMaterial.GRAY_STAINED_GLASS_PANE.get()));
        this.addItem(new SpaceItem().setStack(new StackBuilder(Material.WATER_BUCKET).setDisplayname("&bWater-Lava Fix").setLore("&7Prevents ore generation when", "&7water is poured on lava directly").wrapLore().build()), 0);
        BiSwitchItem biSwitchItem2 = new BiSwitchItem(() -> Main.getConfigFile().getBoolean("water-lava-fix", true), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.GREEN_STAINED_GLASS_PANE).setDisplayname("&aEnabled")), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.RED_STAINED_GLASS_PANE).setDisplayname("&cDisabled"))).onEnable((player, clickAction) -> this.setConfigBoolean("water-lava-fix", true)).onDisable((player, clickAction) -> this.setConfigBoolean("water-lava-fix", false));
        this.addItem(biSwitchItem2, 9);
        this.addItem(new SpaceItem().setStack(new StackBuilder(Material.OAK_FENCE).setDisplayname("&6Fence Generator").setLore("&7Generate cobblestone by placing", "&7a fence block instead of lava").wrapLore().build()), 1);
        BiSwitchItem biSwitchItem3 = new BiSwitchItem(() -> Main.getConfigFile().getBoolean("fence-generator-enabled", false), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.GREEN_STAINED_GLASS_PANE).setDisplayname("&aEnabled")), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.RED_STAINED_GLASS_PANE).setDisplayname("&cDisabled"))).onEnable((player, clickAction) -> this.setConfigBoolean("fence-generator-enabled", true)).onDisable((player, clickAction) -> this.setConfigBoolean("fence-generator-enabled", false));
        this.addItem(biSwitchItem3, 10);
        this.addItem(new SpaceItem().setStack(new StackBuilder(Material.REDSTONE).setDisplayname("&cFast Generators").setLore("&7Allow fast generators", "&7(when obsidian is created)").wrapLore().build()), 2);
        BiSwitchItem biSwitchItem4 = new BiSwitchItem(() -> Main.getConfigFile().getBoolean("allow-fast-generators", false), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.GREEN_STAINED_GLASS_PANE).setDisplayname("&aEnabled")), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.RED_STAINED_GLASS_PANE).setDisplayname("&cDisabled"))).onEnable((player, clickAction) -> this.setConfigBoolean("allow-fast-generators", true)).onDisable((player, clickAction) -> this.setConfigBoolean("allow-fast-generators", false));
        this.addItem(biSwitchItem4, 11);
        try {
            this.addItem(new SpaceItem().setStack(new StackBuilder(Material.BASALT).setDisplayname("&8Basalt Generator").setLore("&7Enable custom blocks for", "&7the basalt generator").wrapLore().build()), 3);
            biSwitchItem = new BiSwitchItem(() -> Main.getConfigFile().getBoolean("enable-basalt-generator", false), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.GREEN_STAINED_GLASS_PANE).setDisplayname("&aEnabled")), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.RED_STAINED_GLASS_PANE).setDisplayname("&cDisabled"))).onEnable((player, clickAction) -> this.setConfigBoolean("enable-basalt-generator", true)).onDisable((player, clickAction) -> this.setConfigBoolean("enable-basalt-generator", false));
            this.addItem(biSwitchItem, 12);
        }
        catch (NoSuchFieldError noSuchFieldError) {
            // empty catch block
        }
        this.addItem(new SpaceItem().setStack(new StackBuilder(Material.GRASS_BLOCK).setDisplayname("&aOwn Island Only").setLore("&7/generator command can only", "&7be used on own island").wrapLore().build()), 4);
        biSwitchItem = new BiSwitchItem(() -> Main.getConfigFile().getBoolean("show-generator-only-on-own-island", true), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.GREEN_STAINED_GLASS_PANE).setDisplayname("&aEnabled")), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.RED_STAINED_GLASS_PANE).setDisplayname("&cDisabled"))).onEnable((player, clickAction) -> this.setConfigBoolean("show-generator-only-on-own-island", true)).onDisable((player, clickAction) -> this.setConfigBoolean("show-generator-only-on-own-island", false));
        this.addItem(biSwitchItem, 13);
        this.addItem(new SpaceItem().setStack(new StackBuilder(Material.GOLD_INGOT).setDisplayname("&6Generator Shop").setLore("&7Allow players to purchase", "&7locked generators (requires Vault)").wrapLore().build()), 5);
        BiSwitchItem biSwitchItem5 = new BiSwitchItem(() -> Main.getConfigFile().getBoolean("generator-shop-enabled", false), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.GREEN_STAINED_GLASS_PANE).setDisplayname("&aEnabled")), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.RED_STAINED_GLASS_PANE).setDisplayname("&cDisabled"))).onEnable((player, clickAction) -> this.setConfigBoolean("generator-shop-enabled", true)).onDisable((player, clickAction) -> this.setConfigBoolean("generator-shop-enabled", false));
        this.addItem(biSwitchItem5, 14);
        this.addItem(new SpaceItem().setStack(new StackBuilder(Material.OAK_DOOR).setDisplayname("&eBack").build()).addAction((player, clickAction) -> EditGui.open(player)), 26);
    }

    private void setConfigBoolean(String string, boolean bl) {
        Main.getConfigFile().set(string, (Object)bl);
        Main.getInstance().saveConfig();
    }

    public static void openFor(Player player) {
        SettingsGUI settingsGUI = new SettingsGUI();
        settingsGUI.build(player);
        settingsGUI.open(player);
    }
}

