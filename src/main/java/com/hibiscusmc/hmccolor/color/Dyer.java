package com.hibiscusmc.hmccolor.color;

import com.hibiscusmc.hmccolor.config.Settings;
import com.hibiscusmc.hmccolor.item.ItemResolver;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.DyedItemColor;
import io.papermc.paper.datacomponent.item.PotionContents;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.hypox.config.core.ConfigHolder;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class Dyer {

    @Inject
    private ConfigHolder<Settings> settingsHolder;

    @Inject
    private ItemResolver items;

    /**
     * The dye color of the item, or null if it has none.
     */
    @Nullable
    public Color color(@NotNull ItemStack stack) {
        DyedItemColor dyed = stack.getData(DataComponentTypes.DYED_COLOR);

        if (dyed != null) {
            return dyed.color();
        }

        PotionContents potion = stack.getData(DataComponentTypes.POTION_CONTENTS);

        return potion == null ? null : potion.customColor();
    }

    public boolean canHoldColor(@NotNull ItemStack stack) {
        if (stack.hasData(DataComponentTypes.DYED_COLOR) || stack.hasData(DataComponentTypes.POTION_CONTENTS)) {
            return true;
        }

        Tag<Material> dyeable = Bukkit.getTag(Tag.REGISTRY_ITEMS, NamespacedKey.minecraft("dyeable"), Material.class);

        if (dyeable != null && dyeable.isTagged(stack.getType())) {
            return true;
        }

        return settingsHolder.get().dyeAnyItem();
    }

    /**
     * Whether the item can be dyed and isn't blacklisted.
     */
    public boolean isDyeable(@NotNull ItemStack stack) {
        if (stack.isEmpty() || !canHoldColor(stack)) {
            return false;
        }

        String id = items.id(stack);

        for (String blacklisted : settingsHolder.get().blacklist()) {
            if (blacklisted.equalsIgnoreCase(id)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Returns a dyed copy of the item.
     */
    @NotNull
    public ItemStack dye(@NotNull ItemStack stack, @NotNull Color color) {
        ItemStack dyed = stack.clone();
        PotionContents potion = dyed.getData(DataComponentTypes.POTION_CONTENTS);

        if (potion != null && !dyed.hasData(DataComponentTypes.DYED_COLOR)) {
            PotionContents.Builder builder = PotionContents.potionContents()
                    .potion(potion.potion())
                    .customName(potion.customName())
                    .addCustomEffects(potion.customEffects())
                    .customColor(color);

            dyed.setData(DataComponentTypes.POTION_CONTENTS, builder.build());

            return dyed;
        }

        dyed.setData(DataComponentTypes.DYED_COLOR, DyedItemColor.dyedItemColor(color));

        return dyed;
    }
}
