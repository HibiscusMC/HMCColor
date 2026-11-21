package com.hibiscusmc.hmccolor.config;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * An ordered group of inventory slots, usually a contiguous range.
 */
public record SlotRange(@NotNull List<Integer> slots) {

    @NotNull
    public static SlotRange of(int first, int last) {
        List<Integer> slots = new ArrayList<>();

        for (int slot = first; slot <= last; slot++) {
            slots.add(slot);
        }

        return new SlotRange(List.copyOf(slots));
    }

    public int size() {
        return slots.size();
    }

    public boolean contiguous() {
        for (int i = 1; i < slots.size(); i++) {
            if (slots.get(i) != slots.get(i - 1) + 1) {
                return false;
            }
        }

        return true;
    }

    public int first() {
        return slots.getFirst();
    }

    public int last() {
        return slots.getLast();
    }
}
