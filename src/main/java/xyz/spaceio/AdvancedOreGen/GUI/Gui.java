/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 */
package xyz.spaceio.AdvancedOreGen.GUI;

import java.util.HashMap;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import xyz.spaceio.AdvancedOreGen.GUI.ActionData;
import xyz.spaceio.AdvancedOreGen.GUI.GuiFactory;

public class Gui {
    Inventory inv;
    HashMap<Integer, List<ActionData>> actions = new HashMap();
    boolean removed = false;
    GuiFactory gf;

    public Gui(String string, int n, GuiFactory guiFactory) {
        this.inv = Bukkit.createInventory(null, (int)n, (String)string);
        this.gf = guiFactory;
        guiFactory.registerGui(this);
    }

    public void clear() {
        this.inv.clear();
    }

    public void addItem(ItemStack itemStack, int n, List<ActionData> list) {
        this.inv.setItem(n, itemStack);
        this.actions.put(n, list);
    }

    public void open(Player player) {
        player.openInventory(this.inv);
    }

    private void performAction(ActionData actionData, Player player) {
        switch (actionData.at) {
            case run_command_player: {
                String string = (String)actionData.obj;
                player.performCommand(string);
                break;
            }
            case open_gui: {
                Gui gui = (Gui)actionData.obj;
                gui.open(player);
                break;
            }
            case msg: {
                String string = (String)actionData.obj;
                player.sendMessage(string);
                break;
            }
            case close_inv: {
                player.closeInventory();
                break;
            }
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent inventoryClickEvent) {
        System.out.println("test");
    }

    public void remove() {
        this.removed = true;
    }

    public void show(Player player) {
        player.openInventory(this.inv);
    }

    public void onInteract(InventoryClickEvent inventoryClickEvent) {
        if (this.removed) {
            return;
        }
        inventoryClickEvent.setCancelled(true);
        if (this.actions.containsKey(inventoryClickEvent.getSlot()) && this.actions.get(inventoryClickEvent.getSlot()) != null) {
            for (ActionData actionData : this.actions.get(inventoryClickEvent.getSlot())) {
                if (actionData.ct != null) {
                    if (!actionData.ct.equals((Object)inventoryClickEvent.getClick())) continue;
                    this.performAction(actionData, (Player)inventoryClickEvent.getWhoClicked());
                    continue;
                }
                this.performAction(actionData, (Player)inventoryClickEvent.getWhoClicked());
            }
        }
    }

    public static enum ActionType {
        run_command_player,
        run_command_console,
        open_gui,
        msg,
        design,
        close_inv;

    }
}

