package com.hibiscusmc.hmccolor.color;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public record Palette(@NotNull List<BaseColor> colors, @NotNull List<ColorOption> effects) {

}
