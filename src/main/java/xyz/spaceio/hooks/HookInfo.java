/*
 * Decompiled with CFR 0.152.
 */
package xyz.spaceio.hooks;

import xyz.spaceio.hooks.HookASkyBlock;
import xyz.spaceio.hooks.HookBentoBox;
import xyz.spaceio.hooks.HookFabledSkyblock;
import xyz.spaceio.hooks.HookGriefPrevention;
import xyz.spaceio.hooks.HookIridiumSkyblock;
import xyz.spaceio.hooks.HookIslandWorld;
import xyz.spaceio.hooks.HookPlotSquared;
import xyz.spaceio.hooks.HookPlotSquaredLegacy;
import xyz.spaceio.hooks.HookSpaceSkyblock;
import xyz.spaceio.hooks.HookSuperiorSkyblock;
import xyz.spaceio.hooks.HookVanilla;
import xyz.spaceio.hooks.HookuSkyBlock;

public enum HookInfo {
    ASkyBlock(HookASkyBlock.class),
    BentoBox(HookBentoBox.class),
    IslandWorld(HookIslandWorld.class),
    SpaceSkyblock(HookSpaceSkyblock.class),
    SuperiorSkyblock2(HookSuperiorSkyblock.class),
    uSkyBlock(HookuSkyBlock.class),
    FabledSkyBlock(HookFabledSkyblock.class),
    PlotSquared(HookPlotSquared.class),
    PlotSquaredLegacy(HookPlotSquaredLegacy.class),
    IridiumSkyblock(HookIridiumSkyblock.class),
    GriefPrevention(HookGriefPrevention.class),
    Vanilla(HookVanilla.class);

    private Class<?> hookClass;

    private HookInfo(Class<?> clazz) {
        this.hookClass = clazz;
    }

    public Class<?> getHookClass() {
        return this.hookClass;
    }
}

