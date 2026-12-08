/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.intellectualcrafters.plot.api.PlotAPI
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 */
package xyz.spaceio.hooks;

import com.intellectualcrafters.plot.api.PlotAPI;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.block.Block;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class HookPlotSquaredLegacy
implements SkyblockAPIHook {
    private PlotAPI api = new PlotAPI();

    @Override
    public int getIslandLevel(UUID uUID, String string) {
        return 0;
    }

    @Override
    public Optional<UUID> getIslandOwner(Location location) {
        Optional<UUID> optional = Optional.empty();
        if (this.api.getPlot(location) != null) {
            optional = Optional.of((UUID)this.api.getPlot(location).getOwners().iterator().next());
        }
        return optional;
    }

    @Override
    public String[] getSkyBlockWorldNames() {
        return this.api.getPlotWorlds();
    }

    @Override
    public void sendBlockAcknowledge(Block block) {
    }
}

