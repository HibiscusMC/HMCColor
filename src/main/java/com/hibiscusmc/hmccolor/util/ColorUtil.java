package com.hibiscusmc.hmccolor.util;

import org.bukkit.Color;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public final class ColorUtil {

    private ColorUtil() {
    }

    /**
     * Parses {@code #RRGGBB}, {@code #AARRGGBB} (the alpha is dropped), {@code RRGGBB} or {@code r, g, b}.
     *
     * @throws IllegalArgumentException if the text is not a color
     */
    @NotNull
    public static Color parse(@NotNull String raw) {
        String text = raw.trim();

        if (text.contains(",")) {
            String[] parts = text.split(",");

            if (parts.length != 3) {
                throw new IllegalArgumentException("Expected r, g, b but got '" + raw + "'");
            }

            return Color.fromRGB(
                    Integer.parseInt(parts[0].trim()),
                    Integer.parseInt(parts[1].trim()),
                    Integer.parseInt(parts[2].trim())
            );
        }

        if (text.startsWith("#")) {
            text = text.substring(1);
        }

        if (text.length() == 8) {
            text = text.substring(2);
        }

        if (text.length() != 6) {
            throw new IllegalArgumentException("Expected #RRGGBB but got '" + raw + "'");
        }

        return Color.fromRGB(Integer.parseInt(text, 16));
    }

    @NotNull
    public static String hex(@NotNull Color color) {
        return String.format("#%06X", color.asRGB());
    }

    /**
     * Builds a gradient from a lighter to a darker shade of the color.
     */
    @NotNull
    public static List<Color> gradient(@NotNull Color primary, int steps) {
        List<Color> colors = new ArrayList<>();

        if (steps <= 0) {
            return colors;
        }

        float[] hsb = rgbToHsb(primary.getRed(), primary.getGreen(), primary.getBlue());

        int light = hsbToRgb(hsb[0], hsb[1], Math.min(hsb[2] * 1.5f, 1.0f));
        int dark = hsbToRgb(hsb[0], hsb[1], Math.max(hsb[2] * 0.5f, 0.0f));

        float[] lightHsb = rgbToHsb(light >> 16 & 0xFF, light >> 8 & 0xFF, light & 0xFF);
        float[] darkHsb = rgbToHsb(dark >> 16 & 0xFF, dark >> 8 & 0xFF, dark & 0xFF);

        float hueDiff = (lightHsb[0] - darkHsb[0]) / steps;
        float saturationDiff = (lightHsb[1] - darkHsb[1]) / steps;
        float brightnessDiff = (lightHsb[2] - darkHsb[2]) / steps;

        for (int step = 0; step < steps; step++) {
            int rgb = hsbToRgb(
                    lightHsb[0] - hueDiff * step,
                    lightHsb[1] - saturationDiff * step,
                    lightHsb[2] - brightnessDiff * step
            );

            colors.add(Color.fromRGB(rgb & 0xFFFFFF));
        }

        return colors;
    }

    private static float[] rgbToHsb(int r, int g, int b) {
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));

        float brightness = max / 255.0f;
        float saturation = max != 0 ? (max - min) / (float) max : 0;
        float hue = 0;

        if (saturation != 0) {
            float red = (max - r) / (float) (max - min);
            float green = (max - g) / (float) (max - min);
            float blue = (max - b) / (float) (max - min);

            if (r == max) {
                hue = blue - green;
            } else if (g == max) {
                hue = 2.0f + red - blue;
            } else {
                hue = 4.0f + green - red;
            }

            hue /= 6.0f;

            if (hue < 0) {
                hue += 1.0f;
            }
        }

        return new float[]{hue, saturation, brightness};
    }

    private static int hsbToRgb(float hue, float saturation, float brightness) {
        int v = (int) (brightness * 255.0f + 0.5f);

        if (saturation == 0) {
            return v << 16 | v << 8 | v;
        }

        float h = (hue - (float) Math.floor(hue)) * 6.0f;
        float f = h - (float) Math.floor(h);

        int p = (int) (brightness * (1.0f - saturation) * 255.0f + 0.5f);
        int q = (int) (brightness * (1.0f - saturation * f) * 255.0f + 0.5f);
        int t = (int) (brightness * (1.0f - saturation * (1.0f - f)) * 255.0f + 0.5f);

        return switch ((int) h) {
            case 0 -> v << 16 | t << 8 | p;

            case 1 -> q << 16 | v << 8 | p;

            case 2 -> p << 16 | v << 8 | t;

            case 3 -> p << 16 | q << 8 | v;

            case 4 -> t << 16 | p << 8 | v;

            default -> v << 16 | p << 8 | q;
        };
    }
}
