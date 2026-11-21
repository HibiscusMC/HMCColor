package com.hibiscusmc.hmccolor.config;

import com.hibiscusmc.hmccolor.util.ColorUtil;
import org.bukkit.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ColorParsingTest {

    @Test
    void parsesSupportedFormats() {
        assertEquals(Color.fromRGB(0xCE2029), ColorUtil.parse("#CE2029"));
        assertEquals(Color.fromRGB(0xCE2029), ColorUtil.parse("#01CE2029"));
        assertEquals(Color.fromRGB(0xCE2029), ColorUtil.parse("ce2029"));
        assertEquals(Color.fromRGB(206, 32, 41), ColorUtil.parse("206, 32, 41"));
        assertEquals("#CE2029", ColorUtil.hex(Color.fromRGB(0xCE2029)));
        assertThrows(IllegalArgumentException.class, () -> ColorUtil.parse("nope"));
    }

    @Test
    void gradientHasRequestedSize() {
        assertEquals(14, ColorUtil.gradient(Color.fromRGB(0xD23635), 14).size());
        assertEquals(0, ColorUtil.gradient(Color.fromRGB(0xD23635), 0).size());
    }
}
