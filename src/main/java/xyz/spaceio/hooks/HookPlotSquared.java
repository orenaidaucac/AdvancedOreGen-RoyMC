/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.plotsquared.core.PlotAPI
 *  com.plotsquared.core.location.Location
 *  com.plotsquared.core.plot.Plot
 *  com.plotsquared.core.plot.PlotArea
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 */
package xyz.spaceio.hooks;

import com.plotsquared.core.PlotAPI;
import com.plotsquared.core.location.Location;
import com.plotsquared.core.plot.Plot;
import com.plotsquared.core.plot.PlotArea;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.bukkit.block.Block;
import xyz.spaceio.hooks.SkyblockAPIHook;

public class HookPlotSquared
implements SkyblockAPIHook {
    private PlotAPI api = new PlotAPI();

    @Override
    public int getIslandLevel(UUID uUID, String string) {
        return 0;
    }

    @Override
    public Optional<UUID> getIslandOwner(org.bukkit.Location location) {
        Set set;
        PlotArea plotArea = this.api.getPlotSquared().getPlotAreaManager().getApplicablePlotArea(this.getPSLocation(location));
        if (plotArea != null && plotArea.getPlotCount() > 0 && !(set = ((Plot)Objects.requireNonNull(this.api.getPlotSquared().getPlotAreaManager().getApplicablePlotArea(this.getPSLocation(location))).getPlots().iterator().next()).getOwners()).isEmpty()) {
            return Optional.of((UUID)set.iterator().next());
        }
        return Optional.empty();
    }

    @Override
    public String[] getSkyBlockWorldNames() {
        return (String[])this.api.getPlotSquared().getWorldConfiguration().getConfigurationSection("worlds").getKeys(false).stream().toArray(String[]::new);
    }

    private Location getPSLocation(org.bukkit.Location location) {
        return Location.at((String)location.getWorld().getName(), (int)location.getBlockX(), (int)location.getBlockY(), (int)location.getBlockZ());
    }

    @Override
    public void sendBlockAcknowledge(Block block) {
    }
}

