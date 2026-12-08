/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.inventory.ClickType
 */
package xyz.spaceio.AdvancedOreGen.GUI;

import org.bukkit.event.inventory.ClickType;
import xyz.spaceio.AdvancedOreGen.GUI.Gui;

public class ActionData {
    Gui.ActionType at;
    Object obj;
    ClickType ct;

    public ActionData(Gui.ActionType actionType, Object object) {
        this.obj = object;
        this.at = actionType;
    }

    public ActionData(Gui.ActionType actionType, Object object, ClickType clickType) {
        this.obj = object;
        this.at = actionType;
        this.ct = clickType;
    }
}

