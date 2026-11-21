package com.hibiscusmc.hmccolor.color;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public record BaseColor(@NotNull ColorOption option, @NotNull List<ColorOption> subColors) {

}
