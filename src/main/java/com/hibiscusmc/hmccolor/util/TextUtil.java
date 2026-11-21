package com.hibiscusmc.hmccolor.util;

import com.hibiscusmc.hmccolor.config.Messages;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.intellij.lang.annotations.Subst;
import org.jetbrains.annotations.NotNull;
import team.hypox.config.core.ConfigHolder;
import team.unnamed.inject.Inject;
import team.unnamed.inject.Singleton;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Singleton
public class TextUtil {

    private final static MiniMessage MINI_MESSAGE
            = MiniMessage.miniMessage();

    @Inject
    private ConfigHolder<Messages> messages;

    public void send(@NotNull Audience audience, String string) {
        send(audience, string, Map.of());
    }

    /**
     * Sends a MiniMessage string, resolving {@code <prefix>} and the given placeholders. Values are not parsed
     * as MiniMessage unless they are components.
     */
    public void send(@NotNull Audience audience, String string, @NotNull Map<String, Object> data) {
        if (string == null || string.isEmpty()) {
            return;
        }

        List<TagResolver> resolvers = new ArrayList<>();
        resolvers.add(Placeholder.parsed("prefix", messages.get().prefix()));

        for (Map.Entry<String, Object> entry : data.entrySet()) {
            @Subst("id")
            String key = entry.getKey();
            Object value = entry.getValue();

            if (value instanceof Component component) {
                resolvers.add(Placeholder.component(key, component));
                continue;
            }

            resolvers.add(Placeholder.unparsed(key, String.valueOf(value)));
        }

        audience.sendMessage(MINI_MESSAGE.deserialize(string, TagResolver.resolver(resolvers)));
    }

    @NotNull
    public static Component parse(@NotNull String string) {
        if (string.isEmpty()) {
            return Component.empty();
        }

        return MINI_MESSAGE.deserialize(string);
    }

    @NotNull
    public static String plain(@NotNull Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }

    /**
     * Parses an item name or lore line: white by default and never italic.
     */
    @NotNull
    public static Component parseItem(@NotNull String string) {
        if (string.isEmpty()) {
            return Component.empty();
        }

        return MINI_MESSAGE.deserialize(string)
                .colorIfAbsent(NamedTextColor.WHITE)
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }
}
