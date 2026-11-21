package com.hibiscusmc.hmccolor.config.adapter;

import com.hibiscusmc.hmccolor.util.ColorUtil;
import org.bukkit.Color;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.hypox.config.core.ConfigException;
import team.hypox.config.core.ConfigValue;
import team.hypox.config.core.adapter.Adapter;

import java.lang.reflect.Type;

public class ColorAdapter implements Adapter<Color> {

    @Override
    public Color read(@NotNull Type type, @NotNull ConfigValue source) {
        if (source.isMap() || source.isList()) {
            throw new ConfigException(source, "Expected a color like #RRGGBB");
        }

        String raw = String.valueOf(source.unwrap());

        try {
            return ColorUtil.parse(raw);
        } catch (IllegalArgumentException e) {
            throw new ConfigException(source, "Invalid color '" + raw + "', expected #RRGGBB", e);
        }
    }

    @Override
    public void write(@NotNull Type type, @Nullable Color value, @NotNull ConfigValue target) {
        if (value == null) {
            target.set(null);
            return;
        }

        target.set(ColorUtil.hex(value));
    }
}
