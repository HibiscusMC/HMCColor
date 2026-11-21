package com.hibiscusmc.hmccolor.service;

import com.hibiscusmc.hmccolor.config.Messages;
import com.hibiscusmc.hmccolor.util.TextUtil;
import org.bukkit.command.CommandSender;
import team.hypox.config.core.ConfigHolder;
import team.unnamed.commandflow.CommandManager;
import team.unnamed.commandflow.annotated.AnnotatedCommandTreeBuilder;
import team.unnamed.commandflow.annotated.CommandClass;
import team.unnamed.commandflow.annotated.part.PartInjector;
import team.unnamed.commandflow.annotated.part.defaults.DefaultsModule;
import team.unnamed.commandflow.bukkit.BukkitMapCommandManager;
import team.unnamed.commandflow.bukkit.factory.BukkitModule;
import team.unnamed.commandflow.command.Command;
import team.unnamed.commandflow.exception.ArgumentParseException;
import team.unnamed.commandflow.exception.CommandUsage;
import team.unnamed.commandflow.exception.NoPermissionsException;
import team.unnamed.inject.Inject;

import java.util.Map;
import java.util.Set;

public class CommandService implements Service {

    @Inject
    private Set<CommandClass> commands;

    @Inject
    private ConfigHolder<Messages> messagesHolder;

    @Inject
    private TextUtil text;

    @Override
    public void start() {
        PartInjector injector = PartInjector.create();
        injector.install(new DefaultsModule());
        injector.install(new BukkitModule());

        CommandManager manager = new BukkitMapCommandManager("hmccolor");
        AnnotatedCommandTreeBuilder treeBuilder = AnnotatedCommandTreeBuilder.create(injector);

        manager.getErrorHandler().addExceptionHandler(CommandUsage.class, (namespace, part) -> {
            CommandSender sender = namespace.getObject(CommandSender.class, "sender");
            String label = namespace.getObject(String.class, "label");
            Command command = part.getCommand();

            text.send(sender, messagesHolder.get().commands().usage(), Map.of(
                    "command", label,
                    "usage", TextUtil.plain(command.getUsage())
            ));

            return true;
        });

        manager.getErrorHandler().addExceptionHandler(NoPermissionsException.class, (namespace, error) -> {
            CommandSender sender = namespace.getObject(CommandSender.class, "sender");

            text.send(sender, messagesHolder.get().commands().noPermission());

            return true;
        });

        manager.getErrorHandler().addExceptionHandler(ArgumentParseException.class, (namespace, error) -> {
            Messages messages = messagesHolder.get();

            CommandSender sender = namespace.getObject(CommandSender.class, "sender");
            String message = error.getMessage() == null ? "" : error.getMessage();

            if (message.toLowerCase().contains("player.offline")) {
                text.send(sender, messages.playerNotFound());
            } else {
                text.send(sender, messages.commands().invalidArgument());
            }

            return true;
        });

        for (CommandClass command : commands) {
            manager.registerCommands(treeBuilder.fromClass(command));
        }
    }

    @Override
    public void reload() {
    }

    @Override
    public void stop() {
    }
}
