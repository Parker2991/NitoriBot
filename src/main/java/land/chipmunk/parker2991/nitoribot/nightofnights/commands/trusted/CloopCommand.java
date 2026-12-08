package land.chipmunk.parker2991.nitoribot.nightofnights.commands.trusted;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandContext;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandTrustLevels;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.CloopData;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
    public Component execute (CommandContext context) {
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

                component = Component.translatable(
                    "added %s to the cloops with the interval %s",
                    Component.text(command),
                    Component.text(Long.parseLong(args[1]))
                );
            }

            case "remove" -> {
                bot.cloop.remove(Integer.parseInt(args[1]));
                component = Component.translatable(
                    "removed %s from the cloops",
                    Component.text(Integer.parseInt(args[1]))
                );
            }

            case "clear" -> {
                bot.cloop.clear();
                component = Component.text("Cleared the cloops");
            }

            case "list" -> {
                final List<Component> cloopList = new ArrayList<>();
                int i = 0;
                for (CloopData cloop : bot.cloop.list()) {
                    cloopList.add(Component.translatable(
                        "%s \u203a %s (%s)",
                        Component.text(i),
                        Component.text(cloop.command()),
                        Component.text(cloop.interval())
                    ));
                    cloopList.add(Component.newline());
                    i++;
                }

                component = Component
                    .empty()
                    .append(Component.translatable(
                        "Cloops (%s):",
                        Component.text(bot.cloop
                            .list()
                            .size())
                    ))
                    .append(Component.newline())
                    .append(cloopList);
            }

            default -> {
            }
        }

        return component;
    }
}
