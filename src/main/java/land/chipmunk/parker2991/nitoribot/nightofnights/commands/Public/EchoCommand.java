package land.chipmunk.parker2991.nitoribot.nightofnights.commands.Public;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandContext;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandTrustLevels;
import net.kyori.adventure.text.Component;

import java.util.List;

public final class EchoCommand implements CommandInfo {
    public EchoCommand () {

    }

    @Override
    public boolean getPlayerChatOnly () {
        return true;
    }

    @Override
    public CommandTrustLevels getTrustLevel () {
        return CommandTrustLevels.PUBLIC;
    }

    @Override
    public List<String> getAliases () {
        return List.of(
            "echo",
            "say"
        );
    }

    @Override
    public String getDescription () {
        return "make the bot say something";
    }

    @Override
    public List<String> getUsages () {
        return List.of("<message>");
    }

    @Override
    public Component execute (CommandContext context) {
        NitoriBot bot = context.bot();
        String args = String.join(
            " ",
            context.args()
        );
        if (args.startsWith("/")) {
            bot.chat.command(args.substring("/".length()));
        } else {
            bot.chat.message(args);
        }

        return null;
    }
}
