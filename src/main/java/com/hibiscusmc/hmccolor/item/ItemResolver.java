package com.hibiscusmc.hmccolor.item;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.inject.Singleton;

/**
 * Turns item ids into stacks and stacks back into ids. Only vanilla items are known until a {@link Delegate}
 * for custom items is installed.
 */
@Singleton
public class ItemResolver {

    private volatile Delegate delegate;

    /**
     * Resolves a vanilla material or a custom item id, or returns null if it's unknown.
     */
    @Nullable
    public ItemStack item(@NotNull String id) {
        if (!id.contains(":") || id.startsWith("minecraft:")) {
            Material material = Material.matchMaterial(id);

            if (material != null && material.isItem() && !material.isAir()) {
                return ItemStack.of(material);
            }
        }

        Delegate current = delegate;

        return current == null ? null : current.item(id);
    }

    /**
     * The id of the stack: the lowercase material key for vanilla items, or {@code <plugin>:<id>} for custom ones.
     */
    @NotNull
    public String id(@NotNull ItemStack stack) {
        Delegate current = delegate;

        if (current != null) {
            return current.id(stack);
        }

        return vanillaId(stack);
    }

    public void delegate(@Nullable Delegate delegate) {
        this.delegate = delegate;
    }

    @NotNull
    public static String vanillaId(@NotNull ItemStack stack) {
        return stack.getType().getKey().getKey();
    }

    public interface Delegate {

        @Nullable ItemStack item(@NotNull String id);

        @NotNull String id(@NotNull ItemStack stack);
    }
}
