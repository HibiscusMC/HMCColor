package com.hibiscusmc.hmccolor.menu;

import lombok.Builder;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Options for opening the dye menu.
 *
 * @param title    replaces the title from the config
 * @param preview  an item shown in the input slot that can't be taken or replaced and is never returned. The output
 *                 shows it dyed, and nothing can be taken from the output unless {@code onSelect} is set.
 * @param onSelect called with the chosen color when the player clicks the output, after which the menu closes and
 *                 the output item is not given to the player
 */
@Builder
public record MenuRequest(
        @Nullable Component title,
        @Nullable ItemStack preview,
        @Nullable Consumer<Color> onSelect
) {

    @NotNull
    public static MenuRequest standard() {
        return new MenuRequest(null, null, null);
    }
}
