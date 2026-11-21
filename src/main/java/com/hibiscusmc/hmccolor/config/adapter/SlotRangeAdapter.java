package com.hibiscusmc.hmccolor.config.adapter;

import com.hibiscusmc.hmccolor.config.SlotRange;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.hypox.config.core.ConfigException;
import team.hypox.config.core.ConfigValue;
import team.hypox.config.core.adapter.Adapter;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SlotRangeAdapter implements Adapter<SlotRange> {

    @Override
    public SlotRange read(@NotNull Type type, @NotNull ConfigValue source) {
        if (source.isMap()) {
            throw new ConfigException(source, "Expected a range like 3..5, a number or a list of numbers");
        }

        if (source.isList()) {
            List<Integer> slots = new ArrayList<>();

            for (ConfigValue element : source.elements()) {
                slots.add(number(element, String.valueOf(element.unwrap())));
            }

            return new SlotRange(List.copyOf(slots));
        }

        return parse(source, String.valueOf(source.unwrap()).trim());
    }

    @Override
    public void write(@NotNull Type type, @Nullable SlotRange value, @NotNull ConfigValue target) {
        if (value == null || value.size() == 0) {
            target.set(null);
            return;
        }

        if (value.size() == 1) {
            target.set(value.first());
            return;
        }

        if (value.contiguous()) {
            target.set(value.first() + ".." + value.last());
            return;
        }

        target.set(value.slots());
    }

    /**
     * Reads {@code a..b}, {@code a-b} or a single number.
     */
    @NotNull
    public static SlotRange parse(@NotNull ConfigValue owner, @NotNull String raw) {
        int separator = raw.indexOf("..");
        int length = 2;

        if (separator < 0) {
            separator = raw.indexOf('-', 1);
            length = 1;
        }

        if (separator < 0) {
            int slot = number(owner, raw);

            return new SlotRange(List.of(slot));
        }

        int first = number(owner, raw.substring(0, separator));
        int last = number(owner, raw.substring(separator + length));

        if (last < first) {
            throw new ConfigException(owner, "Invalid range '" + raw + "', the first slot is after the last");
        }

        return SlotRange.of(first, last);
    }

    private static int number(ConfigValue owner, String raw) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new ConfigException(owner, "Invalid slot '" + raw + "'", e);
        }
    }
}
