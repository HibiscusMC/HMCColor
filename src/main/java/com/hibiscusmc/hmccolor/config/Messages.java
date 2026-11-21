package com.hibiscusmc.hmccolor.config;

import lombok.Getter;
import team.hypox.config.core.annotation.Config;
import team.hypox.config.core.annotation.Section;

@Getter
@Config
@SuppressWarnings({"FieldMayBeFinal"})
public class Messages {

    private String prefix = "<gradient:#aa3159:#8c0c0c>HMCColor</gradient> <dark_gray>»</dark_gray> ";

    private String reloaded = "<prefix><green>Configs reloaded!";

    private String reloadFailed = "<prefix><red>Reload failed, keeping the previous configs: <error>";

    private String noPermission = "<prefix><red>You do not have access to this color!";

    private String noPermissionLore = "<red>You do not have access to this color!";

    private String playerNotFound = "<prefix><red>Player not found.";

    private String notDyeable = "<prefix><red>This item can't be dyed.";

    private Commands commands = new Commands();

    @Getter
    @Section
    @SuppressWarnings({"FieldMayBeFinal"})
    public static class Commands {

        private String noPermission = "<prefix><red>No permissions.";

        private String usage = "<prefix><gray>Command usage: <white>/<command> <usage>";

        private String invalidArgument = "<prefix><red>Invalid argument provided!";
    }
}
