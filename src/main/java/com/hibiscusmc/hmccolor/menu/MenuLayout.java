package com.hibiscusmc.hmccolor.menu;

import com.hibiscusmc.hmccolor.config.Settings;
import com.hibiscusmc.hmccolor.config.SlotRange;
import com.hibiscusmc.hmccolor.util.Logger;
import team.hypox.config.core.ConfigHolder;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The validated slots of the menu. Slots outside the menu or used twice are logged and disabled (-1).
 */
@Singleton
public class MenuLayout {

    @Inject
    private ConfigHolder<Settings> settingsHolder;

    private volatile Layout layout;

    public Layout get() {
        return layout;
    }

    public void rebuild() {
        layout = Layout.of(settingsHolder.get());
    }

    public record Layout(
            int rows, int input, int output, int effectsToggle, int close,
            Settings.GridType baseType, List<int[]> baseNormal, int[] baseRow, int baseBackward, int baseForward,
            Settings.GridType subType, List<int[]> subNormal, int[] subRow, int subBackward, int subForward
    ) {

        static Layout of(Settings settings) {
            int rows = settings.rows();

            if (rows < 1 || rows > 6) {
                Logger.warning("'rows' must be between 1 and 6, got {}", rows);
                rows = Math.clamp(rows, 1, 6);
            }

            Claims claims = new Claims(rows * 9);

            Settings.Slots slots = settings.slots();
            Settings.BaseGrid base = settings.baseGrid();
            Settings.SubGrid sub = settings.subGrid();

            int input = claims.single("slots.input", slots.input());
            int output = claims.single("slots.output", slots.output());
            int effectsToggle = claims.single("slots.effects-toggle", slots.effectsToggle());
            int close = claims.single("slots.close", slots.close());

            List<int[]> baseNormal = new ArrayList<>();
            int[] baseRow = new int[0];
            int baseBackward = -1;
            int baseForward = -1;

            if (base.type() == Settings.GridType.NORMAL) {
                for (SlotRange range : base.normal()) {
                    baseNormal.add(claims.range("base-grid.normal", range));
                }
            } else {
                baseRow = claims.range("base-grid.scrolling.row", base.scrolling().row());
                baseBackward = claims.single("base-grid.scrolling.backward", base.scrolling().backward());
                baseForward = claims.single("base-grid.scrolling.forward", base.scrolling().forward());
            }

            List<int[]> subNormal = new ArrayList<>();
            int[] subRow = new int[0];
            int subBackward = -1;
            int subForward = -1;

            if (sub.type() == Settings.GridType.NORMAL) {
                for (SlotRange range : sub.normal()) {
                    subNormal.add(claims.range("sub-grid.normal", range));
                }
            } else {
                subRow = claims.range("sub-grid.scrolling.row", sub.scrolling().row());
                subBackward = claims.single("sub-grid.scrolling.backward", sub.scrolling().backward());
                subForward = claims.single("sub-grid.scrolling.forward", sub.scrolling().forward());
            }

            return new Layout(
                    rows, input, output, effectsToggle, close,
                    base.type(), List.copyOf(baseNormal), baseRow, baseBackward, baseForward,
                    sub.type(), List.copyOf(subNormal), subRow, subBackward, subForward
            );
        }

        /**
         * The number of colors the sub grid shows at once.
         */
        public int subCapacity() {
            if (subType == Settings.GridType.SCROLLING) {
                return subRow.length;
            }

            int capacity = 0;

            for (int[] row : subNormal) {
                capacity += row.length;
            }

            return capacity;
        }
    }

    private static final class Claims {

        private final int size;

        private final Set<Integer> used = new HashSet<>();

        private Claims(int size) {
            this.size = size;
        }

        private int single(String key, int slot) {
            if (slot < 0) {
                return -1;
            }

            return claim(key, slot) ? slot : -1;
        }

        private int[] range(String key, SlotRange range) {
            List<Integer> valid = new ArrayList<>();

            for (int slot : range.slots()) {
                if (claim(key, slot)) {
                    valid.add(slot);
                }
            }

            return valid.stream().mapToInt(Integer::intValue).toArray();
        }

        private boolean claim(String key, int slot) {
            if (slot < 0 || slot >= size) {
                Logger.warning("Slot {} of '{}' is outside the menu (0 to {}), it is disabled", slot, key, size - 1);
                return false;
            }

            if (!used.add(slot)) {
                Logger.warning("Slot {} of '{}' is already used by another entry, it is disabled", slot, key);
                return false;
            }

            return true;
        }
    }
}
