package com.hibiscusmc.hmccolor.service;

import com.hibiscusmc.hmccolor.color.PaletteRegistry;
import com.hibiscusmc.hmccolor.menu.ColorMenuFactory;
import com.hibiscusmc.hmccolor.menu.MenuLayout;
import com.hibiscusmc.hmccolor.menu.MenuRequest;
import com.hibiscusmc.hmccolor.menu.MenuTracker;
import com.hibiscusmc.hmccolor.util.SchedulerUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class MenuService implements Service {

    @Inject
    private MenuLayout layout;

    @Inject
    private PaletteRegistry palettes;

    @Inject
    private MenuTracker tracker;

    @Inject
    private ColorMenuFactory factory;

    @Inject
    private SchedulerUtil scheduler;

    @Override
    public void start() {
        layout.rebuild();
        palettes.rebuild();
    }

    @Override
    public void reload() {
        tracker.closeAll();

        layout.rebuild();
        palettes.rebuild();
    }

    @Override
    public void stop() {
        tracker.closeAll();
    }

    /**
     * Opens the menu for the player on the main thread.
     */
    public void open(@NotNull Player player, @NotNull MenuRequest request) {
        if (!Bukkit.isPrimaryThread()) {
            scheduler.schedule(() -> open(player, request));
            return;
        }

        if (!player.isOnline()) {
            return;
        }

        factory.create(player, request).open();
    }
}
