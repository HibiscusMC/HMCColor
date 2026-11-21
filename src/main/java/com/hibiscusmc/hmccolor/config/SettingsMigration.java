package com.hibiscusmc.hmccolor.config;

import com.hibiscusmc.hmccolor.config.adapter.SlotRangeAdapter;
import com.hibiscusmc.hmccolor.util.Logger;
import team.hypox.config.core.ConfigValue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Converts the config.yml written by the Kotlin versions of HMCColor (version 1) to the current layout.
 */
final class SettingsMigration {

    private final static Set<String> KEEP = Set.of("title", "rows", "config-version");

    private final static Set<String> PLACEHOLDERS = Set.of(
            "banned_nexo_id", "banned_crucible_id", "banned_itemsadder_id", "banned_geary_id"
    );

    private SettingsMigration() {
    }

    static void toV2(ConfigValue root) {
        Map<String, Object> old = map(root.unwrap());
        if (old.isEmpty()) {
            return;
        }

        Map<String, Object> buttons = map(old.get("buttons"));
        Map<String, Object> baseGrid = map(buttons.get("baseColorGrid"));
        Map<String, Object> subGrid = map(buttons.get("subColorGrid"));

        Map<String, Object> next = new LinkedHashMap<>();

        Map<String, Object> slots = new LinkedHashMap<>();
        put(slots, "input", buttons.get("inputSlot"));
        put(slots, "output", buttons.get("outputSlot"));
        put(slots, "effects-toggle", buttons.get("effectButton"));
        put(slots, "close", buttons.get("closeButton"));
        putIfNotEmpty(next, "slots", slots);

        Object defaultItem = buttons.get("item");
        Map<String, Object> baseScrolling = map(baseGrid.get("scrollingGrid"));
        Map<String, Object> subScrolling = map(subGrid.get("scrollingGrid"));

        Map<String, Object> items = new LinkedHashMap<>();
        putItem(items, "base-color", first(baseGrid.get("baseColorItem"), defaultItem));
        putItem(items, "sub-color", first(subGrid.get("subColorItem"), defaultItem));
        putItem(items, "effect", defaultItem);
        putItem(items, "effects-toggle", old.get("effectItem"));
        putItem(items, "close", old.get("closeButton"));
        putItem(items, "base-backward", baseScrolling.get("backwardItem"));
        putItem(items, "base-forward", baseScrolling.get("forwardItem"));
        putItem(items, "sub-backward", subScrolling.get("backwardsItem"));
        putItem(items, "sub-forward", subScrolling.get("forwardsItem"));
        putIfNotEmpty(next, "items", items);

        Map<String, Object> base = new LinkedHashMap<>();
        put(base, "type", baseGrid.get("type"));

        Map<String, Object> normal = map(baseGrid.get("normalGrid"));
        List<Object> baseRows = new ArrayList<>();
        for (String key : List.of("first", "second", "third")) {
            if (normal.get(key) != null) {
                baseRows.add(normal.get(key));
            }
        }

        if (!baseRows.isEmpty()) {
            base.put("normal", baseRows);
        }

        putIfNotEmpty(base, "scrolling", scrolling(root, baseScrolling, "backwardSlot", "forwardSlot"));
        putIfNotEmpty(next, "base-grid", base);

        Map<String, Object> sub = new LinkedHashMap<>();
        put(sub, "type", subGrid.get("type"));
        put(sub, "auto-gradient", subGrid.get("autoFillColorGradient"));

        Object subRows = map(subGrid.get("normalGrid")).get("rows");
        if (subRows instanceof List<?> list && !list.isEmpty()) {
            sub.put("normal", list);
        }

        putIfNotEmpty(sub, "scrolling", scrolling(root, subScrolling, "backwardsSlot", "forwardsSlot"));
        putIfNotEmpty(next, "sub-grid", sub);

        Map<String, Object> effects = new LinkedHashMap<>();
        put(effects, "enabled", old.get("enableEffectsMenu"));

        if (old.get("effects") != null) {
            Map<String, Object> entries = new LinkedHashMap<>();

            map(old.get("effects")).forEach((id, effect) -> entries.put(id, entry(map(effect))));

            effects.put("entries", entries);
        }

        putIfNotEmpty(next, "effects", effects);

        if (old.get("colors") != null) {
            Map<String, Object> colors = new LinkedHashMap<>();

            map(old.get("colors")).forEach((id, group) -> colors.put(id, group(map(group))));

            next.put("colors", colors);
        }

        List<Object> blacklist = blacklist(map(old.get("blacklistedItems")));
        if (blacklist != null) {
            next.put("blacklist", blacklist);
        }

        if (old.containsKey("noPermissionMessage") || old.containsKey("colorPermission")) {
            Logger.log("The no-permission message moved to messages.yml, the old noPermissionMessage and colorPermission settings were dropped.");
        }

        for (String key : List.copyOf(old.keySet())) {
            if (!KEEP.contains(key)) {
                root.at(key).remove();
            }
        }

        next.forEach((key, value) -> root.at(key).set(value));
    }

    private static Map<String, Object> scrolling(ConfigValue root, Map<String, Object> grid, String backwardKey, String forwardKey) {
        Map<String, Object> scrolling = new LinkedHashMap<>();

        Object row = grid.get("row");
        put(scrolling, "row", row);
        put(scrolling, "backward", grid.get(backwardKey));
        put(scrolling, "forward", grid.get(forwardKey));

        if (row != null) {
            SlotRange range = SlotRangeAdapter.parse(root, String.valueOf(row));

            scrolling.putIfAbsent("backward", range.first() - 1);
            scrolling.putIfAbsent("forward", range.last() + 1);
        }

        return scrolling;
    }

    private static Map<String, Object> group(Map<String, Object> group) {
        Map<String, Object> result = new LinkedHashMap<>(entry(map(group.get("baseColor"))));

        List<Object> subColors = new ArrayList<>();
        if (group.get("subColors") instanceof List<?> list) {
            for (Object sub : list) {
                subColors.add(entry(map(sub)));
            }
        }

        result.put("sub-colors", subColors);

        return result;
    }

    private static Map<String, Object> entry(Map<String, Object> source) {
        Map<String, Object> entry = new LinkedHashMap<>();

        entry.put("name", source.get("name") == null ? "" : String.valueOf(source.get("name")));
        put(entry, "color", color(source.get("color")));
        entry.put("permission", source.get("permission") == null ? "" : String.valueOf(source.get("permission")));

        return entry;
    }

    private static Object color(Object raw) {
        if (raw instanceof Number number) {
            return String.format("#%06X", number.intValue() & 0xFFFFFF);
        }

        return raw;
    }

    private static List<Object> blacklist(Map<String, Object> source) {
        if (source.isEmpty()) {
            return null;
        }

        List<Object> blacklist = new ArrayList<>();

        add(blacklist, source.get("nexoItems"), "nexo:", false);
        add(blacklist, source.get("crucibleItems"), "mythicmobs:", false);
        add(blacklist, source.get("itemsadderItems"), "itemsadder:", false);
        add(blacklist, source.get("gearyItems"), "geary:", false);
        add(blacklist, source.get("types"), "", true);

        return blacklist;
    }

    private static void add(List<Object> target, Object source, String prefix, boolean lowercase) {
        if (!(source instanceof List<?> list)) {
            return;
        }

        for (Object element : list) {
            String id = String.valueOf(element);

            if (PLACEHOLDERS.contains(id)) {
                continue;
            }

            target.add(prefix + (lowercase ? id.toLowerCase(Locale.ROOT) : id));
        }
    }

    private static void putItem(Map<String, Object> target, String key, Object item) {
        if (item instanceof Map<?, ?>) {
            target.put(key, item(map(item)));
        }
    }

    private static Object item(Map<String, Object> source) {
        Map<String, Object> item = new LinkedHashMap<>();

        item.put("material", material(source));

        Object name = first(source.get("itemName"), first(source.get("displayName"), source.get("customName")));
        put(item, "name", name instanceof String string ? string : null);

        if (source.get("lore") instanceof List<?> lore && !lore.isEmpty()) {
            item.put("lore", lore.stream().map(String::valueOf).toList());
        }

        Map<String, Object> components = new LinkedHashMap<>();
        put(components, "custom_model_data", scalar(source.get("customModelData")));
        put(components, "item_model", scalar(source.get("itemModel")));
        put(components, "color", scalar(color(source.get("color"))));

        putIfNotEmpty(item, "components", components);

        return item.size() == 1 ? item.get("material") : item;
    }

    private static String material(Map<String, Object> source) {
        if (source.get("nexoItem") != null) {
            return "nexo:" + source.get("nexoItem");
        }

        if (source.get("crucibleItem") != null) {
            return "mythicmobs:" + source.get("crucibleItem");
        }

        if (source.get("itemsadderItem") != null) {
            return "itemsadder:" + source.get("itemsadderItem");
        }

        if (source.get("prefab") != null) {
            return "geary:" + source.get("prefab");
        }

        if (source.get("type") != null) {
            return String.valueOf(source.get("type")).toLowerCase(Locale.ROOT);
        }

        return "leather_horse_armor";
    }

    private static Object scalar(Object value) {
        return value instanceof Map<?, ?> || value instanceof List<?> ? null : value;
    }

    private static Object first(Object a, Object b) {
        return a != null ? a : b;
    }

    private static void put(Map<String, Object> target, String key, Object value) {
        if (value != null) {
            target.put(key, value);
        }
    }

    private static void putIfNotEmpty(Map<String, Object> target, String key, Map<String, Object> value) {
        if (!value.isEmpty()) {
            target.put(key, value);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object value) {
        return value instanceof Map<?, ?> ? (Map<String, Object>) value : Map.of();
    }
}
