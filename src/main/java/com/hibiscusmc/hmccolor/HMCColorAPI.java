package com.hibiscusmc.hmccolor;

import com.hibiscusmc.hmccolor.color.Dyer;
import com.hibiscusmc.hmccolor.menu.MenuRequest;
import com.hibiscusmc.hmccolor.service.MenuService;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Color;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class HMCColorAPI {

    @Inject
    private MenuService menus;

    @Inject
    private Dyer dyer;

    @Getter
    @Setter(AccessLevel.PACKAGE)
    private static HMCColorAPI instance;

    /**
     * Opens the dye menu. The item the player puts in is returned when the menu closes.
     */
    public void openColorMenu(@NotNull Player player) {
        openColorMenu(player, MenuRequest.standard());
    }

    /**
     * Opens the dye menu with the given options. Safe to call from any thread.
     */
    public void openColorMenu(@NotNull Player player, @NotNull MenuRequest request) {
        menus.open(player, request);
    }

    /**
     * The dye color of the item, or null if it has none.
     */
    @Nullable
    public Color getItemColor(@NotNull ItemStack stack) {
        return dyer.color(stack);
    }

    /**
     * Whether the item can be dyed and isn't blacklisted.
     */
    public boolean isDyeable(@NotNull ItemStack stack) {
        return dyer.isDyeable(stack);
    }

    /**
     * Returns a dyed copy of the item.
     */
    @NotNull
    public ItemStack dye(@NotNull ItemStack stack, @NotNull Color color) {
        return dyer.dye(stack, color);
    }
}
