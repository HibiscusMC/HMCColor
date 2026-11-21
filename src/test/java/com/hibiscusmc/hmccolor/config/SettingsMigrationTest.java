package com.hibiscusmc.hmccolor.config;

import com.hibiscusmc.hmccolor.module.ConfigModule;
import org.bukkit.Color;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import team.hypox.config.core.ConfigHolder;
import team.hypox.config.core.ConfigLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsMigrationTest {

    private final static String OLD_CONFIG = """
            title: <gradient:#aa3159:#8c0c0c>HMCColor
            rows: 5
            buttons:
              item:
                type: LEATHER_HORSE_ARMOR
                customModelData: 3
              inputSlot: 11
              outputSlot: 15
              baseColorGrid:
                type: SCROLLING
                normalGrid:
                  first: 3..5
                  second: 12..14
                  third: 21..23
                scrollingGrid:
                  row: 19..25
                  backwardSlot: 18
                  forwardSlot: 26
                  backwardItem:
                    type: ARROW
                    itemName: Scroll base-colors backwards
                    customModelData: 1
                  forwardItem:
                    nexoItem: arrow_forward
                baseColorItem:
                  type: LEATHER_HORSE_ARMOR
                  customModelData: 7
              subColorGrid:
                type: NORMAL
                autoFillColorGradient: false
                normalGrid:
                  rows:
                  - 37..43
                  - 46..52
                scrollingGrid:
                  row: 46..52
                  backwardsSlot: 36
                  forwardsSlot: 45
              effectButton: 54
              closeButton: 49
            blacklistedItems:
              nexoItems:
              - banned_nexo_id
              - nexo_hat
              crucibleItems:
              - banned_crucible_id
              itemsadderItems:
              - banned_itemsadder_id
              - ns:ia_hat
              gearyItems:
              - banned_geary_id
              types:
              - LEATHER_CHESTPLATE
            enableEffectsMenu: true
            effectItem:
              type: LEATHER_HORSE_ARMOR
              itemName: Effect Toggle
              customModelData: 11
              color: '#FFFCFC'
            effects:
              space_effect:
                name: Space Effect
                color: '#FCFC00'
                permission: hmccolor.effect.space
            colorPermission: hmccolor.dye
            noPermissionMessage: <red>You do not have access to this color!
            colors:
              red:
                baseColor:
                  name: <#D23635>Red
                  color: '#D23635'
                subColors:
                - name: <#FF0000>Light Red
                  color: '#FF0000'
                - name: <#CE2029>Fire Engine Red
                  color: '#01CE2029'
              light_blue:
                baseColor:
                  name: <#32ECE8>Light Blue
                  color: '#32ECE8'
                  permission: hmccolor.light
                subColors:
                - name: <#00BFFF>Deep Sky Blue
                  color: '#0CBFFF'
            closeButton:
              type: BARRIER
              itemName: <red>Close
            """;

    @TempDir
    Path directory;

    @Test
    void migratesOldConfig() throws IOException {
        Files.writeString(directory.resolve("config.yml"), OLD_CONFIG);

        ConfigLoader loader = ConfigModule.loader(directory);
        Settings settings = loader.load(Settings.class, "config.yml").get();

        assertEquals("<gradient:#aa3159:#8c0c0c>HMCColor", settings.title());
        assertEquals(5, settings.rows());

        assertEquals(11, settings.slots().input());
        assertEquals(15, settings.slots().output());
        assertEquals(54, settings.slots().effectsToggle());
        assertEquals(49, settings.slots().close());

        assertEquals(Settings.GridType.SCROLLING, settings.baseGrid().type());
        assertEquals(3, settings.baseGrid().normal().size());
        assertEquals(SlotRange.of(12, 14), settings.baseGrid().normal().get(1));
        assertEquals(SlotRange.of(19, 25), settings.baseGrid().scrolling().row());
        assertEquals(18, settings.baseGrid().scrolling().backward());
        assertEquals(26, settings.baseGrid().scrolling().forward());

        assertEquals(Settings.GridType.NORMAL, settings.subGrid().type());
        assertFalse(settings.subGrid().autoGradient());
        assertEquals(SlotRange.of(46, 52), settings.subGrid().normal().get(1));
        assertEquals(36, settings.subGrid().scrolling().backward());

        assertTrue(settings.effects().enabled());
        Settings.ColorEntry space = settings.effects().entries().get("space_effect");
        assertEquals("Space Effect", space.name());
        assertEquals(Color.fromRGB(0xFCFC00), space.color());
        assertEquals("hmccolor.effect.space", space.permission());

        assertEquals(2, settings.colors().size());

        Settings.ColorGroup red = settings.colors().get("red");
        assertEquals("<#D23635>Red", red.name());
        assertEquals(Color.fromRGB(0xD23635), red.color());
        assertEquals("", red.permission());
        assertEquals(2, red.subColors().size());
        assertEquals(Color.fromRGB(0xCE2029), red.subColors().get(1).color());

        Settings.ColorGroup lightBlue = settings.colors().get("light_blue");
        assertEquals("hmccolor.light", lightBlue.permission());
        assertEquals(Color.fromRGB(0x0CBFFF), lightBlue.subColors().getFirst().color());

        assertEquals(
                java.util.List.of("nexo:nexo_hat", "itemsadder:ns:ia_hat", "leather_chestplate"),
                settings.blacklist()
        );

        assertEquals("leather_horse_armor", settings.items().baseColor().material());
        assertEquals(7, settings.items().baseColor().components().get("custom_model_data"));
        assertEquals(3, settings.items().subColor().components().get("custom_model_data"));
        assertEquals("nexo:arrow_forward", settings.items().baseForward().material());
        assertEquals("Scroll base-colors backwards", settings.items().baseBackward().name());
        assertEquals("Effect Toggle", settings.items().effectsToggle().name());
        assertEquals("#FFFCFC", settings.items().effectsToggle().components().get("color"));
        assertEquals("barrier", settings.items().close().material());
        assertEquals("<red>Close", settings.items().close().name());

        String written = Files.readString(directory.resolve("config.yml"));
        assertTrue(written.contains("config-version: 2"));
        assertFalse(written.contains("buttons:"));
    }

    @Test
    void writesDefaults() throws IOException {
        ConfigHolder<Settings> holder = ConfigModule.loader(directory).load(Settings.class, "config.yml");

        assertEquals(9, holder.get().colors().size());
        assertEquals(7, holder.get().colors().get("red").subColors().size());

        ConfigHolder<Settings> reloaded = ConfigModule.loader(directory).load(Settings.class, "config.yml");

        assertEquals(holder.get().colors().get("pink").subColors().get(6).color(), Color.fromRGB(0xDE5D83));
        assertEquals(SlotRange.of(37, 43), reloaded.get().subGrid().normal().getFirst());

        Files.createDirectories(Path.of("build", "generated"));
        Files.copy(directory.resolve("config.yml"), Path.of("build", "generated", "default-config.yml"),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }
}
