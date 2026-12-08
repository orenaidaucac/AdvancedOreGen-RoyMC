/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package xyz.spaceio.spaceitem;

import java.util.function.BiConsumer;
import java.util.function.Supplier;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import xyz.spaceio.spaceitem.ClickAction;
import xyz.spaceio.spaceitem.SpaceItem;

public class BiSwitchItem
extends SpaceItem {
    private final Supplier<Boolean> supplierIsEnabled;
    private final ItemStack itemOn;
    private final ItemStack itemOff;
    private BiConsumer<Player, ClickAction> actionOnEnable;
    private BiConsumer<Player, ClickAction> actionOnDisable;

    public BiSwitchItem(Supplier<Boolean> supplier, SpaceItem spaceItem, SpaceItem spaceItem2) {
        this.supplierIsEnabled = supplier;
        this.itemOn = spaceItem.getItemStack();
        this.itemOff = spaceItem2.getItemStack();
        this.setStack(new ItemStack(Material.AIR));
        this.update();
        super.addAction((player, clickAction) -> {
            if (supplier != null && ((Boolean)supplier.get()).booleanValue()) {
                if (this.actionOnDisable != null) {
                    this.actionOnDisable.accept((Player)player, (ClickAction)clickAction);
                }
            } else if (this.actionOnEnable != null) {
                this.actionOnEnable.accept((Player)player, (ClickAction)clickAction);
            }
            this.update();
            if (clickAction.clickEvent.getCurrentItem() != null) {
                clickAction.clickEvent.getCurrentItem().setType(this.getItemStack().getType());
                clickAction.clickEvent.getCurrentItem().setItemMeta(this.getItemStack().getItemMeta());
            }
        });
    }

    public BiSwitchItem onEnable(BiConsumer<Player, ClickAction> biConsumer) {
        this.actionOnEnable = biConsumer;
        return this;
    }

    public BiSwitchItem onDisable(BiConsumer<Player, ClickAction> biConsumer) {
        this.actionOnDisable = biConsumer;
        return this;
    }

    private void update() {
        if (this.supplierIsEnabled != null && this.supplierIsEnabled.get().booleanValue()) {
            this.setStack(() -> this.itemOn);
        } else {
            this.setStack(() -> this.itemOff);
        }
    }
}

