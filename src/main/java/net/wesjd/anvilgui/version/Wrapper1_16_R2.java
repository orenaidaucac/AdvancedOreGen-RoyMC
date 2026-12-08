/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.v1_16_R2.BlockPosition
 *  net.minecraft.server.v1_16_R2.ChatComponentText
 *  net.minecraft.server.v1_16_R2.Container
 *  net.minecraft.server.v1_16_R2.ContainerAccess
 *  net.minecraft.server.v1_16_R2.ContainerAnvil
 *  net.minecraft.server.v1_16_R2.Containers
 *  net.minecraft.server.v1_16_R2.EntityHuman
 *  net.minecraft.server.v1_16_R2.EntityPlayer
 *  net.minecraft.server.v1_16_R2.IChatBaseComponent
 *  net.minecraft.server.v1_16_R2.IChatBaseComponent$ChatSerializer
 *  net.minecraft.server.v1_16_R2.ICrafting
 *  net.minecraft.server.v1_16_R2.IInventory
 *  net.minecraft.server.v1_16_R2.Packet
 *  net.minecraft.server.v1_16_R2.PacketPlayOutCloseWindow
 *  net.minecraft.server.v1_16_R2.PacketPlayOutExperience
 *  net.minecraft.server.v1_16_R2.PacketPlayOutOpenWindow
 *  net.minecraft.server.v1_16_R2.Slot
 *  net.minecraft.server.v1_16_R2.World
 *  org.bukkit.craftbukkit.v1_16_R2.CraftWorld
 *  org.bukkit.craftbukkit.v1_16_R2.entity.CraftPlayer
 *  org.bukkit.craftbukkit.v1_16_R2.event.CraftEventFactory
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 */
package net.wesjd.anvilgui.version;

import net.minecraft.server.v1_16_R2.BlockPosition;
import net.minecraft.server.v1_16_R2.ChatComponentText;
import net.minecraft.server.v1_16_R2.Container;
import net.minecraft.server.v1_16_R2.ContainerAccess;
import net.minecraft.server.v1_16_R2.ContainerAnvil;
import net.minecraft.server.v1_16_R2.Containers;
import net.minecraft.server.v1_16_R2.EntityHuman;
import net.minecraft.server.v1_16_R2.EntityPlayer;
import net.minecraft.server.v1_16_R2.IChatBaseComponent;
import net.minecraft.server.v1_16_R2.ICrafting;
import net.minecraft.server.v1_16_R2.IInventory;
import net.minecraft.server.v1_16_R2.Packet;
import net.minecraft.server.v1_16_R2.PacketPlayOutCloseWindow;
import net.minecraft.server.v1_16_R2.PacketPlayOutExperience;
import net.minecraft.server.v1_16_R2.PacketPlayOutOpenWindow;
import net.minecraft.server.v1_16_R2.Slot;
import net.minecraft.server.v1_16_R2.World;
import net.wesjd.anvilgui.version.VersionWrapper;
import org.bukkit.craftbukkit.v1_16_R2.CraftWorld;
import org.bukkit.craftbukkit.v1_16_R2.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_16_R2.event.CraftEventFactory;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class Wrapper1_16_R2
implements VersionWrapper {
    private int getRealNextContainerId(Player player) {
        return this.toNMS(player).nextContainerCounter();
    }

    @Override
    public int getNextContainerId(Player player, VersionWrapper.AnvilContainerWrapper anvilContainerWrapper) {
        return ((AnvilContainer)anvilContainerWrapper).getContainerId();
    }

    @Override
    public void handleInventoryCloseEvent(Player player) {
        CraftEventFactory.handleInventoryCloseEvent((EntityHuman)this.toNMS(player));
        this.toNMS(player).o();
    }

    @Override
    public void sendPacketOpenWindow(Player player, int n, Object object) {
        this.toNMS((Player)player).playerConnection.sendPacket((Packet)new PacketPlayOutOpenWindow(n, Containers.ANVIL, (IChatBaseComponent)object));
    }

    @Override
    public void sendPacketCloseWindow(Player player, int n) {
        this.toNMS((Player)player).playerConnection.sendPacket((Packet)new PacketPlayOutCloseWindow(n));
    }

    @Override
    public void sendPacketExperienceChange(Player player, int n) {
        this.toNMS((Player)player).playerConnection.sendPacket((Packet)new PacketPlayOutExperience(0.0f, 0, n));
    }

    @Override
    public void setActiveContainerDefault(Player player) {
        this.toNMS((Player)player).activeContainer = this.toNMS((Player)player).defaultContainer;
    }

    @Override
    public void setActiveContainer(Player player, VersionWrapper.AnvilContainerWrapper anvilContainerWrapper) {
        this.toNMS((Player)player).activeContainer = (Container)anvilContainerWrapper;
    }

    @Override
    public void setActiveContainerId(VersionWrapper.AnvilContainerWrapper anvilContainerWrapper, int n) {
    }

    @Override
    public void addActiveContainerSlotListener(VersionWrapper.AnvilContainerWrapper anvilContainerWrapper, Player player) {
        ((Container)anvilContainerWrapper).addSlotListener((ICrafting)this.toNMS(player));
    }

    @Override
    public VersionWrapper.AnvilContainerWrapper newContainerAnvil(Player player, Object object) {
        return new AnvilContainer(player, (IChatBaseComponent)object);
    }

    @Override
    public Object literalChatComponent(String string) {
        return new ChatComponentText(string);
    }

    @Override
    public Object jsonChatComponent(String string) {
        return IChatBaseComponent.ChatSerializer.a((String)string);
    }

    private EntityPlayer toNMS(Player player) {
        return ((CraftPlayer)player).getHandle();
    }

    private class AnvilContainer
    extends ContainerAnvil
    implements VersionWrapper.AnvilContainerWrapper {
        public AnvilContainer(Player player, IChatBaseComponent iChatBaseComponent) {
            super(Wrapper1_16_R2.this.getRealNextContainerId(player), ((CraftPlayer)player).getHandle().inventory, ContainerAccess.at((World)((CraftWorld)player.getWorld()).getHandle(), (BlockPosition)new BlockPosition(0, 0, 0)));
            this.checkReachable = false;
            this.setTitle(iChatBaseComponent);
        }

        public void e() {
            Slot slot;
            Slot slot2 = this.getSlot(2);
            if (!slot2.hasItem() && (slot = this.getSlot(0)).hasItem()) {
                slot2.set(slot.getItem().cloneItemStack());
            }
            this.levelCost.set(0);
            this.c();
        }

        public void b(EntityHuman entityHuman) {
        }

        protected void a(EntityHuman entityHuman, World world, IInventory iInventory) {
        }

        public int getContainerId() {
            return this.windowId;
        }

        @Override
        public String getRenameText() {
            return this.renameText;
        }

        @Override
        public void setRenameText(String string) {
            Slot slot = this.getSlot(0);
            if (slot.hasItem()) {
                slot.getItem().a((IChatBaseComponent)new ChatComponentText(string));
            }
        }

        @Override
        public Inventory getBukkitInventory() {
            return this.getBukkitView().getTopInventory();
        }
    }
}

