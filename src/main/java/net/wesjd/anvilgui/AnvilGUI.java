/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.commons.lang.Validate
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.HandlerList
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.ClickType
 *  org.bukkit.event.inventory.InventoryAction
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryCloseEvent
 *  org.bukkit.event.inventory.InventoryDragEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 *  org.geysermc.geyser.api.GeyserApi
 */
package net.wesjd.anvilgui;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.logging.Level;
import net.wesjd.anvilgui.version.VersionMatcher;
import net.wesjd.anvilgui.version.VersionWrapper;
import org.apache.commons.lang.Validate;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.geysermc.geyser.api.GeyserApi;

public class AnvilGUI {
    private static final VersionWrapper WRAPPER = new VersionMatcher().match();
    private static final ItemStack AIR = new ItemStack(Material.AIR);
    private final Plugin plugin;
    private final Player player;
    private final Executor mainThreadExecutor;
    private final Object titleComponent;
    private final ItemStack[] initialContents;
    private final boolean preventClose;
    private final boolean geyserCompatibility;
    private final Set<Integer> interactableSlots;
    private final Consumer<StateSnapshot> closeListener;
    private final boolean concurrentClickHandlerExecution;
    private final ClickHandler clickHandler;
    private int containerId;
    private Inventory inventory;
    private final ListenUp listener = new ListenUp();
    private boolean open;
    private VersionWrapper.AnvilContainerWrapper container;

    private static ItemStack itemNotNull(ItemStack itemStack) {
        return itemStack == null ? AIR : itemStack;
    }

    private AnvilGUI(Plugin plugin, Player player, Executor executor, Object object, ItemStack[] itemStackArray, boolean bl, boolean bl2, Set<Integer> set, Consumer<StateSnapshot> consumer, boolean bl3, ClickHandler clickHandler) {
        this.plugin = plugin;
        this.player = player;
        this.mainThreadExecutor = executor;
        this.titleComponent = object;
        this.initialContents = itemStackArray;
        this.preventClose = bl;
        this.geyserCompatibility = bl2;
        this.interactableSlots = Collections.unmodifiableSet(set);
        this.closeListener = consumer;
        this.concurrentClickHandlerExecution = bl3;
        this.clickHandler = clickHandler;
    }

    private void openInventory() {
        Bukkit.getPluginManager().registerEvents((Listener)this.listener, this.plugin);
        this.container = WRAPPER.newContainerAnvil(this.player, this.titleComponent);
        this.inventory = this.container.getBukkitInventory();
        for (int i = 0; i < this.initialContents.length; ++i) {
            this.inventory.setItem(i, this.initialContents[i]);
        }
        this.containerId = WRAPPER.getNextContainerId(this.player, this.container);
        WRAPPER.handleInventoryCloseEvent(this.player);
        WRAPPER.sendPacketOpenWindow(this.player, this.containerId, this.titleComponent);
        WRAPPER.setActiveContainer(this.player, this.container);
        WRAPPER.setActiveContainerId(this.container, this.containerId);
        WRAPPER.addActiveContainerSlotListener(this.container, this.player);
        if (this.geyserCompatibility && this.plugin.getServer().getPluginManager().getPlugin("Geyser-Spigot") != null && this.plugin.getServer().getPluginManager().getPlugin("Geyser-Spigot").isEnabled() && GeyserApi.api().isBedrockPlayer(this.player.getUniqueId())) {
            WRAPPER.sendPacketExperienceChange(this.player, 20);
        }
        this.open = true;
    }

    public void closeInventory() {
        this.closeInventory(true);
    }

    private void closeInventory(boolean bl) {
        if (!this.open) {
            return;
        }
        this.open = false;
        HandlerList.unregisterAll((Listener)this.listener);
        if (bl) {
            WRAPPER.handleInventoryCloseEvent(this.player);
            WRAPPER.setActiveContainerDefault(this.player);
            WRAPPER.sendPacketCloseWindow(this.player, this.containerId);
        }
        if (this.geyserCompatibility && this.plugin.getServer().getPluginManager().getPlugin("Geyser-Spigot") != null && this.plugin.getServer().getPluginManager().getPlugin("Geyser-Spigot").isEnabled() && GeyserApi.api().isBedrockPlayer(this.player.getUniqueId())) {
            WRAPPER.sendPacketExperienceChange(this.player, this.player.getLevel());
        }
        if (this.closeListener != null) {
            this.closeListener.accept(StateSnapshot.fromAnvilGUI(this));
        }
    }

    public void setTitle(String string, boolean bl) {
        Validate.notNull((Object)string, (String)"literalTitle cannot be null");
        this.setTitle(WRAPPER.literalChatComponent(string), bl);
    }

    public void setJsonTitle(String string, boolean bl) {
        Validate.notNull((Object)string, (String)"json cannot be null");
        this.setTitle(WRAPPER.jsonChatComponent(string), bl);
    }

    private void setTitle(Object object, boolean bl) {
        if (!WRAPPER.isCustomTitleSupported()) {
            return;
        }
        String string = this.container.getRenameText();
        WRAPPER.sendPacketOpenWindow(this.player, this.containerId, object);
        if (bl) {
            this.container.setRenameText(string == null ? "" : string);
        }
    }

    public Inventory getInventory() {
        return this.inventory;
    }

    private class ListenUp
    implements Listener {
        private boolean clickHandlerRunning = false;

        private ListenUp() {
        }

        @EventHandler
        public void onInventoryClick(InventoryClickEvent inventoryClickEvent) {
            if (!inventoryClickEvent.getInventory().equals((Object)AnvilGUI.this.inventory)) {
                return;
            }
            int n = inventoryClickEvent.getRawSlot();
            if (n == -999) {
                return;
            }
            Player player = (Player)inventoryClickEvent.getWhoClicked();
            Inventory inventory = inventoryClickEvent.getClickedInventory();
            if (inventory != null) {
                if (inventory.equals((Object)player.getInventory())) {
                    if (inventoryClickEvent.getClick().equals((Object)ClickType.DOUBLE_CLICK)) {
                        inventoryClickEvent.setCancelled(true);
                        return;
                    }
                    if (inventoryClickEvent.isShiftClick()) {
                        inventoryClickEvent.setCancelled(true);
                        return;
                    }
                }
                if (inventoryClickEvent.getCursor() != null && inventoryClickEvent.getCursor().getType() != Material.AIR && !AnvilGUI.this.interactableSlots.contains(n) && inventoryClickEvent.getClickedInventory().equals((Object)AnvilGUI.this.inventory)) {
                    inventoryClickEvent.setCancelled(true);
                    return;
                }
            }
            if (n < 3 && n >= 0 || inventoryClickEvent.getAction().equals((Object)InventoryAction.MOVE_TO_OTHER_INVENTORY)) {
                inventoryClickEvent.setCancelled(!AnvilGUI.this.interactableSlots.contains(n));
                if (this.clickHandlerRunning && !AnvilGUI.this.concurrentClickHandlerExecution) {
                    return;
                }
                CompletableFuture completableFuture = (CompletableFuture)AnvilGUI.this.clickHandler.apply(n, StateSnapshot.fromAnvilGUI(AnvilGUI.this));
                Consumer<List> consumer = list -> {
                    for (ResponseAction responseAction : list) {
                        responseAction.accept(AnvilGUI.this, player);
                    }
                };
                if (completableFuture.isDone()) {
                    ((CompletableFuture)completableFuture.thenAccept(consumer)).join();
                } else {
                    this.clickHandlerRunning = true;
                    ((CompletableFuture)completableFuture.thenAcceptAsync(consumer, AnvilGUI.this.mainThreadExecutor)).handle((void_, throwable) -> {
                        if (throwable != null) {
                            AnvilGUI.this.plugin.getLogger().log(Level.SEVERE, "An exception occurred in the AnvilGUI clickHandler", (Throwable)throwable);
                        }
                        this.clickHandlerRunning = false;
                        return null;
                    });
                }
            }
        }

        @EventHandler
        public void onInventoryDrag(InventoryDragEvent inventoryDragEvent) {
            if (inventoryDragEvent.getInventory().equals((Object)AnvilGUI.this.inventory)) {
                for (int n : Slot.values()) {
                    if (!inventoryDragEvent.getRawSlots().contains(n)) continue;
                    inventoryDragEvent.setCancelled(!AnvilGUI.this.interactableSlots.contains(n));
                    break;
                }
            }
        }

        @EventHandler
        public void onInventoryClose(InventoryCloseEvent inventoryCloseEvent) {
            if (AnvilGUI.this.open && inventoryCloseEvent.getInventory().equals((Object)AnvilGUI.this.inventory)) {
                AnvilGUI.this.closeInventory(false);
                if (AnvilGUI.this.preventClose) {
                    AnvilGUI.this.mainThreadExecutor.execute(AnvilGUI.this::openInventory);
                }
            }
        }
    }

    @FunctionalInterface
    public static interface ClickHandler
    extends BiFunction<Integer, StateSnapshot, CompletableFuture<List<ResponseAction>>> {
    }

    public static final class StateSnapshot {
        private final ItemStack leftItem;
        private final ItemStack rightItem;
        private final ItemStack outputItem;
        private final Player player;

        private static StateSnapshot fromAnvilGUI(AnvilGUI anvilGUI) {
            Inventory inventory = anvilGUI.getInventory();
            return new StateSnapshot(AnvilGUI.itemNotNull(inventory.getItem(0)).clone(), AnvilGUI.itemNotNull(inventory.getItem(1)).clone(), AnvilGUI.itemNotNull(inventory.getItem(2)).clone(), anvilGUI.player);
        }

        public StateSnapshot(ItemStack itemStack, ItemStack itemStack2, ItemStack itemStack3, Player player) {
            this.leftItem = itemStack;
            this.rightItem = itemStack2;
            this.outputItem = itemStack3;
            this.player = player;
        }

        public ItemStack getLeftItem() {
            return this.leftItem;
        }

        public ItemStack getRightItem() {
            return this.rightItem;
        }

        public ItemStack getOutputItem() {
            return this.outputItem;
        }

        public Player getPlayer() {
            return this.player;
        }

        public String getText() {
            return this.outputItem.hasItemMeta() ? this.outputItem.getItemMeta().getDisplayName() : "";
        }
    }

    public static class Slot {
        private static final int[] values = new int[]{0, 1, 2};
        public static final int INPUT_LEFT = 0;
        public static final int INPUT_RIGHT = 1;
        public static final int OUTPUT = 2;

        public static int[] values() {
            return values;
        }
    }

    @Deprecated
    public static class Response {
        public static List<ResponseAction> close() {
            return Arrays.asList(ResponseAction.close());
        }

        public static List<ResponseAction> text(String string) {
            return Arrays.asList(ResponseAction.replaceInputText(string));
        }

        public static List<ResponseAction> openInventory(Inventory inventory) {
            return Arrays.asList(ResponseAction.openInventory(inventory));
        }
    }

    @FunctionalInterface
    public static interface ResponseAction
    extends BiConsumer<AnvilGUI, Player> {
        public static ResponseAction replaceInputText(String text) {
            Validate.notNull((Object)text, (String)"text cannot be null");
            return (anvilgui, player) -> {
                ItemStack item = anvilgui.getInventory().getItem(2);
                if (item == null) {
                    item = anvilgui.getInventory().getItem(0);
                }
                if (item == null) {
                    throw new IllegalStateException("replaceInputText can only be used if slots OUTPUT or INPUT_LEFT are not empty");
                }
                ItemStack cloned = item.clone();
                ItemMeta meta = cloned.getItemMeta();
                meta.setDisplayName(text);
                cloned.setItemMeta(meta);
                anvilgui.getInventory().setItem(0, cloned);
            };
        }

        public static ResponseAction updateTitle(String literalTitle, boolean preserveRenameText) {
            Validate.notNull((Object)literalTitle, (String)"literalTitle cannot be null");
            return (anvilGUI, player) -> anvilGUI.setTitle(literalTitle, preserveRenameText);
        }

        public static ResponseAction updateJsonTitle(String json, boolean preserveRenameText) {
            Validate.notNull((Object)json, (String)"json cannot be null");
            return (anvilGUI, player) -> anvilGUI.setJsonTitle(json, preserveRenameText);
        }

        public static ResponseAction openInventory(Inventory otherInventory) {
            Validate.notNull((Object)otherInventory, (String)"otherInventory cannot be null");
            return (anvilgui, player) -> player.openInventory(otherInventory);
        }

        public static ResponseAction close() {
            return (anvilgui, player) -> anvilgui.closeInventory();
        }

        public static ResponseAction run(Runnable runnable) {
            Validate.notNull((Object)runnable, (String)"runnable cannot be null");
            return (anvilgui, player) -> runnable.run();
        }
    }

    public static class Builder {
        private Executor mainThreadExecutor;
        private Consumer<StateSnapshot> closeListener;
        private boolean concurrentClickHandlerExecution = false;
        private ClickHandler clickHandler;
        private boolean preventClose = false;
        private boolean geyserCompatibility = true;
        private Set<Integer> interactableSlots = Collections.emptySet();
        private Plugin plugin;
        private Object titleComponent = WRAPPER.literalChatComponent("Repair & Name");
        private String itemText;
        private ItemStack itemLeft;
        private ItemStack itemRight;
        private ItemStack itemOutput;

        public Builder mainThreadExecutor(Executor executor) {
            Validate.notNull((Object)executor, (String)"Executor cannot be null");
            this.mainThreadExecutor = executor;
            return this;
        }

        public Builder preventClose() {
            this.preventClose = true;
            return this;
        }

        public Builder disableGeyserCompat() {
            this.geyserCompatibility = false;
            return this;
        }

        public Builder interactableSlots(int ... nArray) {
            HashSet<Integer> hashSet = new HashSet<Integer>();
            for (int n : nArray) {
                hashSet.add(n);
            }
            this.interactableSlots = hashSet;
            return this;
        }

        public Builder onClose(Consumer<StateSnapshot> consumer) {
            Validate.notNull(consumer, (String)"closeListener cannot be null");
            this.closeListener = consumer;
            return this;
        }

        public Builder onClickAsync(ClickHandler clickHandler) {
            Validate.notNull((Object)clickHandler, (String)"click function cannot be null");
            this.clickHandler = clickHandler;
            return this;
        }

        public Builder allowConcurrentClickHandlerExecution() {
            this.concurrentClickHandlerExecution = true;
            return this;
        }

        public Builder onClick(BiFunction<Integer, StateSnapshot, List<ResponseAction>> biFunction) {
            Validate.notNull(biFunction, (String)"click function cannot be null");
            this.clickHandler = (n, stateSnapshot) -> CompletableFuture.completedFuture((List)biFunction.apply((Integer)n, (StateSnapshot)stateSnapshot));
            return this;
        }

        public Builder plugin(Plugin plugin) {
            Validate.notNull((Object)plugin, (String)"Plugin cannot be null");
            this.plugin = plugin;
            return this;
        }

        public Builder text(String string) {
            Validate.notNull((Object)string, (String)"Text cannot be null");
            this.itemText = string;
            return this;
        }

        public Builder title(String string) {
            Validate.notNull((Object)string, (String)"title cannot be null");
            this.titleComponent = WRAPPER.literalChatComponent(string);
            return this;
        }

        public Builder jsonTitle(String string) {
            Validate.notNull((Object)string, (String)"json cannot be null");
            this.titleComponent = WRAPPER.jsonChatComponent(string);
            return this;
        }

        public Builder itemLeft(ItemStack itemStack) {
            Validate.notNull((Object)itemStack, (String)"item cannot be null");
            this.itemLeft = itemStack;
            return this;
        }

        public Builder itemRight(ItemStack itemStack) {
            this.itemRight = itemStack;
            return this;
        }

        public Builder itemOutput(ItemStack itemStack) {
            this.itemOutput = itemStack;
            return this;
        }

        public AnvilGUI open(Player player) {
            Object object;
            Validate.notNull((Object)this.plugin, (String)"Plugin cannot be null");
            Validate.notNull((Object)this.clickHandler, (String)"click handler cannot be null");
            Validate.notNull((Object)player, (String)"Player cannot be null");
            if (this.itemText != null) {
                if (this.itemLeft == null) {
                    this.itemLeft = new ItemStack(Material.PAPER);
                }
                object = this.itemLeft.getItemMeta();
                object.setDisplayName(this.itemText);
                this.itemLeft.setItemMeta((ItemMeta)object);
            }
            if (this.mainThreadExecutor == null) {
                this.mainThreadExecutor = runnable -> Bukkit.getScheduler().runTask(this.plugin, runnable);
            }
            object = new AnvilGUI(this.plugin, player, this.mainThreadExecutor, this.titleComponent, new ItemStack[]{this.itemLeft, this.itemRight, this.itemOutput}, this.preventClose, this.geyserCompatibility, this.interactableSlots, this.closeListener, this.concurrentClickHandlerExecution, this.clickHandler);
            ((AnvilGUI)object).openInventory();
            return object;
        }
    }
}

