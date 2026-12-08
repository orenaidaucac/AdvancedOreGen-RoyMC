/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 */
package xyz.spaceio.AdvancedOreGen.GUI;

import org.bukkit.Material;
import xyz.spaceio.AdvancedOreGen.GeneratorConfig;
import xyz.spaceio.spacegui.SpaceGUI;
import xyz.spaceio.spacegui.helpers.StackBuilder;
import xyz.spaceio.spaceitem.BiSwitchItem;
import xyz.spaceio.spaceitem.DecorationMaterial;
import xyz.spaceio.spaceitem.SpaceItem;

public class ConditionsGUI
extends SpaceGUI {
    public ConditionsGUI(GeneratorConfig generatorConfig) {
        this.size(27).title("\u00a7eSpecial conditions").fillBackground(new SpaceItem().setStack(DecorationMaterial.LIGHT_BLUE_STAINED_GLASS_PANE.get()));
        this.addItem(new SpaceItem().setStack(new StackBuilder(Material.COBBLESTONE).setDisplayname("&2Cobblestone Generator").setLore("&eSelect this generator configuration whenever a cobblestone would normally form (Floating Lava touches floating Water)").wrapLore().build()), 0);
        BiSwitchItem biSwitchItem = new BiSwitchItem(() -> generatorConfig.isReplaceCobblestone(), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.GREEN_STAINED_GLASS_PANE).setDisplayname("&aEnabled")), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.RED_STAINED_GLASS_PANE).setDisplayname("&cDisabled"))).onEnable((player, clickAction) -> generatorConfig.setReplaceCobblestone(true)).onDisable((player, clickAction) -> generatorConfig.setReplaceCobblestone(false));
        this.addItem(biSwitchItem, 9);
        try {
            this.addItem(new SpaceItem().setStack(new StackBuilder(Material.BASALT).setDisplayname("&2Basalt Generator").setLore("&eSelect this generator configuration whenever a basalt block would normally form (Soul Soil, Blue Ice and Lava). Requires: Basalt generator enabled in config.").wrapLore().build()), 1);
            BiSwitchItem biSwitchItem2 = new BiSwitchItem(() -> generatorConfig.isReplaceBasalt(), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.GREEN_STAINED_GLASS_PANE).setDisplayname("&aEnabled")), new SpaceItem().setStack(new StackBuilder(DecorationMaterial.RED_STAINED_GLASS_PANE).setDisplayname("&cDisabled"))).onEnable((player, clickAction) -> generatorConfig.setReplaceBasalt(true)).onDisable((player, clickAction) -> generatorConfig.setReplaceBasalt(false));
            this.addItem(biSwitchItem2, 10);
        }
        catch (NoSuchFieldError noSuchFieldError) {
            // empty catch block
        }
    }
}

