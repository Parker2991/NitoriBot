package land.chipmunk.parker2991.nitoribot.nightofnights.commands.trusted;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandContext;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandTrustLevels;
import net.kyori.adventure.text.Component;

import java.util.List;

public final class ReconnectCommand implements CommandInfo {
    public ReconnectCommand () {
    }

    @Override
    public boolean getPlayerChatOnly () {
        return true;
    }


    @Override
    public CommandTrustLevels getTrustLevel () {
        return CommandTrustLevels.TRUSTED;
    }

    @Override
    public List<String> getAliases () {
        return List.of(
            "reconnect",
            "end"
        );
    }

    @Override
    public List<String> getUsages () {
        return null;
    }

    @Override
    public String getDescription () {
        return "reconnect the bot";
    }

    @Override
    public Component execute (CommandContext context) {
        NitoriBot bot = context.bot();

        bot.session.disconnect("Reconnect Command");

        return null;
    }
}
