/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPosition
 *  net.minecraft.network.chat.IChatBaseComponent
 *  net.minecraft.network.chat.IChatBaseComponent$ChatSerializer
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.PacketPlayOutCloseWindow
 *  net.minecraft.network.protocol.game.PacketPlayOutExperience
 *  net.minecraft.network.protocol.game.PacketPlayOutOpenWindow
 *  net.minecraft.server.level.EntityPlayer
 *  net.minecraft.world.IInventory
 *  net.minecraft.world.entity.player.EntityHuman
 *  net.minecraft.world.inventory.Container
 *  net.minecraft.world.inventory.ContainerAccess
 *  net.minecraft.world.inventory.ContainerAnvil
 *  net.minecraft.world.inventory.Containers
 *  net.minecraft.world.inventory.Slot
 *  net.minecraft.world.level.World
 *  org.bukkit.Bukkit
 *  org.bukkit.craftbukkit.v1_19_R1.CraftWorld
 *  org.bukkit.craftbukkit.v1_19_R1.entity.CraftPlayer
 *  org.bukkit.craftbukkit.v1_19_R1.event.CraftEventFactory
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 */
package net.wesjd.anvilgui.version;

import net.minecraft.core.BlockPosition;
import net.minecraft.network.chat.IChatBaseComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.PacketPlayOutCloseWindow;
import net.minecraft.network.protocol.game.PacketPlayOutExperience;
import net.minecraft.network.protocol.game.PacketPlayOutOpenWindow;
import net.minecraft.server.level.EntityPlayer;
import net.minecraft.world.IInventory;
import net.minecraft.world.entity.player.EntityHuman;
import net.minecraft.world.inventory.Container;
import net.minecraft.world.inventory.ContainerAccess;
import net.minecraft.world.inventory.ContainerAnvil;
import net.minecraft.world.inventory.Containers;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.World;
import net.wesjd.anvilgui.version.VersionWrapper;
import net.wesjd.anvilgui.version.special.AnvilContainer1_19_1_R1;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_19_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_19_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_19_R1.event.CraftEventFactory;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public final class Wrapper1_19_R1
implements VersionWrapper {
    private final boolean IS_ONE_NINETEEN_ONE = Bukkit.getBukkitVersion().contains("1.19.1") || Bukkit.getBukkitVersion().contains("1.19.2");

    private int getRealNextContainerId(Player player) {
        return this.toNMS(player).nextContainerCounter();
    }

    private EntityPlayer toNMS(Player player) {
        return ((CraftPlayer)player).getHandle();
    }

    @Override
    public int getNextContainerId(Player player, VersionWrapper.AnvilContainerWrapper anvilContainerWrapper) {
        if (this.IS_ONE_NINETEEN_ONE) {
            return ((AnvilContainer1_19_1_R1)anvilContainerWrapper).getContainerId();
        }
        return ((AnvilContainer)anvilContainerWrapper).getContainerId();
    }

    @Override
    public void handleInventoryCloseEvent(Player player) {
        CraftEventFactory.handleInventoryCloseEvent((EntityHuman)this.toNMS(player));
        this.toNMS(player).r();
    }

    @Override
    public void sendPacketOpenWindow(Player player, int n, Object object) {
        this.toNMS((Player)player).b.a((Packet)new PacketPlayOutOpenWindow(n, Containers.h, (IChatBaseComponent)object));
    }

    @Override
    public void sendPacketCloseWindow(Player player, int n) {
        this.toNMS((Player)player).b.a((Packet)new PacketPlayOutCloseWindow(n));
    }

    @Override
    public void sendPacketExperienceChange(Player player, int n) {
        this.toNMS((Player)player).b.a((Packet)new PacketPlayOutExperience(0.0f, 0, n));
    }

    @Override
    public void setActiveContainerDefault(Player player) {
        this.toNMS((Player)player).bU = this.toNMS((Player)player).bT;
    }

    @Override
    public void setActiveContainer(Player player, VersionWrapper.AnvilContainerWrapper anvilContainerWrapper) {
        this.toNMS((Player)player).bU = (Container)anvilContainerWrapper;
    }

    @Override
    public void setActiveContainerId(VersionWrapper.AnvilContainerWrapper anvilContainerWrapper, int n) {
    }

    @Override
    public void addActiveContainerSlotListener(VersionWrapper.AnvilContainerWrapper anvilContainerWrapper, Player player) {
        this.toNMS(player).a((Container)anvilContainerWrapper);
    }

    @Override
    public VersionWrapper.AnvilContainerWrapper newContainerAnvil(Player player, Object object) {
        if (this.IS_ONE_NINETEEN_ONE) {
            return new AnvilContainer1_19_1_R1(player, this.getRealNextContainerId(player), (IChatBaseComponent)object);
        }
        return new AnvilContainer(player, this.getRealNextContainerId(player), (IChatBaseComponent)object);
    }

    @Override
    public Object literalChatComponent(String string) {
        return IChatBaseComponent.b((String)string);
    }

    @Override
    public Object jsonChatComponent(String string) {
        return IChatBaseComponent.ChatSerializer.a((String)string);
    }

    private static class AnvilContainer
    extends ContainerAnvil
    implements VersionWrapper.AnvilContainerWrapper {
        public AnvilContainer(Player player, int n, IChatBaseComponent iChatBaseComponent) {
            super(n, ((CraftPlayer)player).getHandle().fB(), ContainerAccess.a((World)((CraftWorld)player.getWorld()).getHandle(), (BlockPosition)new BlockPosition(0, 0, 0)));
            this.checkReachable = false;
            this.setTitle(iChatBaseComponent);
        }

        public void l() {
            Slot slot = this.b(2);
            if (!slot.f()) {
                slot.e(this.b(0).e().o());
            }
            this.w.a(0);
            this.b();
            this.d();
        }

        public void b(EntityHuman entityHuman) {
        }

        protected void a(EntityHuman entityHuman, IInventory iInventory) {
        }

        public int getContainerId() {
            return this.j;
        }

        @Override
        public String getRenameText() {
            return this.v;
        }

        @Override
        public void setRenameText(String string) {
            Slot slot = this.b(0);
            if (slot.f()) {
                slot.e().a((IChatBaseComponent)IChatBaseComponent.b((String)string));
            }
        }

        @Override
        public Inventory getBukkitInventory() {
            return this.getBukkitView().getTopInventory();
        }
    }
}

