/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.component.DataComponents
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientboundContainerClosePacket
 *  net.minecraft.network.protocol.game.ClientboundOpenScreenPacket
 *  net.minecraft.network.protocol.game.ClientboundSetExperiencePacket
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.Container
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.inventory.AbstractContainerMenu
 *  net.minecraft.world.inventory.AnvilMenu
 *  net.minecraft.world.inventory.ContainerLevelAccess
 *  net.minecraft.world.inventory.MenuType
 *  net.minecraft.world.inventory.Slot
 *  net.minecraft.world.level.Level
 *  org.bukkit.craftbukkit.CraftWorld
 *  org.bukkit.craftbukkit.entity.CraftPlayer
 *  org.bukkit.craftbukkit.event.CraftEventFactory
 *  org.bukkit.craftbukkit.util.CraftChatMessage
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryCloseEvent$Reason
 *  org.bukkit.inventory.Inventory
 */
package net.wesjd.anvilgui.version;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;
import net.wesjd.anvilgui.version.VersionWrapper;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;

public final class WrapperPaper
implements VersionWrapper {
    private int getRealNextContainerId(org.bukkit.entity.Player player) {
        return this.toNMS(player).nextContainerCounter();
    }

    private ServerPlayer toNMS(org.bukkit.entity.Player player) {
        return ((CraftPlayer)player).getHandle();
    }

    @Override
    public int getNextContainerId(org.bukkit.entity.Player player, VersionWrapper.AnvilContainerWrapper anvilContainerWrapper) {
        return ((AnvilContainer)anvilContainerWrapper).getContainerId();
    }

    @Override
    public void handleInventoryCloseEvent(org.bukkit.entity.Player player) {
        try {
            Method method = CraftEventFactory.class.getMethod("handleInventoryCloseEvent", Player.class, InventoryCloseEvent.Reason.class);
            method.invoke(null, this.toNMS(player), InventoryCloseEvent.Reason.PLUGIN);
        }
        catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException reflectiveOperationException) {
            Method method = null;
            try {
                method = CraftEventFactory.class.getMethod("handleInventoryCloseEvent", Player.class);
            }
            catch (NoSuchMethodException noSuchMethodException) {
                throw new RuntimeException(noSuchMethodException);
            }
            try {
                method.invoke(null, this.toNMS(player));
            }
            catch (IllegalAccessException | InvocationTargetException reflectiveOperationException2) {
                throw new RuntimeException(reflectiveOperationException2);
            }
        }
        this.toNMS(player).doCloseContainer();
    }

    @Override
    public void sendPacketOpenWindow(org.bukkit.entity.Player player, int n, Object object) {
        this.toNMS((org.bukkit.entity.Player)player).connection.send((Packet)new ClientboundOpenScreenPacket(n, MenuType.ANVIL, (Component)object));
    }

    @Override
    public void sendPacketCloseWindow(org.bukkit.entity.Player player, int n) {
        this.toNMS((org.bukkit.entity.Player)player).connection.send((Packet)new ClientboundContainerClosePacket(n));
    }

    @Override
    public void sendPacketExperienceChange(org.bukkit.entity.Player player, int n) {
        this.toNMS((org.bukkit.entity.Player)player).connection.send((Packet)new ClientboundSetExperiencePacket(0.0f, 0, n));
    }

    @Override
    public void setActiveContainerDefault(org.bukkit.entity.Player player) {
        this.toNMS((org.bukkit.entity.Player)player).containerMenu = this.toNMS((org.bukkit.entity.Player)player).inventoryMenu;
    }

    @Override
    public void setActiveContainer(org.bukkit.entity.Player player, VersionWrapper.AnvilContainerWrapper anvilContainerWrapper) {
        this.toNMS((org.bukkit.entity.Player)player).containerMenu = (AbstractContainerMenu)anvilContainerWrapper;
    }

    @Override
    public void setActiveContainerId(VersionWrapper.AnvilContainerWrapper anvilContainerWrapper, int n) {
    }

    @Override
    public void addActiveContainerSlotListener(VersionWrapper.AnvilContainerWrapper anvilContainerWrapper, org.bukkit.entity.Player player) {
        this.toNMS(player).initMenu((AbstractContainerMenu)anvilContainerWrapper);
    }

    @Override
    public VersionWrapper.AnvilContainerWrapper newContainerAnvil(org.bukkit.entity.Player player, Object object) {
        return new AnvilContainer(player, this.getRealNextContainerId(player), (Component)object);
    }

    @Override
    public Object literalChatComponent(String string) {
        return Component.literal((String)string);
    }

    @Override
    public Object jsonChatComponent(String string) {
        return CraftChatMessage.fromJSON((String)string);
    }

    private static class AnvilContainer
    extends AnvilMenu
    implements VersionWrapper.AnvilContainerWrapper {
        public AnvilContainer(org.bukkit.entity.Player player, int n, Component component) {
            super(n, ((CraftPlayer)player).getHandle().getInventory(), ContainerLevelAccess.create((Level)((CraftWorld)player.getWorld()).getHandle(), (BlockPos)new BlockPos(0, 0, 0)));
            this.checkReachable = false;
            this.setTitle(component);
        }

        public void createResult() {
            Slot slot = this.getSlot(2);
            if (!slot.hasItem()) {
                slot.set(this.getSlot(0).getItem().copy());
            }
            this.cost.set(0);
            this.sendAllDataToRemote();
            this.broadcastChanges();
        }

        public void removed(Player player) {
        }

        protected void clearContainer(Player player, Container container) {
        }

        public int getContainerId() {
            return this.containerId;
        }

        @Override
        public String getRenameText() {
            return this.itemName;
        }

        @Override
        public void setRenameText(String string) {
            Slot slot = this.getSlot(0);
            if (slot.hasItem()) {
                slot.getItem().set(DataComponents.CUSTOM_NAME, (Object)Component.literal((String)string));
            }
        }

        @Override
        public Inventory getBukkitInventory() {
            return this.getBukkitView().getTopInventory();
        }
    }
}

