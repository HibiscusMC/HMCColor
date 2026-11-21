package com.hibiscusmc.hmccolor.util;

import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class SchedulerUtil {

    @Inject
    private Plugin plugin;

    /**
     * Runs the task on the main server thread during the next tick.
     */
    public void schedule(@NotNull Runnable runnable) {
        plugin.getServer().getScheduler().runTask(plugin, runnable);
    }
}
