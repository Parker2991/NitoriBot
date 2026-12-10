package land.chipmunk.parker2991.nitoribot.nightofnights.commands.admin;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandContext;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandSource;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandTrustLevels;
import net.kyori.adventure.text.Component;

import java.util.Arrays;
import java.util.List;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil.convertColorString;

public final class NetcmdCommand implements CommandInfo {
    @Override
    public CommandTrustLevels getTrustLevel () {
        return CommandTrustLevels.ADMIN;
    }

    @Override
    public boolean getPlayerChatOnly () {
        return true;
    }

    @Override
    public List<String> getAliases () {
        return List.of("netcmd");
    }

    @Override
    public String getDescription () {
        return "run a command within the bot on another server";
    }

    @Override
    public List<String> getUsages () {
        return List.of();
    }

    @Override
    public Component execute (CommandContext context) {
        final NitoriBot bot = context.bot();
        final String[] args = context.args();
        final CommandSource source = context.source();

        for (NitoriBot eachBot : bot.bots) {
            if (args[0]
                .toLowerCase()
                .equals(eachBot.options.serverName) || args[0].equals(eachBot.options.host + ":" + eachBot.options.port) || args[0].equals(eachBot.options.host)) {
                final Component cmdOutput = eachBot.commandManager.executeString(
                    source,
                    String.join(
                        " ",
                        Arrays.copyOfRange(
                            args,
                            1,
                            args.length
                        )
                    ),
                    null
                );
                if (cmdOutput == null)
                    return null;
                final Component component = Component
                    .empty()
                    .append(Component.translatable(
                        "[%s:%s] ",
                        Component
                            .text(eachBot.options.host)
                            .color(convertColorString(bot.config.colors.commands.primary)),
                        Component
                            .text(eachBot.options.port)
                            .color(convertColorString(bot.config.colors.commands.primary))
                    ))
                    .append(cmdOutput)
                    .color(convertColorString(bot.config.colors.commands.tertiary));
                source.sendFeedback(
                    bot,
                    component
                );
            } else {
                final Component cmdOutput = eachBot.commandManager.executeString(
                    source,
                    String.join(
                        " ",
                        args
                    ),
                    null
                );
                if (cmdOutput == null)
                    return null;
                final Component component = Component
                    .empty()
                    .append(Component.translatable(
                        "[%s:%s] ",
                        Component
                            .text(eachBot.options.host)
                            .color(convertColorString(bot.config.colors.commands.primary)),
                        Component
                            .text(eachBot.options.port)
                            .color(convertColorString(bot.config.colors.commands.primary))
                    ))
                    .append(cmdOutput)
                    .color(convertColorString(bot.config.colors.commands.tertiary));

                source.sendFeedback(
                    bot,
                    component
                );
            }
        }

        return null;
    }
}
