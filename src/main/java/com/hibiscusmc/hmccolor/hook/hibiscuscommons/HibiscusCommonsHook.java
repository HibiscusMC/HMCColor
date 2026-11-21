package com.hibiscusmc.hmccolor.hook.hibiscuscommons;

import com.hibiscusmc.hmccolor.hook.Hook;
import com.hibiscusmc.hmccolor.item.ItemResolver;
import com.hibiscusmc.hmccolor.util.Logger;
import me.lojosho.hibiscuscommons.hooks.Hooks;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Inject;

/**
 * Lets custom items (Nexo, ItemsAdder, MythicMobs, Geary, ...) be used in configs and the blacklist through
 * HibiscusCommons. Nothing outside this package touches HibiscusCommons classes.
 */
public class HibiscusCommonsHook implements Hook, ItemResolver.Delegate {

    @Inject
    private ItemResolver items;

    @Override
    public @NotNull String dependsOn() {
        return "HibiscusCommons";
    }

    @Override
    public @NotNull LoadStrategy loadStrategy() {
        return LoadStrategy.PLUGIN_ENABLE;
    }

    @Override
    public void register() {
        items.delegate(this);

        Logger.log("HibiscusCommons detected, custom items are available.");
    }

    @Override
    public void unregister() {
        items.delegate(null);
    }

    @Override
    public @Nullable ItemStack item(@NotNull String id) {
        return Hooks.getItem(id);
    }

    @Override
    public @NotNull String id(@NotNull ItemStack stack) {
        String id = Hooks.getStringItem(stack);

        return id == null ? ItemResolver.vanillaId(stack) : id;
    }
}
