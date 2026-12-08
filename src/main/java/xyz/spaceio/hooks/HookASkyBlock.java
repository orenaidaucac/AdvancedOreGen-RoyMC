/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.wasteofplastic.askyblock.ASkyBlockAPI
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 */
package xyz.spaceio.hooks;

import com.wasteofplastic.askyblock.ASkyBlockAPI;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.block.Block;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class HookASkyBlock
implements SkyblockAPIHook {
    private ASkyBlockAPI api = ASkyBlockAPI.getInstance();

    @Override
    public int getIslandLevel(UUID uUID, String string) {
        return this.api.getIslandLevel(uUID);
    }

    @Override
    public Optional<UUID> getIslandOwner(Location location) {
        Optional<UUID> optional = Optional.empty();
        if (this.api.getIslandAt(location) != null) {
            optional = Optional.of(this.api.getIslandAt(location).getOwner());
        }
        return optional;
    }

    @Override
    public String[] getSkyBlockWorldNames() {
        return new String[]{this.api.getIslandWorld().getName()};
    }

    @Override
    public void sendBlockAcknowledge(Block block) {
    }
}

