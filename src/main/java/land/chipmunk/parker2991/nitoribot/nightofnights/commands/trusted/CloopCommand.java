package land.chipmunk.parker2991.nitoribot.nightofnights.commands.trusted;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandContext;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandError;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandTrustLevels;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.CloopData;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil.convertColorString;

public final class CloopCommand implements CommandInfo {
    @Override
    public CommandTrustLevels getTrustLevel () {
        return CommandTrustLevels.TRUSTED;
    }

    @Override
    public List<String> getAliases () {
        return List.of("cloop");
    }

    @Override
    public String getDescription () {
        return "run cloops via the bots core";
    }

    @Override
    public List<String> getUsages () {
        return List.of(
            "add <interval> <command>",
            "remove <index>",
            "clear",
            "list"
        );
    }

    @Override
    public boolean getPlayerChatOnly () {
        return true;
    }

    @Override
    public Component execute (CommandContext context) throws CommandError {
        final NitoriBot bot = context.bot();
        final String[] args = context.args();
        Component component = null;

        switch (args[0]) {
            case "add" -> {
                String command = String.join(
                    " ",
                    Arrays.copyOfRange(
                        args,
                        2,
                        args.length
                    )
                );
                bot.cloop.add(
                    command,
                    Long.parseLong(args[1])
                );

                component = Component
                    .translatable(
                        "added %s to the cloops with the interval %s",
                        Component
                            .text(command)
                            .color(convertColorString(bot.config.colors.commands.secondary)),
                        Component
                            .text(Long.parseLong(args[1]))
                            .color(convertColorString(bot.config.colors.integer))
                    )
                    .color(convertColorString(bot.config.colors.commands.primary));
            }

            case "remove" -> {
                int index = Integer.parseInt(args[1]);
                if (bot.cloop.getCloop(index) == null)
                    throw new CommandError(Component
                        .translatable(
                            "Cloop ID %s does not exist!",
                            Component
                                .text(index)
                                .color(convertColorString(bot.config.colors.integer))
                        )
                        .color(convertColorString(bot.config.colors.commands.primary)));

                bot.cloop.remove(Integer.parseInt(args[1]));
                component = Component
                    .translatable(
                        "removed ID %s from the cloops",
                        Component
                            .text(Integer.parseInt(args[1]))
                            .color(convertColorString(bot.config.colors.integer))
                    )
                    .color(convertColorString(bot.config.colors.commands.primary));
            }

            case "clear" -> {
                bot.cloop.clear();
                component = Component
                    .text("Cleared the cloops")
                    .color(convertColorString(bot.config.colors.commands.primary));
            }

            case "list" -> {
                final List<Component> cloopList = new ArrayList<>();
                int i = 0;
                for (CloopData cloop : bot.cloop.list()) {
                    cloopList.add(Component
                        .translatable(
                            "%s \u203a %s (%s)",
                            Component
                                .text(i)
                                .color(convertColorString(bot.config.colors.integer)),
                            Component
                                .text(cloop.command())
                                .color(convertColorString(bot.config.colors.commands.secondary)),
                            Component
                                .text(cloop.interval())
                                .color(convertColorString(bot.config.colors.integer))
                        )
                        .color(convertColorString(bot.config.colors.commands.primary)));
                    cloopList.add(Component.newline());
                    i++;
                }

                component = Component
                    .empty()
                    .append(Component.translatable(
                        "Cloops (%s):",
                        Component
                            .text(bot.cloop
                                .list()
                                .size())
                            .color(convertColorString(bot.config.colors.integer))
                    ))
                    .append(Component.newline())
                    .append(cloopList)
                    .color(convertColorString(bot.config.colors.commands.primary));
            }

            default -> {
            }
        }

        return component;
    }
}
