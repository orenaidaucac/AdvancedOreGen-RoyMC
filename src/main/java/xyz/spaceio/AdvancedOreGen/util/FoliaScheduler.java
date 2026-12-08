package xyz.spaceio.AdvancedOreGen.util;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

/**
 * Folia-compatible scheduler helper that works across Bukkit, Spigot, Paper, Purpur, Leaf, and Folia.
 */
public final class FoliaScheduler {

    private static final boolean FOLIA_PRESENT;
    private static Method getAsyncSchedulerMethod;
    private static Method getGlobalRegionSchedulerMethod;
    private static Method getRegionSchedulerMethod;

    static {
        boolean folia = false;
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            getAsyncSchedulerMethod = Bukkit.class.getMethod("getAsyncScheduler");
            getGlobalRegionSchedulerMethod = Bukkit.class.getMethod("getGlobalRegionScheduler");
            getRegionSchedulerMethod = Bukkit.class.getMethod("getRegionScheduler");
            folia = true;
        } catch (Throwable ignored) {
            folia = false;
        }
        FOLIA_PRESENT = folia;
    }

    private FoliaScheduler() {
    }

    public static boolean isFolia() {
        return FOLIA_PRESENT;
    }

    public interface TaskHandle {
        void cancel();
    }

    public static void runAsync(Plugin plugin, Runnable task) {
        if (plugin == null || !plugin.isEnabled()) {
            return;
        }
        if (FOLIA_PRESENT) {
            try {
                Object asyncScheduler = getAsyncSchedulerMethod.invoke(null);
                Method runNow = asyncScheduler.getClass().getMethod("runNow", Plugin.class, Consumer.class);
                runNow.invoke(asyncScheduler, plugin, (Consumer<Object>) scheduledTask -> task.run());
                return;
            } catch (Throwable ignored) {
            }
        }
        Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
    }

    public static TaskHandle runAsyncTimer(Plugin plugin, Runnable task, long initialDelayTicks, long periodTicks) {
        if (plugin == null || !plugin.isEnabled()) {
            return () -> {};
        }
        long delayMs = Math.max(50L, initialDelayTicks * 50L);
        long periodMs = Math.max(50L, periodTicks * 50L);
        if (FOLIA_PRESENT) {
            try {
                Object asyncScheduler = getAsyncSchedulerMethod.invoke(null);
                Method runAtFixedRate = asyncScheduler.getClass().getMethod(
                        "runAtFixedRate", Plugin.class, Consumer.class, long.class, long.class, TimeUnit.class);
                Object scheduledTask = runAtFixedRate.invoke(
                        asyncScheduler, plugin, (Consumer<Object>) st -> task.run(), delayMs, periodMs, TimeUnit.MILLISECONDS);
                return () -> {
                    try {
                        scheduledTask.getClass().getMethod("cancel").invoke(scheduledTask);
                    } catch (Throwable ignored) {
                    }
                };
            } catch (Throwable ignored) {
            }
        }
        BukkitTask bukkitTask = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, task, initialDelayTicks, periodTicks);
        return bukkitTask::cancel;
    }

    public static void runGlobal(Plugin plugin, Runnable task) {
        if (plugin == null || !plugin.isEnabled()) {
            return;
        }
        if (FOLIA_PRESENT) {
            try {
                Object globalScheduler = getGlobalRegionSchedulerMethod.invoke(null);
                Method run = globalScheduler.getClass().getMethod("run", Plugin.class, Consumer.class);
                run.invoke(globalScheduler, plugin, (Consumer<Object>) st -> task.run());
                return;
            } catch (Throwable ignored) {
            }
        }
        if (Bukkit.isPrimaryThread()) {
            task.run();
        } else {
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }

    public static void runAtLocation(Plugin plugin, Location location, Runnable task) {
        if (plugin == null || !plugin.isEnabled() || location == null) {
            return;
        }
        if (FOLIA_PRESENT) {
            try {
                Object regionScheduler = getRegionSchedulerMethod.invoke(null);
                Method run = regionScheduler.getClass().getMethod("run", Plugin.class, Location.class, Consumer.class);
                run.invoke(regionScheduler, plugin, location, (Consumer<Object>) st -> task.run());
                return;
            } catch (Throwable ignored) {
            }
        }
        if (Bukkit.isPrimaryThread()) {
            task.run();
        } else {
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }

    public static void cancelAllTasks(Plugin plugin) {
        if (plugin == null) {
            return;
        }
        if (FOLIA_PRESENT) {
            try {
                Object asyncScheduler = getAsyncSchedulerMethod.invoke(null);
                asyncScheduler.getClass().getMethod("cancelTasks", Plugin.class).invoke(asyncScheduler, plugin);
            } catch (Throwable ignored) {
            }
            try {
                Object globalScheduler = getGlobalRegionSchedulerMethod.invoke(null);
                globalScheduler.getClass().getMethod("cancelTasks", Plugin.class).invoke(globalScheduler, plugin);
            } catch (Throwable ignored) {
            }
            return;
        }
        Bukkit.getScheduler().cancelTasks(plugin);
    }
}
