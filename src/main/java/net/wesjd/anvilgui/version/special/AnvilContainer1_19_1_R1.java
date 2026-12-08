/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPosition
 *  net.minecraft.network.chat.IChatBaseComponent
 *  net.minecraft.world.IInventory
 *  net.minecraft.world.entity.player.EntityHuman
 *  net.minecraft.world.inventory.ContainerAccess
 *  net.minecraft.world.inventory.ContainerAnvil
 *  net.minecraft.world.inventory.Slot
 *  net.minecraft.world.level.World
 *  org.bukkit.craftbukkit.v1_19_R1.CraftWorld
 *  org.bukkit.craftbukkit.v1_19_R1.entity.CraftPlayer
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 */
package net.wesjd.anvilgui.version.special;

import net.minecraft.core.BlockPosition;
import net.minecraft.network.chat.IChatBaseComponent;
import net.minecraft.world.IInventory;
import net.minecraft.world.entity.player.EntityHuman;
import net.minecraft.world.inventory.ContainerAccess;
import net.minecraft.world.inventory.ContainerAnvil;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.World;
import net.wesjd.anvilgui.version.VersionWrapper;
import org.bukkit.craftbukkit.v1_19_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_19_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class AnvilContainer1_19_1_R1
extends ContainerAnvil
implements VersionWrapper.AnvilContainerWrapper {
    public AnvilContainer1_19_1_R1(Player player, int n, IChatBaseComponent iChatBaseComponent) {
        super(n, ((CraftPlayer)player).getHandle().fA(), ContainerAccess.a((World)((CraftWorld)player.getWorld()).getHandle(), (BlockPosition)new BlockPosition(0, 0, 0)));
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

    public int getContainerId() {
        return this.j;
    }

    @Override
    public Inventory getBukkitInventory() {
        return this.getBukkitView().getTopInventory();
    }
}

