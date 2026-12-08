package land.chipmunk.parker2991.nitoribot.nightofnights.commands.Public;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandContext;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandInfo;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandSource;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandTrustLevels;
import land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;

import java.util.ArrayList;
import java.util.List;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil.convertColorString;

public final class HelpCommand implements CommandInfo {
    public HelpCommand () {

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
            "help",
            "hell",
            "?",
            "heko",
            "cmds",
            "commands"
        );
    }

    @Override
    public String getDescription () {
        return "see the list of commands the bot has";
    }

    @Override
    public List<String> getUsages () {
        return List.of("<command>");
    }

    public Component getCommands (NitoriBot bot) {
        List<Component> Public = new ArrayList<>();
        List<Component> Trusted = new ArrayList<>();
        List<Component> Admin = new ArrayList<>();
        List<Component> Owner = new ArrayList<>();

        for (CommandInfo commands : bot.commandManager.commands) {
            switch (commands.getTrustLevel()) {
                case CommandTrustLevels.PUBLIC -> Public.add(Component
                    .text(commands
                        .getAliases()
                        .getFirst() + " ")
                    .color(convertColorString(bot.config.colors.help.Public)));
                case CommandTrustLevels.TRUSTED -> Trusted.add(Component
                    .text(commands
                        .getAliases()
                        .getFirst() + " ")
                    .color(convertColorString(bot.config.colors.help.trusted)));
                case CommandTrustLevels.ADMIN -> Admin.add(Component
                    .text(commands
                        .getAliases()
                        .getFirst() + " ")
                    .color(convertColorString(bot.config.colors.help.admin)));
                case CommandTrustLevels.OWNER -> Owner.add(Component
                    .text(commands
                        .getAliases()
                        .getFirst() + " ")
                    .color(convertColorString(bot.config.colors.help.owner)));
                default -> {
                }
            }
        }

        return Component
            .empty()
            .append(Public)
            .appendNewline()
            .append(Trusted)
            .appendNewline()
            .append(Admin)
            .appendNewline()
            .append(Owner);
    }

    private Component getUsages (
        NitoriBot bot,
        List<String> usages
    ) {
        Component component = null;
        if (usages == null)
            component = Component
                .empty()
                .append(Component
                    .text("N/A")
                    .color(convertColorString(bot.config.colors.commands.secondary)));

        else
            component = Component
                .empty()
                .append(Component
                    .text(usages.toString())
                    .color(convertColorString(bot.config.colors.commands.secondary)))
                .color(convertColorString(bot.config.colors.commands.tertiary));

        return component;
    }

    private Component getCommand (
        NitoriBot bot,
        String[] command
    ) {
        Component component = null;

        for (CommandInfo commands : bot.commandManager.commands) {
            for (String aliases : commands.getAliases()) {
                if (aliases.equals(command[0]))
                    component = Component
                        .translatable(
                            "%s: %s\n%s: %s\n%s: %s\n%s: %s\n%s: %s",
                            Component
                                .text("Command")
                                .color(convertColorString(bot.config.colors.commands.primary)),
                            Component
                                .text(commands
                                    .getAliases()
                                    .getFirst())
                                .color(convertColorString(bot.config.colors.commands.secondary)),
                            Component
                                .text("Aliases")
                                .color(convertColorString(bot.config.colors.commands.primary)),
                            Component
                                .text(commands
                                    .getAliases()
                                    .toString())
                                .color(convertColorString(bot.config.colors.commands.secondary)),
                            Component
                                .text("Description")
                                .color(convertColorString(bot.config.colors.commands.primary)),
                            Component
                                .text(commands.getDescription())
                                .color(convertColorString(bot.config.colors.commands.secondary)),
                            Component
                                .text("Trust Level")
                                .color(convertColorString(bot.config.colors.commands.primary)),
                            Component
                                .text(commands
                                    .getTrustLevel()
                                    .toString())
                                .color(convertColorString(bot.config.colors.commands.secondary)),
                            Component
                                .text("Usages")
                                .color(convertColorString(bot.config.colors.commands.primary)),
                            getUsages(
                                bot,
                                commands.getUsages()
                            )
                        )
                        .color(convertColorString(bot.config.colors.commands.tertiary));
            }
        }
        return component;
    }

    @Override
    public Component execute (CommandContext context) {
        NitoriBot bot = context.bot();
        String[] args = context.args();
        CommandSource source = context.source();

        if (args.length != 0) {
            //  source.sendFeedback(bot, getCommand(bot, args));
            return getCommand(
                bot,
                args
            );
        }

        Component helpLayout = Component.translatable(
            "%s: (%s) (%s | %s | %s | %s) ›\n",
            Component
                .text("Commands")
                .color(convertColorString(bot.config.colors.commands.primary)),
            Component
                .text(String.valueOf(bot.commandManager.commands.size()))
                .color(convertColorString(bot.config.colors.integer)),
            Component
                .text("Public")
                .color(convertColorString(bot.config.colors.help.Public)),
            Component
                .text("Trusted")
                .color(convertColorString(bot.config.colors.help.trusted)),
            Component
                .text("Admin")
                .color(convertColorString(bot.config.colors.help.admin)),
            Component
                .text("Owner")
                .color(convertColorString(bot.config.colors.help.owner))
        );

        return Component
            .empty()
            .append(helpLayout)
            .append(Component.join(
                JoinConfiguration.separator(Component.space()),
                getCommands(bot)
            ))
            .color(ComponentUtil.convertColorString(bot.config.colors.commands.tertiary));
    }
}
