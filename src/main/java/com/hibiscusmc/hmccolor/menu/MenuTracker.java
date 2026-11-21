package com.hibiscusmc.hmccolor.menu;

import org.jetbrains.annotations.NotNull;
import team.unnamed.inject.Singleton;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Singleton
public class MenuTracker {

    private final Set<ColorMenu> menus
            = ConcurrentHashMap.newKeySet();

    public void add(@NotNull ColorMenu menu) {
        menus.add(menu);
    }

    public void remove(@NotNull ColorMenu menu) {
        menus.remove(menu);
    }

    /**
     * Closes every open menu, returning the items players put in them.
     */
    public void closeAll() {
        for (ColorMenu menu : List.copyOf(menus)) {
            menu.close();
        }
    }
}
