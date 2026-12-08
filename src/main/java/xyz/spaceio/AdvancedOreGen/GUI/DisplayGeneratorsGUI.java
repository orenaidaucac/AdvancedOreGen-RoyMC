/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  net.kyori.adventure.text.ComponentLike
 *  net.kyori.adventure.text.TextComponent
 *  net.kyori.adventure.text.TextReplacementConfig
 *  net.kyori.adventure.text.TranslatableComponent
 *  net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
 *  org.apache.commons.lang.StringUtils
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package xyz.spaceio.AdvancedOreGen.GUI;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.spaceio.AdvancedOreGen.EconomyManager;
import xyz.spaceio.AdvancedOreGen.GeneratorConfig;
import xyz.spaceio.AdvancedOreGen.GeneratorItem;
import xyz.spaceio.AdvancedOreGen.GeneratorManager;
import xyz.spaceio.AdvancedOreGen.Main;
import xyz.spaceio.AdvancedOreGen.Translation;
import xyz.spaceio.AdvancedOreGen.misc.MaterialProvider;
import xyz.spaceio.hooks.SkyblockAPIHook;
import xyz.spaceio.spacegui.SpaceGUI;
import xyz.spaceio.spaceitem.ConditionalSpaceItemBuilder;
import xyz.spaceio.spaceitem.SpaceItem;

public class DisplayGeneratorsGUI {
    public SpaceGUI gui;
    public ConditionalSpaceItemBuilder builder;

    public DisplayGeneratorsGUI(GeneratorManager generatorManager, Player player) {
        this.gui = new SpaceGUI().title(Translation.get("generator_gui.title")).size(this.getMinSize(generatorManager.getGenerators().size()) + 9);
        ConditionalSpaceItemBuilder conditionalSpaceItemBuilder = new ConditionalSpaceItemBuilder();
        conditionalSpaceItemBuilder.setBuilder(object -> {
            GeneratorConfig generatorConfig = (GeneratorConfig)object;
            ItemStack itemStack = new ItemStack(Material.STONE);
            ArrayList<String> arrayList = new ArrayList<String>();
            Translation.getOpt("generator_gui.generator_item.lore_blocks_to_generate", generatorConfig.getItemList() != null ? generatorConfig.getItemList().size() : 0).ifPresent(arrayList::add);
            Translation.getOpt("generator_gui.generator_item.lore_unlock_island_level", generatorConfig.getUnlock_islandLevel()).ifPresent(arrayList::add);
            Translation.getOpt("generator_gui.generator_item.lore_permission", generatorConfig.getPermission()).ifPresent(arrayList::add);
            arrayList.add("");
            if (generatorManager.canUse((OfflinePlayer)player, player.getWorld(), generatorConfig)) {
                if (generatorConfig == generatorManager.getGeneratorForUUID(player.getUniqueId(), player.getWorld(), null)) {
                    arrayList.add(Translation.get("generator_gui.generator_item.lore_active"));
                } else {
                    arrayList.add(Translation.get("generator_gui.generator_item.lore_unlocked"));
                }
            } else {
                arrayList.add(Translation.get("generator_gui.generator_item.lore_locked"));
                if (Main.isShopEnabled() && generatorConfig.getPrice() > 0.0) {
                    arrayList.add(Translation.get("generator_gui.generator_item.lore_price", Main.getEconomyManager().formatCurrency(generatorConfig.getPrice())));
                    arrayList.add(Translation.get("generator_gui.generator_item.lore_click_to_buy"));
                }
            }
            ItemMeta itemMeta = itemStack.getItemMeta();
            try {
                ComponentAddition.completeAndSetLore(itemMeta, arrayList, generatorConfig);
            }
            catch (ClassNotFoundException | NoClassDefFoundError throwable) {
                for (GeneratorItem generatorItem2 : generatorConfig.getItemList().stream().sorted(Comparator.comparing(generatorItem -> -generatorItem.getChance())).collect(Collectors.toList())) {
                    String string = StringUtils.capitaliseAllWords((String)generatorItem2.getName().toLowerCase().replace("_", " "));
                    arrayList.add(Translation.get("generator_gui.generator_item.lore_chance_format", string, generatorItem2.getChance()));
                }
                itemMeta.setLore(arrayList);
            }
            itemMeta.setDisplayName(Translation.get("generator_gui.generator_item.displayname", generatorConfig.getName()));
            itemStack.setItemMeta(itemMeta);
            if (generatorConfig.getName().equals(generatorManager.getSelectedGenerator(player.getUniqueId()))) {
                MaterialProvider.addGlow(itemStack);
            }
            return new SpaceItem().setStack(itemStack).addAction((player2, clickAction) -> {
                if (generatorManager.canUse((OfflinePlayer)player, player.getWorld(), generatorConfig)) {
                    generatorManager.manuallySelectedGenerators.put(player2.getUniqueId(), generatorConfig.getName());
                    Bukkit.getScheduler().runTaskAsynchronously(Main.getInstance(), () -> ((ConcurrentHashMap.KeySetView)Main.blockProvider.getPreProcessed().keySet()).forEach(location -> {
                        if (location.distance(player2.getLocation()) < 10.0) {
                            Main.blockProvider.getPreProcessed().remove(location);
                        }
                    }));
                    player.closeInventory();
                    player2.sendMessage(Translation.get("generator_gui.action.choosed_generator", generatorConfig.getName()));
                } else if (Main.isShopEnabled() && generatorConfig.getPrice() > 0.0) {
                    this.handlePurchase((Player)player2, generatorConfig, generatorManager);
                } else {
                    player2.sendMessage(Translation.get("generator_gui.action.cant_choose_generator"));
                }
            });
        });
        this.gui.addRow(new SpaceItem().setStack(new ItemStack(MaterialProvider.get("STAINED_GLASS_PANE"), 1, 7)), 0);
        this.gui.addRow(new SpaceItem().setStack(new ItemStack(MaterialProvider.get("STAINED_GLASS_PANE"), 1, 7)), -1);
        int n = 9;
        for (GeneratorConfig generatorConfig : generatorManager.list) {
            SpaceItem spaceItem = conditionalSpaceItemBuilder.apply(generatorConfig);
            spaceItem.getItemStack().setType(generatorConfig.getIconItem());
            this.gui.addItem(spaceItem, n);
            ++n;
        }
        this.gui.build(player);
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

    private void handlePurchase(Player player, GeneratorConfig generatorConfig, GeneratorManager generatorManager) {
        EconomyManager economyManager = Main.getEconomyManager();
        SkyblockAPIHook skyblockAPIHook = generatorManager.getAPI();
        double d = generatorConfig.getPrice();
        int n = skyblockAPIHook.getIslandLevel(player.getUniqueId(), player.getWorld().getName());
        if (n < 0) {
            n = 0;
        }
        if (n < generatorConfig.getUnlock_islandLevel()) {
            player.sendMessage(Translation.get("generator_gui.action.insufficient_island_level", generatorConfig.getUnlock_islandLevel()));
            return;
        }
        if (!economyManager.hasEnough(player, d)) {
            player.sendMessage(Translation.get("generator_gui.action.insufficient_funds", economyManager.formatCurrency(d), economyManager.formatCurrency(economyManager.getBalance(player))));
            return;
        }
        if (!economyManager.grantPermission(player, generatorConfig.getPermission())) {
            player.sendMessage(Translation.get("generator_gui.action.purchase_error"));
            return;
        }
        if (!economyManager.withdraw(player, d)) {
            player.sendMessage(Translation.get("generator_gui.action.purchase_error"));
            return;
        }
        generatorManager.manuallySelectedGenerators.put(player.getUniqueId(), generatorConfig.getName());
        player.closeInventory();
        player.sendMessage(Translation.get("generator_gui.action.purchase_success", generatorConfig.getName(), economyManager.formatCurrency(d)));
    }

    public static class ComponentAddition {
        public static void completeAndSetLore(ItemMeta itemMeta, List<String> list, GeneratorConfig generatorConfig) {
            Class.forName("net.kyori.adventure.text.Component");
            ArrayList<TextComponent> arrayList = new ArrayList<TextComponent>();
            arrayList.addAll(list.stream().map(Component::text).collect(Collectors.toList()));
            for (GeneratorItem generatorItem2 : generatorConfig.getItemList().stream().sorted(Comparator.comparing(generatorItem -> -generatorItem.getChance())).collect(Collectors.toList())) {
                Material material = Material.getMaterial((String)generatorItem2.getName());
                if (material == null) continue;
                TranslatableComponent translatableComponent = Component.translatable((String)material.translationKey());
                TextComponent textComponent = LegacyComponentSerializer.legacy((char)'\u00a7').deserialize(Translation.get("generator_gui.generator_item.lore_chance_format", "#t#", generatorItem2.getChance()));
                textComponent = textComponent.replaceText((TextReplacementConfig)TextReplacementConfig.builder().match("#t#").replacement((ComponentLike)translatableComponent).build());
                arrayList.add(textComponent);
            }
            itemMeta.lore(arrayList);
        }
    }
}

