package land.chipmunk.parker2991.nitoribot.nightofnights.commands.Public;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandContext;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandSource;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandTrustLevels;
import net.kyori.adventure.text.Component;

import java.util.List;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil.convertColorString;

public final class RCCommand implements CommandInfo {
    public RCCommand () {
    }

    @Override
    public boolean getPlayerChatOnly () {
        return false;
    }


    @Override
    public CommandTrustLevels getTrustLevel () {
        return CommandTrustLevels.PUBLIC;
    }

    @Override
    public List<String> getAliases () {
        return List.of(
            "rc",
            "refillcore"
        );
    }

    @Override
    public String getDescription () {
        return "refill the bots core";
    }

    @Override
    public List<String> getUsages () {
        return null;
    }

    @Override
    public Component execute (CommandContext context) {
        NitoriBot bot = context.bot();
        CommandSource source = context.source();

        bot.core.move();

        return Component
            .text("Refilling core")
            .color(convertColorString(bot.config.colors.commands.primary));
    }
}
