package com.hibiscusmc.hmccolor.config;

import com.hibiscusmc.hmccolor.item.ItemResolver;
import com.hibiscusmc.hmccolor.util.ColorUtil;
import com.hibiscusmc.hmccolor.util.Logger;
import com.hibiscusmc.hmccolor.util.TextUtil;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.datacomponent.item.DyedItemColor;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import lombok.AccessLevel;
import lombok.Getter;
import net.kyori.adventure.key.Key;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.intellij.lang.annotations.Subst;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An item defined in a config file.
 * <p>
 * The {@link ItemStack} is only built when {@link #stack(ItemResolver)} is first called, because custom item
 * ids can't be resolved until their plugins have loaded.
 */
@Getter
public class ConfigItem {

    public final static Set<String> COMPONENTS = Set.of(
            "custom_model_data", "item_model", "enchantment_glint_override", "hide_tooltip", "unbreakable",
            "color", "dyed_color"
    );

    private final String material;

    @Nullable
    private final String name;

    @Nullable
    private final List<String> lore;

    private final Map<String, Object> components;

    private final String path;

    @Getter(AccessLevel.NONE)
    private volatile ItemStack cached;

    public ConfigItem(
            @NotNull String material, @Nullable String name, @Nullable List<String> lore,
            @NotNull Map<String, Object> components, @NotNull String path
    ) {
        this.material = material;
        this.name = name;
        this.lore = lore;
        this.components = components;
        this.path = path;
    }

    @NotNull
    @Contract("_, _, _ -> new")
    public static ConfigItem of(@NotNull String material, @Nullable String name, @NotNull Map<String, Object> components) {
        return new ConfigItem(material, name, null, components, "");
    }

    /**
     * Builds an ordered component map from alternating keys and values.
     */
    @NotNull
    public static Map<String, Object> componentMap(@NotNull Object... keysAndValues) {
        Map<String, Object> components = new LinkedHashMap<>();

        for (int i = 0; i < keysAndValues.length; i += 2) {
            components.put((String) keysAndValues[i], keysAndValues[i + 1]);
        }

        return components;
    }

    /**
     * Whether only the material is set, so it can be written as a plain string.
     */
    public boolean simple() {
        return name == null && lore == null && components.isEmpty();
    }

    /**
     * Returns a fresh copy of the item. Falls back to a barrier when the id can't be resolved.
     */
    @NotNull
    public ItemStack stack(@NotNull ItemResolver resolver) {
        ItemStack base = cached;

        if (base == null) {
            base = resolve(resolver);
            cached = base;
        }

        return base.clone();
    }

    @NotNull
    private ItemStack resolve(ItemResolver resolver) {
        ItemStack stack = resolver.item(material);

        if (stack == null) {
            Logger.error("Invalid item id '{}' at '{}'", material, path);
            return ItemStack.of(Material.BARRIER);
        }

        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return stack;
        }

        if (name != null) {
            meta.itemName(TextUtil.parseItem(name));
        }

        if (lore != null) {
            meta.lore(lore.stream().map(TextUtil::parseItem).toList());
        }

        stack.setItemMeta(meta);

        components.forEach((key, value) -> applyComponent(stack, key, value));

        return stack;
    }

    private void applyComponent(ItemStack stack, String rawKey, Object value) {
        @Subst("namespace:key")
        String subst = rawKey;
        Key key = Key.key(subst);

        switch (key.value()) {
            case "custom_model_data" -> {
                CustomModelData.Builder builder = CustomModelData.customModelData();

                if (value instanceof List<?> list) {
                    list.forEach(element -> builder.addFloat(toFloat(element)));
                } else {
                    builder.addFloat(toFloat(value));
                }

                stack.setData(DataComponentTypes.CUSTOM_MODEL_DATA, builder.build());
            }

            case "item_model" -> stack.setData(DataComponentTypes.ITEM_MODEL, Key.key(String.valueOf(value)));

            case "enchantment_glint_override" ->
                    stack.setData(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, toBoolean(value));

            case "hide_tooltip" -> stack.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay()
                    .hideTooltip(toBoolean(value))
                    .build());

            case "unbreakable" -> {
                if (toBoolean(value)) {
                    stack.setData(DataComponentTypes.UNBREAKABLE);
                }
            }

            case "color", "dyed_color" -> {
                try {
                    stack.setData(DataComponentTypes.DYED_COLOR, DyedItemColor.dyedItemColor(ColorUtil.parse(String.valueOf(value))));
                } catch (IllegalArgumentException e) {
                    Logger.warning("Invalid color '{}' at '{}'", value, path);
                }
            }

            default -> Logger.warning("Unknown item component '{}' at '{}'", rawKey, path);
        }
    }

    private static float toFloat(Object value) {
        return value instanceof Number number ? number.floatValue() : Float.parseFloat(String.valueOf(value));
    }

    private static boolean toBoolean(Object value) {
        return value == null || Boolean.parseBoolean(String.valueOf(value));
    }
}
