/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  me.jet315.minions.events.MinerBlockBreakEvent
 *  org.bukkit.event.Cancellable
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 */
package xyz.spaceio.AdvancedOreGen;

import me.jet315.minions.events.MinerBlockBreakEvent;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import xyz.spaceio.AdvancedOreGen.Events;

public class MinionsEvents
implements Listener {
    @EventHandler
    public void onMinionBreakBlockEvent(MinerBlockBreakEvent minerBlockBreakEvent) {
        Events.onBreakExtra(minerBlockBreakEvent.getBlock(), (Cancellable)minerBlockBreakEvent);
    }
}

