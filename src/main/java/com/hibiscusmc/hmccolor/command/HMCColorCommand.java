package com.hibiscusmc.hmccolor.command;

import com.hibiscusmc.hmccolor.config.Messages;
import com.hibiscusmc.hmccolor.config.Settings;
import com.hibiscusmc.hmccolor.menu.MenuRequest;
import com.hibiscusmc.hmccolor.service.MenuService;
import com.hibiscusmc.hmccolor.service.Service;
import com.hibiscusmc.hmccolor.util.Logger;
import com.hibiscusmc.hmccolor.util.TextUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import team.hypox.config.core.ConfigException;
import team.hypox.config.core.ConfigHolder;
import team.unnamed.commandflow.annotated.CommandClass;
import team.unnamed.commandflow.annotated.annotation.Command;
import team.unnamed.commandflow.annotated.annotation.OptArg;
import team.unnamed.commandflow.annotated.annotation.Usage;
import team.unnamed.inject.Inject;

import java.util.Map;
import java.util.Set;

@Command(names = {"hmccolor"})
public class HMCColorCommand implements CommandClass {

    @Inject
    private Set<Service> services;

    @Inject
    private MenuService menus;

    @Inject
    private ConfigHolder<Settings> settings;

    @Inject
    private ConfigHolder<Messages> messages;

    @Inject
    private TextUtil text;

    @Command(names = {""}, permission = "hmccolor.commands.dye")
    public void base(CommandSender sender) {
        dye(sender, null);
    }

    @Command(names = "dye", permission = "hmccolor.commands.dye")
    @Usage("[player]")
    public void dye(CommandSender sender, @OptArg Player target) {
        Player player = target;

        if (player == null) {
            if (!(sender instanceof Player self)) {
                text.send(sender, messages.get().commands().invalidArgument());
                return;
            }

            player = self;
        }

        if (!player.equals(sender) && !sender.hasPermission("hmccolor.commands.dye.others")) {
            text.send(sender, messages.get().commands().noPermission());
            return;
        }

        menus.open(player, MenuRequest.standard());
    }

    @Command(names = "reload", permission = "hmccolor.commands.reload")
    public void reload(CommandSender sender) {
        try {
            settings.reload();
            messages.reload();
        } catch (ConfigException e) {
            Logger.error("Reload failed, keeping the previous configs", e);
            text.send(sender, messages.get().reloadFailed(), Map.of("error", String.valueOf(e.getMessage())));
            return;
        }

        for (Service service : services) {
            service.reload();
        }

        text.send(sender, messages.get().reloaded());
    }
}
