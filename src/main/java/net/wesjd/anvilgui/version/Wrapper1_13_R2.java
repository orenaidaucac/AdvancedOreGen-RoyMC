/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.v1_13_R2.BlockPosition
 *  net.minecraft.server.v1_13_R2.Blocks
 *  net.minecraft.server.v1_13_R2.ChatMessage
 *  net.minecraft.server.v1_13_R2.Container
 *  net.minecraft.server.v1_13_R2.ContainerAnvil
 *  net.minecraft.server.v1_13_R2.EntityHuman
 *  net.minecraft.server.v1_13_R2.EntityPlayer
 *  net.minecraft.server.v1_13_R2.IChatBaseComponent
 *  net.minecraft.server.v1_13_R2.ICrafting
 *  net.minecraft.server.v1_13_R2.IInventory
 *  net.minecraft.server.v1_13_R2.Packet
 *  net.minecraft.server.v1_13_R2.PacketPlayOutCloseWindow
 *  net.minecraft.server.v1_13_R2.PacketPlayOutExperience
 *  net.minecraft.server.v1_13_R2.PacketPlayOutOpenWindow
 *  net.minecraft.server.v1_13_R2.Slot
 *  net.minecraft.server.v1_13_R2.World
 *  org.bukkit.craftbukkit.v1_13_R2.entity.CraftPlayer
 *  org.bukkit.craftbukkit.v1_13_R2.event.CraftEventFactory
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 */
package net.wesjd.anvilgui.version;

import net.minecraft.server.v1_13_R2.BlockPosition;
import net.minecraft.server.v1_13_R2.Blocks;
import net.minecraft.server.v1_13_R2.ChatMessage;
import net.minecraft.server.v1_13_R2.Container;
import net.minecraft.server.v1_13_R2.ContainerAnvil;
import net.minecraft.server.v1_13_R2.EntityHuman;
import net.minecraft.server.v1_13_R2.EntityPlayer;
import net.minecraft.server.v1_13_R2.IChatBaseComponent;
import net.minecraft.server.v1_13_R2.ICrafting;
import net.minecraft.server.v1_13_R2.IInventory;
import net.minecraft.server.v1_13_R2.Packet;
import net.minecraft.server.v1_13_R2.PacketPlayOutCloseWindow;
import net.minecraft.server.v1_13_R2.PacketPlayOutExperience;
import net.minecraft.server.v1_13_R2.PacketPlayOutOpenWindow;
import net.minecraft.server.v1_13_R2.Slot;
import net.minecraft.server.v1_13_R2.World;
import net.wesjd.anvilgui.version.VersionWrapper;
import org.bukkit.craftbukkit.v1_13_R2.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_13_R2.event.CraftEventFactory;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class Wrapper1_13_R2
implements VersionWrapper {
    @Override
    public int getNextContainerId(Player player, VersionWrapper.AnvilContainerWrapper anvilContainerWrapper) {
        return this.toNMS(player).nextContainerCounter();
    }

    @Override
    public void handleInventoryCloseEvent(Player player) {
        CraftEventFactory.handleInventoryCloseEvent((EntityHuman)this.toNMS(player));
        this.toNMS(player).m();
    }

    @Override
    public void sendPacketOpenWindow(Player player, int n, Object object) {
        this.toNMS((Player)player).playerConnection.sendPacket((Packet)new PacketPlayOutOpenWindow(n, "minecraft:anvil", (IChatBaseComponent)new ChatMessage(Blocks.ANVIL.a() + ".name", new Object[0])));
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
        ((Container)anvilContainerWrapper).windowId = n;
    }

    @Override
    public void addActiveContainerSlotListener(VersionWrapper.AnvilContainerWrapper anvilContainerWrapper, Player player) {
        ((Container)anvilContainerWrapper).addSlotListener((ICrafting)this.toNMS(player));
    }

    @Override
    public VersionWrapper.AnvilContainerWrapper newContainerAnvil(Player player, Object object) {
        return new AnvilContainer((EntityHuman)this.toNMS(player));
    }

    @Override
    public boolean isCustomTitleSupported() {
        return false;
    }

    @Override
    public Object literalChatComponent(String string) {
        return null;
    }

    @Override
    public Object jsonChatComponent(String string) {
        return null;
    }

    private EntityPlayer toNMS(Player player) {
        return ((CraftPlayer)player).getHandle();
    }

    private class AnvilContainer
    extends ContainerAnvil
    implements VersionWrapper.AnvilContainerWrapper {
        public AnvilContainer(EntityHuman entityHuman) {
            super(entityHuman.inventory, entityHuman.world, new BlockPosition(0, 0, 0), entityHuman);
            this.checkReachable = false;
        }

        public void d() {
            Slot slot;
            Slot slot2 = this.getSlot(2);
            if (!slot2.hasItem() && (slot = this.getSlot(0)).hasItem()) {
                slot2.set(slot.getItem().cloneItemStack());
            }
            this.levelCost = 0;
            this.b();
        }

        public void b(EntityHuman entityHuman) {
        }

        protected void a(EntityHuman entityHuman, World world, IInventory iInventory) {
        }

        @Override
        public Inventory getBukkitInventory() {
            return this.getBukkitView().getTopInventory();
        }
    }
}

