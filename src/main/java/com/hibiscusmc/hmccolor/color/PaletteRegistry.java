package com.hibiscusmc.hmccolor.color;

import com.hibiscusmc.hmccolor.config.Settings;
import com.hibiscusmc.hmccolor.menu.MenuLayout;
import com.hibiscusmc.hmccolor.util.ColorUtil;
import lombok.Getter;
import org.bukkit.Color;
import org.jetbrains.annotations.NotNull;
import team.hypox.config.core.ConfigHolder;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.ArrayList;
import java.util.List;

@Singleton
public class PaletteRegistry {

    @Inject
    private ConfigHolder<Settings> settingsHolder;

    @Inject
    private MenuLayout layout;

    @Getter
    private volatile Palette palette = new Palette(List.of(), List.of());

    /**
     * Rebuilds the palette from the current settings and menu layout.
     */
    public void rebuild() {
        Settings settings = settingsHolder.get();
        MenuLayout.Layout current = layout.get();

        int gradientSteps = settings.subGrid().type() == Settings.GridType.NORMAL
                ? current.subCapacity()
                : current.subRow().length * 2;

        List<BaseColor> colors = new ArrayList<>();

        for (Settings.ColorGroup group : settings.colors().values()) {
            List<String> basePermissions = permissions(group.permission());
            ColorOption base = new ColorOption(group.name(), group.color(), basePermissions);

            List<ColorOption> subColors = new ArrayList<>();

            if (settings.subGrid().autoGradient() || group.subColors().isEmpty()) {
                for (Color color : ColorUtil.gradient(group.color(), gradientSteps)) {
                    subColors.add(new ColorOption("", color, basePermissions));
                }
            } else {
                for (Settings.ColorEntry entry : group.subColors()) {
                    List<String> permissions = new ArrayList<>(basePermissions);
                    permissions.addAll(permissions(entry.permission()));

                    subColors.add(new ColorOption(entry.name(), entry.color(), List.copyOf(permissions)));
                }
            }

            colors.add(new BaseColor(base, List.copyOf(subColors)));
        }

        List<ColorOption> effects = new ArrayList<>();

        if (settings.effects().enabled()) {
            for (Settings.ColorEntry entry : settings.effects().entries().values()) {
                effects.add(new ColorOption(entry.name(), entry.color(), permissions(entry.permission())));
            }
        }

        palette = new Palette(List.copyOf(colors), List.copyOf(effects));
    }

    @NotNull
    private List<String> permissions(String permission) {
        return permission == null || permission.isBlank() ? List.of() : List.of(permission.trim());
    }
}
