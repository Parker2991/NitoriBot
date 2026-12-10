package land.chipmunk.parker2991.nitoribot.nightofnights.commands.Public;

import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandContext;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandError;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandTrustLevels;
import net.kyori.adventure.text.Component;

import java.util.List;

public class ExtrasCommand implements CommandInfo {
    @Override
    public CommandTrustLevels getTrustLevel () {
        return CommandTrustLevels.PUBLIC;
    }

    @Override
    public List<String> getAliases () {
        return List.of("extras");
    }

    @Override
    public String getDescription () {
        return "";
    }

    @Override
    public List<String> getUsages () {
        return List.of();
    }

    @Override
    public boolean getPlayerChatOnly () {
        return false;
    }

    @Override
    public Component execute (CommandContext context) throws CommandError {
        return null;
    }
}
