package com.hibiscusmc.hmccolor.menu;

import com.hibiscusmc.hmccolor.color.Dyer;
import com.hibiscusmc.hmccolor.color.PaletteRegistry;
import com.hibiscusmc.hmccolor.config.Messages;
import com.hibiscusmc.hmccolor.config.Settings;
import com.hibiscusmc.hmccolor.item.ItemResolver;
import com.hibiscusmc.hmccolor.util.TextUtil;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import team.hypox.config.core.ConfigHolder;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

@Singleton
public class ColorMenuFactory {

    @Inject
    private ConfigHolder<Settings> settingsHolder;

    @Inject
    private ConfigHolder<Messages> messagesHolder;

    @Inject
    private PaletteRegistry palettes;

    @Inject
    private MenuLayout layout;

    @Inject
    private MenuTracker tracker;

    @Inject
    private Dyer dyer;

    @Inject
    private ItemResolver items;

    @Inject
    private TextUtil text;

    @NotNull
    public ColorMenu create(@NotNull Player player, @NotNull MenuRequest request) {
        return new ColorMenu(
                player, request, settingsHolder.get(), messagesHolder, palettes.palette(), layout.get(),
                dyer, items, text, tracker
        );
    }
}
