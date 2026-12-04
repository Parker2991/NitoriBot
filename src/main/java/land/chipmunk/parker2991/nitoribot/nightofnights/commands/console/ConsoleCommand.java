package land.chipmunk.parker2991.nitoribot.nightofnights.commands.console;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandContext;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandError;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandTrustLevels;
import net.kyori.adventure.text.Component;

import java.util.List;

public final class ConsoleCommand implements CommandInfo {
    @Override
    public CommandTrustLevels getTrustLevel () {
        return CommandTrustLevels.CONSOLE;
    }

    @Override
    public List<String> getAliases () {
        return List.of("console");
    }

    @Override
    public String getDescription () {
        return "";
    }

    @Override
    public List<String> getUsages () {
        return List.of(
            "server/srv <all/servername>",
            "customchat <on/true/enable/off/false/disable>",
            "say <message>",
            "validate/validation/val <owner/o/admin/a/trusted/t>",
            "logging/togglelogging/logtoconsole <on/true/enable/off/false/disable>"
        );
    }

    @Override
    public boolean getPlayerChatOnly () {
        return false;
    }

    @Override
    public Component execute (CommandContext context) throws CommandError {
        final NitoriBot bot = context.bot();
        final String[] args = context.args();
        Component component = null;
        switch (args[0].toLowerCase()) {
            case "server" -> {
                for (final NitoriBot eachBot : bot.bots) {
                    if (eachBot.options.serverName.toLowerCase().equals(args[1])) {
                        eachBot.console.server = eachBot.options.serverName;
                        component = Component.text("Set the console server to " + eachBot.console.server);
                    }
                }
            }
        }

        return component;
    }
}
