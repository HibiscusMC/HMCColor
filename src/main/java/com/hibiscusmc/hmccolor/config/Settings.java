package com.hibiscusmc.hmccolor.config;

import com.hibiscusmc.hmccolor.util.ColorUtil;
import lombok.Getter;
import org.bukkit.Color;
import team.hypox.config.core.ConfigValue;
import team.hypox.config.core.annotation.Comment;
import team.hypox.config.core.annotation.Config;
import team.hypox.config.core.annotation.Migration;
import team.hypox.config.core.annotation.Section;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
@Config(version = 2)
@SuppressWarnings({"FieldMayBeFinal"})
public class Settings {

    @Comment({
            "With a resource pack, use its glyph as the title:",
            "Nexo: <white><shift:-8><glyph:dye_menu>",
            "ItemsAdder: '<white>:img_offset_-8::img_dye_menu:'",
            "Vanilla RP: <white>"
    })
    private String title = "<gradient:#aa3159:#8c0c0c>HMCColor";

    private int rows = 6;

    @Comment("Allow dyeing any item, not just dyeable ones (needs a resource pack model that uses the dye tint).")
    private boolean dyeAnyItem = false;

    @Comment("Items that can't be dyed: a vanilla item id, or <plugin>:<id> for custom items, like nexo:my_item.")
    private List<String> blacklist = new ArrayList<>(List.of("leather_chestplate"));

    @Comment("Inventory slots, counted from 0. Use -1 to disable a button.")
    private Slots slots = new Slots();

    private Items items = new Items();

    private BaseGrid baseGrid = new BaseGrid();

    private SubGrid subGrid = new SubGrid();

    private Effects effects = new Effects();

    @Comment("An empty permission means everyone can use the color. Sub colors also need the permission of their base color.")
    private Map<String, ColorGroup> colors = defaultColors();

    @Migration(2)
    static void toV2(ConfigValue root) {
        SettingsMigration.toV2(root);
    }

    @Getter
    @Section
    @SuppressWarnings({"FieldMayBeFinal"})
    public static class Slots {

        private int input = 10;

        private int output = 16;

        private int effectsToggle = 53;

        private int close = -1;
    }

    @Getter
    @Section
    @SuppressWarnings({"FieldMayBeFinal"})
    public static class Items {

        @Comment("The swatch used for base colors, sub colors and effects. Its color, name and lore are replaced.")
        private ConfigItem baseColor = swatch();

        private ConfigItem subColor = swatch();

        private ConfigItem effect = swatch();

        private ConfigItem effectsToggle = ConfigItem.of(
                "leather_horse_armor", "Effect Toggle", ConfigItem.componentMap("custom_model_data", 11, "color", "#FFFCFC")
        );

        private ConfigItem close = ConfigItem.of("barrier", "<red>Close", Map.of());

        private ConfigItem baseBackward = ConfigItem.of(
                "arrow", "Scroll base-colors backwards", ConfigItem.componentMap("custom_model_data", 1)
        );

        private ConfigItem baseForward = ConfigItem.of(
                "arrow", "Scroll base-colors forward", ConfigItem.componentMap("custom_model_data", 2)
        );

        private ConfigItem subBackward = ConfigItem.of(
                "arrow", "Scroll sub-colors backwards", ConfigItem.componentMap("custom_model_data", 1)
        );

        private ConfigItem subForward = ConfigItem.of(
                "arrow", "Scroll sub-colors forward", ConfigItem.componentMap("custom_model_data", 2)
        );

        private static ConfigItem swatch() {
            return ConfigItem.of("leather_horse_armor", null, ConfigItem.componentMap("custom_model_data", 1));
        }
    }

    public enum GridType {
        NORMAL,
        SCROLLING
    }

    @Getter
    @Section
    @SuppressWarnings({"FieldMayBeFinal"})
    public static class Scrolling {

        private SlotRange row = SlotRange.of(19, 25);

        private int backward = 18;

        private int forward = 26;

        static Scrolling of(SlotRange row, int backward, int forward) {
            Scrolling scrolling = new Scrolling();

            scrolling.row = row;
            scrolling.backward = backward;
            scrolling.forward = forward;

            return scrolling;
        }
    }

    @Getter
    @Section
    @SuppressWarnings({"FieldMayBeFinal"})
    public static class BaseGrid {

        @Comment("NORMAL fills the slots in order, SCROLLING shows a single row you can scroll through.")
        private GridType type = GridType.NORMAL;

        private List<SlotRange> normal = new ArrayList<>(List.of(
                SlotRange.of(3, 5), SlotRange.of(12, 14), SlotRange.of(21, 23)
        ));

        private Scrolling scrolling = Scrolling.of(SlotRange.of(19, 25), 18, 26);
    }

    @Getter
    @Section
    @SuppressWarnings({"FieldMayBeFinal"})
    public static class SubGrid {

        private GridType type = GridType.NORMAL;

        @Comment("Ignore the listed sub colors and use a gradient of the base color instead.")
        private boolean autoGradient = true;

        private List<SlotRange> normal = new ArrayList<>(List.of(
                SlotRange.of(37, 43), SlotRange.of(46, 52)
        ));

        private Scrolling scrolling = Scrolling.of(SlotRange.of(46, 52), 36, 45);
    }

    @Getter
    @Section
    @SuppressWarnings({"FieldMayBeFinal"})
    public static class Effects {

        private boolean enabled = false;

        private Map<String, ColorEntry> entries = new LinkedHashMap<>(Map.of(
                "space-effect", ColorEntry.of("Space Effect", "#FCFC00", "hmccolor.effect.space")
        ));
    }

    @Getter
    @Section
    @SuppressWarnings({"FieldMayBeFinal"})
    public static class ColorEntry {

        private String name = "";

        private Color color = Color.WHITE;

        private String permission = "";

        static ColorEntry of(String name, String color, String permission) {
            ColorEntry entry = new ColorEntry();

            entry.name = name;
            entry.color = ColorUtil.parse(color);
            entry.permission = permission;

            return entry;
        }

        static ColorEntry tinted(String label, String color) {
            return of("<" + color + ">" + label, color, "");
        }
    }

    @Getter
    @Section
    @SuppressWarnings({"FieldMayBeFinal"})
    public static class ColorGroup {

        private String name = "";

        private Color color = Color.WHITE;

        private String permission = "";

        private List<ColorEntry> subColors = new ArrayList<>();

        static ColorGroup of(String label, String color, ColorEntry... subColors) {
            ColorGroup group = new ColorGroup();

            group.name = "<" + color + ">" + label;
            group.color = ColorUtil.parse(color);
            group.subColors = new ArrayList<>(List.of(subColors));

            return group;
        }
    }

    private static Map<String, ColorGroup> defaultColors() {
        Map<String, ColorGroup> colors = new LinkedHashMap<>();

        colors.put("red", ColorGroup.of("Red", "#D23635",
                ColorEntry.tinted("Light Red", "#FF0000"),
                ColorEntry.tinted("Fire Engine Red", "#CE2029"),
                ColorEntry.tinted("Tyrian Red", "#66023C"),
                ColorEntry.tinted("Red Violet", "#C71585"),
                ColorEntry.tinted("Raspberry Red", "#B3446C"),
                ColorEntry.tinted("Cerise Red", "#DE3163"),
                ColorEntry.tinted("Neon Red", "#FF6961")
        ));

        colors.put("orange", ColorGroup.of("Orange", "#EA5C2B",
                ColorEntry.tinted("Orange Peel", "#FF9F00"),
                ColorEntry.tinted("Light Orange", "#FFA500"),
                ColorEntry.tinted("Tangerine Orange", "#F28500"),
                ColorEntry.tinted("Pastel Orange", "#FFB347"),
                ColorEntry.tinted("Bright Orange", "#E24C00"),
                ColorEntry.tinted("Persimmon Orange", "#EC5800"),
                ColorEntry.tinted("Orange", "#FFA500")
        ));

        colors.put("blue", ColorGroup.of("Blue", "#3731B5",
                ColorEntry.tinted("France Blue", "#318CE7"),
                ColorEntry.tinted("Chelsea Blue", "#034694"),
                ColorEntry.tinted("Azure Blue", "#007FFF"),
                ColorEntry.tinted("Blue", "#0000FF"),
                ColorEntry.tinted("Braves Navy", "#13274F"),
                ColorEntry.tinted("Dark Blue", "#00008B"),
                ColorEntry.tinted("Cornflower Blue", "#6495ED")
        ));

        colors.put("light-blue", ColorGroup.of("Light Blue", "#32ECE8",
                ColorEntry.tinted("Chlorine Blue", "#0CAFFF"),
                ColorEntry.tinted("Deep Sky Blue", "#00BFFF"),
                ColorEntry.tinted("Electric Blue", "#7DF9FF"),
                ColorEntry.tinted("Light Sky Blue", "#87CEFA"),
                ColorEntry.tinted("Maya Blue", "#73C2FB"),
                ColorEntry.tinted("Aero Blue", "#7CB9E8"),
                ColorEntry.tinted("Ice Blue", "#99FFFF")
        ));

        colors.put("yellow", ColorGroup.of("Yellow", "#FFC900",
                ColorEntry.tinted("Golden Rod", "#FDDE6C"),
                ColorEntry.tinted("Lemon Yellow", "#FFF44F"),
                ColorEntry.tinted("Canary Yellow", "#FFEF00"),
                ColorEntry.tinted("Citrine Yellow", "#FFD00A"),
                ColorEntry.tinted("Lazer Lemon Yellow", "#F1FF62"),
                ColorEntry.tinted("Sunflower Yellow", "#E8DE2A"),
                ColorEntry.tinted("School Bus Yellow", "#FFD800")
        ));

        colors.put("pink", ColorGroup.of("Pink", "#FC35FA",
                ColorEntry.tinted("Flamingo Pink", "#FC8EAC"),
                ColorEntry.tinted("Watermelon Color", "#FC6C85"),
                ColorEntry.tinted("Fuchsia Pink", "#FF77FF"),
                ColorEntry.tinted("Hot Pink", "#FF69B4"),
                ColorEntry.tinted("Dark Pink", "#E75480"),
                ColorEntry.tinted("Pastel Pink", "#FFD1DC"),
                ColorEntry.tinted("Blush Pink", "#DE5D83")
        ));

        colors.put("white", ColorGroup.of("White", "#FFFFFF",
                ColorEntry.tinted("White", "#FFFFFF"),
                ColorEntry.tinted("Old Lace White", "#FDF5E6"),
                ColorEntry.tinted("Linen White", "#FAF0E6"),
                ColorEntry.tinted("White Smoke", "#F5F5F5"),
                ColorEntry.tinted("Light Gray", "#808080"),
                ColorEntry.tinted("Dark Gray", "#2A2727"),
                ColorEntry.tinted("Black", "#000000")
        ));

        colors.put("green", ColorGroup.of("Green", "#A3DA8D",
                ColorEntry.tinted("Lime Green", "#32CD32"),
                ColorEntry.tinted("Kelly Green", "#4CBB17"),
                ColorEntry.tinted("Chartreuse Green", "#7FFF00"),
                ColorEntry.tinted("Dark Green", "#006400"),
                ColorEntry.tinted("Forest Green", "#228B22"),
                ColorEntry.tinted("Neon Green", "#39FF14"),
                ColorEntry.tinted("Fern Green", "#4F7942")
        ));

        colors.put("purple", ColorGroup.of("Purple", "#8946A6",
                ColorEntry.tinted("Amethyst Purple", "#9966CC"),
                ColorEntry.tinted("Indigo Purple", "#4B0082"),
                ColorEntry.tinted("Dark Purple", "#551A8B"),
                ColorEntry.tinted("Grape Purple", "#6F2DA8"),
                ColorEntry.tinted("Electric Purple", "#BF00FF"),
                ColorEntry.tinted("Royal Purple", "#7851A9"),
                ColorEntry.tinted("Lilac Purple", "#B666D2")
        ));

        return colors;
    }
}
