package com.hibiscusmc.hmccolor.color;

import org.bukkit.Color;
import org.bukkit.permissions.Permissible;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * A color a player can pick. The name is a MiniMessage string and every permission is required, so an empty
 * list means everyone can use it.
 */
public record ColorOption(@NotNull String name, @NotNull Color color, @NotNull List<String> permissions) {

    public boolean canUse(@NotNull Permissible permissible) {
        for (String permission : permissions) {
            if (!permissible.hasPermission(permission)) {
                return false;
            }
        }

        return true;
    }
}
