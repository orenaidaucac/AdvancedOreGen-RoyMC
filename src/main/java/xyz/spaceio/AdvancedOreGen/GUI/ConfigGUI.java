/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  dev.lone.itemsadder.api.ItemsAdder
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event$Result
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.ClickType
 *  org.bukkit.event.inventory.InventoryAction
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryOpenEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package xyz.spaceio.AdvancedOreGen.GUI;

import dev.lone.itemsadder.api.ItemsAdder;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import net.wesjd.anvilgui.AnvilGUI;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.spaceio.AdvancedOreGen.GUI.ConditionsGUI;
import xyz.spaceio.AdvancedOreGen.GUI.EditGui;
import xyz.spaceio.AdvancedOreGen.GeneratorConfig;
import xyz.spaceio.AdvancedOreGen.GeneratorItem;
import xyz.spaceio.AdvancedOreGen.ItemFactory;
import xyz.spaceio.AdvancedOreGen.Main;
import xyz.spaceio.AdvancedOreGen.misc.MaterialProvider;
import xyz.spaceio.spacegui.ItemPane;
import xyz.spaceio.spacegui.SpaceGUI;
import xyz.spaceio.spaceitem.SpaceItem;

public class ConfigGUI
implements Listener {
    private int size = 54;
    private int EXIT_DOOR_SLOT;
    private int CHANGE_PERMISSION_SLOT = this.size - 8;
    private int CHANGE_LEVEL_SLOT = this.size - 7;
    private int CHANGE_NAME_SLOT = this.size - 3;
    private int CHANGE_GENERATOR_ICON_SLOT = this.size - 9;
    private int EDIT_CONDITIONS_SLOT = this.size - 2;
    private int CHANGE_PRICE_SLOT = this.size - 6;
    private ItemStack unlockLevelIs = ItemFactory.createItem(MaterialProvider.get("EXP_BOTTLE"), 1, (byte)0, "\u00a7eSet unlock island level", "\u00a77Island level required to unlock", "\u00a7cCurrent: \u00a7f%level%");
    private ItemStack permissionIs = ItemFactory.createItem(MaterialProvider.get("PAPER"), 1, (byte)0, "\u00a7eSet permission", "\u00a77Permission required to unlock", "\u00a7cCurrent: \u00a7f%permission%");
    private ItemStack nameIs = ItemFactory.createItem(MaterialProvider.get("NAME_TAG"), 1, (byte)0, "\u00a7eSet name", "\u00a77Internal name of this generator", "\u00a7cCurrent: \u00a7f%name%");
    private ItemStack iconIs = ItemFactory.createItem(MaterialProvider.get("YELLOW_FLOWER"), 1, (byte)0, "\u00a7eSet icon", "\u00a77Item displayed in the generator GUI", "\u00a7cCurrent: \u00a7f%name%");
    private ItemStack setConditions = ItemFactory.createItem(MaterialProvider.get("LAVA_BUCKET"), 1, (byte)0, "\u00a7eChange special conditions", "\u00a77Configure world or biome restrictions");
    private ItemStack priceIs = ItemFactory.createItem(Material.GOLD_INGOT, 1, (byte)0, "\u00a7eSet price", "\u00a77Price to purchase this generator", "\u00a77Requires shop in global settings", "\u00a7cCurrent: \u00a7f%price%");
    DecimalFormat decimalFormat = new DecimalFormat("#.##");
    HashMap<String, Inventory> lastInventory = new HashMap();
    HashMap<String, GeneratorItem> editing = new HashMap();

    public void open(Player player, GeneratorConfig generatorConfig) {
        Inventory inventory = Bukkit.createInventory(null, (int)this.size, (String)("\u00a7cEditing generator \u00a7a" + generatorConfig.getName()));
        for (int i = 0; i < 9; ++i) {
            ItemStack itemStack = new ItemStack(MaterialProvider.get("STAINED_GLASS_PANE"), 1, 10);
            ItemMeta itemMeta = itemStack.getItemMeta();
            itemMeta.setDisplayName("\u00a7r");
            itemStack.setItemMeta(itemMeta);
            inventory.setItem(this.size - 9 + i, itemStack);
        }
        inventory.setItem(this.CHANGE_LEVEL_SLOT, ItemFactory.setVar(this.unlockLevelIs, "%level%", "" + generatorConfig.getUnlock_islandLevel()));
        inventory.setItem(this.CHANGE_PERMISSION_SLOT, ItemFactory.setVar(this.permissionIs, "%permission%", "" + generatorConfig.getPermission()));
        inventory.setItem(this.CHANGE_NAME_SLOT, ItemFactory.setVar(this.nameIs, "%name%", "" + generatorConfig.getName()));
        inventory.setItem(this.CHANGE_GENERATOR_ICON_SLOT, ItemFactory.setVar(this.iconIs, "%name%", generatorConfig.getIconItem().name()));
        inventory.setItem(this.EDIT_CONDITIONS_SLOT, this.setConditions);
        inventory.setItem(this.CHANGE_PRICE_SLOT, ItemFactory.setVar(this.priceIs, "%price%", this.decimalFormat.format(generatorConfig.getPrice())));
        ItemStack itemStack = ItemFactory.createItem(MaterialProvider.get("WOOD_DOOR"), 1, (byte)0, "\u00a7eBack to generator selector");
        this.EXIT_DOOR_SLOT = this.size - 1;
        inventory.setItem(this.EXIT_DOOR_SLOT, itemStack);
        double d = 0.0;
        int n = 0;
        for (GeneratorItem generatorItem : generatorConfig.getItemList()) {
            ItemStack itemStack2 = this.getFormattedItem(generatorItem);
            inventory.setItem(n, itemStack2);
            ++n;
            d += generatorItem.getChance();
        }
        this.updateInfoItem(inventory, d);
        player.openInventory(inventory);
        this.lastInventory.put(player.getName(), inventory);
    }

    public ItemStack getFormattedItem(GeneratorItem generatorItem) {
        Material material = Material.getMaterial((String)generatorItem.getName());
        byte by = generatorItem.getDamage();
        double d = generatorItem.getChance();
        ItemStack itemStack = new ItemStack(material, 1, (short)by);
        if (generatorItem.getCustomItemName() != null) {
            itemStack = MaterialProvider.getCustomItem(generatorItem.getCustomItemName());
        }
        ItemMeta itemMeta = itemStack.getItemMeta();
        ArrayList<String> arrayList = new ArrayList<String>();
        arrayList.add("\u00a72Chance: \u00a7a" + this.decimalFormat.format(d));
        arrayList.add(" ");
        arrayList.add("\u00a7cLeft-Click: \u00a7eset chance");
        arrayList.add("\u00a7cRight-Click: \u00a7eremove block");
        itemMeta.setLore(arrayList);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public void updateInfoItem(Inventory inventory, double d) {
        ItemStack itemStack = new ItemStack(Material.EMERALD);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName("\u00a7eTotal chance");
        ArrayList<String> arrayList = new ArrayList<String>();
        arrayList.add("\u00a7ePercentage: \u00a7r" + this.decimalFormat.format(d) + "%");
        arrayList.add("\u00a77This value should be at 100%");
        arrayList.add("\u00a77to get the best result!");
        itemMeta.setLore(arrayList);
        itemStack.setItemMeta(itemMeta);
        inventory.setItem(this.size - 5, itemStack);
    }

    public void updateItems(Inventory inventory, GeneratorConfig generatorConfig) {
        double d = 0.0;
        for (int i = 0; i < this.size - 9; ++i) {
            Object object;
            ItemStack itemStack = inventory.getItem(i);
            if (itemStack == null || itemStack.getType() == Material.AIR || itemStack.getType() == MaterialProvider.get("STAINED_GLASS_PANE") || itemStack.getType() == MaterialProvider.get("GOLD_NUGGET") || itemStack.getType() == Material.GOLD_INGOT) continue;
            itemStack.setAmount(1);
            if (!(itemStack.getType().isBlock() || Bukkit.getPluginManager().isPluginEnabled("ItemsAdder") && ItemsAdder.isCustomItem((ItemStack)itemStack))) {
                inventory.setItem(i, new ItemStack(Material.AIR));
                generatorConfig.removeItem(itemStack.getType(), (byte)itemStack.getDurability());
                continue;
            }
            GeneratorItem generatorItem = generatorConfig.getItem(itemStack.getType(), (byte)itemStack.getDurability(), MaterialProvider.getCustomItemName(itemStack));
            if (generatorItem != null) {
                object = this.getFormattedItem(generatorItem);
                d += generatorItem.getChance();
                inventory.setItem(i, (ItemStack)object);
                continue;
            }
            if (itemStack.getType() == null) continue;
            object = generatorConfig.addItem(itemStack.getType(), (byte)itemStack.getDurability(), 0.0);
            if (MaterialProvider.isCustomItem(itemStack)) {
                ((GeneratorItem)object).setCustomItemName(MaterialProvider.getCustomItemName(itemStack));
            }
            ItemStack itemStack2 = this.getFormattedItem((GeneratorItem)object);
            inventory.setItem(i, itemStack2);
        }
        if (generatorConfig != null && inventory != null) {
            inventory.setItem(this.CHANGE_LEVEL_SLOT, ItemFactory.setVar(this.unlockLevelIs, "%level%", "" + generatorConfig.getUnlock_islandLevel()));
            inventory.setItem(this.CHANGE_PERMISSION_SLOT, ItemFactory.setVar(this.permissionIs, "%permission%", "" + generatorConfig.getPermission()));
            inventory.setItem(this.CHANGE_NAME_SLOT, ItemFactory.setVar(this.nameIs, "%name%", "" + generatorConfig.getName()));
            inventory.setItem(this.CHANGE_GENERATOR_ICON_SLOT, ItemFactory.setVar(this.iconIs, "%name%", generatorConfig.getIconItem().name()));
            inventory.setItem(this.EDIT_CONDITIONS_SLOT, this.setConditions);
            inventory.setItem(this.CHANGE_PRICE_SLOT, ItemFactory.setVar(this.priceIs, "%price%", this.decimalFormat.format(generatorConfig.getPrice())));
        }
        this.updateInfoItem(inventory, d);
    }

    @EventHandler
    public void inventoryOpen(InventoryOpenEvent inventoryOpenEvent) {
        String string;
        GeneratorConfig generatorConfig;
        if (inventoryOpenEvent.getView().getTitle().contains("\u00a7cEditing generator \u00a7a") && (generatorConfig = Main.getGeneratorManager().generators.get(string = inventoryOpenEvent.getView().getTitle().split("\u00a7a")[1])) != null) {
            this.updateItems(inventoryOpenEvent.getInventory(), generatorConfig);
        }
    }

    @EventHandler
    public void onClick(final InventoryClickEvent inventoryClickEvent) {
        if (inventoryClickEvent.getView().getTopInventory() != null && inventoryClickEvent.getInventory() != null && !inventoryClickEvent.getView().getTopInventory().equals(inventoryClickEvent.getInventory())) {
            return;
        }
        if (inventoryClickEvent.getView().getTitle().contains("\u00a7cEditing generator \u00a7a")) {
            Object object;
            String string = inventoryClickEvent.getView().getTitle().split("\u00a7a")[1];
            Player player3 = (Player)inventoryClickEvent.getWhoClicked();
            final GeneratorConfig generatorConfig = Main.getGeneratorManager().generators.get(string);
            this.updateItems(inventoryClickEvent.getInventory(), generatorConfig);
            if (inventoryClickEvent.getAction() == InventoryAction.NOTHING) {
                return;
            }
            if (inventoryClickEvent.getSlot() == this.EXIT_DOOR_SLOT) {
                player3.closeInventory();
                EditGui.open(player3);
            }
            if (inventoryClickEvent.getSlot() == this.CHANGE_LEVEL_SLOT) {
                new AnvilGUI.Builder().onClick((Integer n, AnvilGUI.StateSnapshot stateSnapshot) -> {
                    Player player = stateSnapshot.getPlayer();
                    String string = stateSnapshot.getText();
                    try {
                        Integer.parseInt(string);
                    }
                    catch (Exception exception) {
                        player.sendMessage("\u00a7cPlease enter a valid integer!");
                        return Collections.singletonList(AnvilGUI.ResponseAction.replaceInputText("\u00a7cPlease enter a valid integer!"));
                    }
                    generatorConfig.setUnlock_islandLevel(Integer.parseInt(string));
                    player.sendMessage("\u00a7aChanged unlock island level to \u00a7c" + string);
                    return Collections.singletonList(AnvilGUI.ResponseAction.openInventory(inventoryClickEvent.getInventory()));
                }).onClose(stateSnapshot -> Bukkit.getScheduler().runTask(Main.getInstance(), () -> stateSnapshot.getPlayer().openInventory(inventoryClickEvent.getInventory()))).text(generatorConfig.getUnlock_islandLevel() + "").title("Set level").plugin(Main.getInstance()).open((Player)inventoryClickEvent.getWhoClicked());
            }
            if (inventoryClickEvent.getSlot() == this.CHANGE_PERMISSION_SLOT) {
                new AnvilGUI.Builder().onClick((Integer n, AnvilGUI.StateSnapshot stateSnapshot) -> {
                    Player player = stateSnapshot.getPlayer();
                    String string = stateSnapshot.getText();
                    generatorConfig.setPermission(string);
                    player.sendMessage("\u00a7aChanged permission to \u00a7c" + string);
                    return AnvilGUI.Response.openInventory(inventoryClickEvent.getInventory());
                }).onClose(stateSnapshot -> Bukkit.getScheduler().runTask(Main.getInstance(), () -> stateSnapshot.getPlayer().openInventory(inventoryClickEvent.getInventory()))).text(generatorConfig.getPermission()).title("Set permission").plugin(Main.getInstance()).open((Player)inventoryClickEvent.getWhoClicked());
            }
            if (inventoryClickEvent.getSlot() == this.CHANGE_NAME_SLOT) {
                new AnvilGUI.Builder().onClick((Integer n, AnvilGUI.StateSnapshot stateSnapshot) -> {
                    Player player2 = stateSnapshot.getPlayer();
                    String string = stateSnapshot.getText();
                    String string2 = string.replaceAll(" ", "_");
                    Main.getGeneratorManager().changeName(generatorConfig, string2);
                    player2.sendMessage("\u00a7aChanged name to \u00a7c" + string2);
                    player2.closeInventory();
                    Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> Main.getConfigGUI().open(player3, generatorConfig), 10L);
                    return AnvilGUI.Response.text("");
                }).onClose(stateSnapshot -> Bukkit.getScheduler().runTask(Main.getInstance(), () -> stateSnapshot.getPlayer().openInventory(inventoryClickEvent.getInventory()))).text(generatorConfig.getName()).title("Set name").plugin(Main.getInstance()).open((Player)inventoryClickEvent.getWhoClicked());
            }
            if (inventoryClickEvent.getSlot() == this.CHANGE_GENERATOR_ICON_SLOT) {
                object = new SpaceGUI().title("\u00a7cPut an item in to change the icon").size(36);
                ((ItemPane)object).fillBackground(new SpaceItem().setStack(new ItemStack(Material.RED_STAINED_GLASS_PANE)));
                ((ItemPane)object).addItem(new SpaceItem().setStack(new ItemStack(Material.AIR)).addAction((player, clickAction) -> {
                    ItemStack itemStack = clickAction.clickEvent.getCurrentItem();
                    if (clickAction.clickEvent.getCursor() != null && clickAction.clickEvent.getCursor().getType() != Material.AIR) {
                        itemStack = clickAction.clickEvent.getCursor();
                    }
                    if (itemStack != null && itemStack.getType() != Material.AIR) {
                        generatorConfig.setIconItem(itemStack.getType());
                        player.sendMessage("\u00a7cIcon changed to \u00a72" + itemStack.getType().name());
                        player.openInventory(inventoryClickEvent.getInventory());
                    }
                }), 13);
                ((SpaceGUI)object).open(player3);
            }
            if (inventoryClickEvent.getSlot() == this.EDIT_CONDITIONS_SLOT) {
                object = new ConditionsGUI(generatorConfig);
                ((ItemPane)object).addItem(new SpaceItem().setStack(MaterialProvider.get("WOOD_DOOR")).setLabel("&eGo Back").addAction((player2, clickAction) -> this.open(player3, generatorConfig)), 26);
                ((SpaceGUI)object).build(player3);
                ((SpaceGUI)object).open(player3);
            }
            if (inventoryClickEvent.getSlot() == this.CHANGE_PRICE_SLOT) {
                new AnvilGUI.Builder().onClick((Integer n, AnvilGUI.StateSnapshot stateSnapshot) -> {
                    Player player = stateSnapshot.getPlayer();
                    String string = stateSnapshot.getText();
                    try {
                        Double.parseDouble(string);
                    }
                    catch (Exception exception) {
                        player.sendMessage("\u00a7cPlease enter a valid number!");
                        return Collections.singletonList(AnvilGUI.ResponseAction.replaceInputText("\u00a7cPlease enter a valid number!"));
                    }
                    generatorConfig.setPrice(Double.parseDouble(string));
                    player.sendMessage("\u00a7aChanged price to \u00a7c" + string);
                    return Collections.singletonList(AnvilGUI.ResponseAction.openInventory(inventoryClickEvent.getInventory()));
                }).onClose(stateSnapshot -> Bukkit.getScheduler().runTask(Main.getInstance(), () -> stateSnapshot.getPlayer().openInventory(inventoryClickEvent.getInventory()))).text(this.decimalFormat.format(generatorConfig.getPrice())).title("Set price").plugin(Main.getInstance()).open((Player)inventoryClickEvent.getWhoClicked());
            }
            if (inventoryClickEvent.getSlot() > this.size - 10) {
                inventoryClickEvent.setResult(Event.Result.DENY);
                inventoryClickEvent.setCancelled(true);
                return;
            }
            if (inventoryClickEvent.getInventory().getItem(inventoryClickEvent.getSlot()) != null) {
                if (inventoryClickEvent.getClick() == ClickType.RIGHT) {
                    generatorConfig.removeItem(inventoryClickEvent.getInventory().getItem(inventoryClickEvent.getSlot()).getType(), (byte)inventoryClickEvent.getInventory().getItem(inventoryClickEvent.getSlot()).getDurability());
                    inventoryClickEvent.getInventory().setItem(inventoryClickEvent.getSlot(), new ItemStack(Material.AIR));
                    inventoryClickEvent.setResult(Event.Result.DENY);
                    inventoryClickEvent.setCancelled(true);
                    return;
                }
                if (inventoryClickEvent.getClick() == ClickType.LEFT) {
                    object = generatorConfig.getItem(inventoryClickEvent.getInventory().getItem(inventoryClickEvent.getSlot()).getType(), (byte)inventoryClickEvent.getInventory().getItem(inventoryClickEvent.getSlot()).getDurability(), MaterialProvider.getCustomItemName(inventoryClickEvent.getInventory().getItem(inventoryClickEvent.getSlot())));
                    if (object == null) {
                        return;
                    }
                    new AnvilGUI.Builder().onClick((arg_0, arg_1) -> ConfigGUI.lambda$onClick$15((GeneratorItem)object, inventoryClickEvent, arg_0, arg_1)).onClose(stateSnapshot -> Bukkit.getScheduler().runTask(Main.getInstance(), () -> stateSnapshot.getPlayer().openInventory(inventoryClickEvent.getInventory()))).text(((GeneratorItem)object).getChance() + "").title("Set chance").plugin(Main.getInstance()).open((Player)inventoryClickEvent.getWhoClicked());
                    this.editing.put(player3.getName(), (GeneratorItem)object);
                    inventoryClickEvent.setResult(Event.Result.DENY);
                    inventoryClickEvent.setCancelled(true);
                    return;
                }
            }
            if (inventoryClickEvent.getCurrentItem() != null) {
                if (!(inventoryClickEvent.getCurrentItem().getType().isBlock() || inventoryClickEvent.getCurrentItem().getType() == Material.AIR || Bukkit.getPluginManager().isPluginEnabled("ItemsAdder") && ItemsAdder.isCustomItem((ItemStack)inventoryClickEvent.getCurrentItem()))) {
                    inventoryClickEvent.setResult(Event.Result.DENY);
                    inventoryClickEvent.setCancelled(true);
                    player3.sendMessage("\u00a7cYou can only add blocks!");
                }
                if (generatorConfig.getItem(inventoryClickEvent.getCurrentItem().getType(), (byte)inventoryClickEvent.getCurrentItem().getDurability(), MaterialProvider.getCustomItemName(inventoryClickEvent.getCurrentItem())) != null) {
                    inventoryClickEvent.setResult(Event.Result.DENY);
                    inventoryClickEvent.setCancelled(true);
                    player3.sendMessage("\u00a7cThis block type is already added!");
                }
            }
            Bukkit.getScheduler().runTaskLaterAsynchronously(Main.getInstance(), new Runnable(){

                @Override
                public void run() {
                    ConfigGUI.this.updateItems(inventoryClickEvent.getInventory(), generatorConfig);
                }
            }, 10L);
        }
    }

    public GeneratorItem getEditingItem(Player player) {
        if (this.editing.containsKey(player.getName())) {
            return this.editing.get(player.getName());
        }
        return null;
    }

    private static /* synthetic */ List lambda$onClick$15(GeneratorItem generatorItem, InventoryClickEvent inventoryClickEvent, Integer n, AnvilGUI.StateSnapshot stateSnapshot) {
        String string;
        Player player;
        block2: {
            player = stateSnapshot.getPlayer();
            string = stateSnapshot.getText();
            try {
                Double.parseDouble(string);
            }
            catch (Exception exception) {
                if (string.equalsIgnoreCase("alwaysdrop")) break block2;
                player.sendMessage("\u00a7cPlease enter a valid decimal!");
                return AnvilGUI.Response.text("\u00a7cPlease enter a valid decimal!");
            }
        }
        generatorItem.setChance(Double.parseDouble(string));
        Main.blockProvider.clear();
        player.sendMessage("\u00a7aChanged chance to \u00a7c" + string);
        return AnvilGUI.Response.openInventory(inventoryClickEvent.getInventory());
    }
}

