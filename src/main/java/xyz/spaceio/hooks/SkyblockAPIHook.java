/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 */
package xyz.spaceio.hooks;

import java.util.Optional;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.block.Block;

public interface SkyblockAPIHook {
    public int getIslandLevel(UUID var1, String var2);

    public Optional<UUID> getIslandOwner(Location var1);

    public String[] getSkyBlockWorldNames();

    public void sendBlockAcknowledge(Block var1);
}

