package land.chipmunk.parker2991.nitoribot.nightofnights.modules;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.chatattestation.util.SigningResult;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.*;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.Public.*;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.admin.NetcmdCommand;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.console.ConsoleCommand;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.owner.KillCommand;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.owner.ServerEvalCommand;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.trusted.CloopCommand;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.trusted.ReconnectCommand;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.trusted.ValidateCommand;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ChatType;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil.convertColorString;

public final class CommandManagerModule {
    public final List<CommandInfo> commands = new ArrayList<>();
    private final NitoriBot bot;
    private static final Logger LOGGER = LoggerFactory.getLogger(CommandManagerModule.class);

    public CommandManagerModule (NitoriBot bot) throws IOException {
        this.bot = bot;
        registerCommand(new EchoCommand());
        registerCommand(new HelpCommand());
        registerCommand(new ReconnectCommand());
        registerCommand(new RCCommand());
        registerCommand(new MCServerCommand());
        registerCommand(new TestCommand());
        registerCommand(new InfoCommand());
        registerCommand(new ListCommand());
        registerCommand(new PlayerInfoCommand());
        registerCommand(new CoreCommand());
        registerCommand(new ValidateCommand());
        registerCommand(new KillCommand());
        registerCommand(new NetmsgCommand());
        registerCommand(new RTPCommand());
        registerCommand(new ServerEvalCommand());
        registerCommand(new NetcmdCommand());
        registerCommand(new WeatherCommand());
        registerCommand(new ConsoleCommand());
        registerCommand(new CloopCommand());
    }

    public void registerCommand (CommandInfo command) {
        commands.add(command);
        commands.sort(Comparator.comparing((commands) -> commands
            .getAliases()
            .getFirst()));
    }

    public CommandInfo getCommand (String getCommand) {
        for (CommandInfo command : commands) {
            for (String aliases : command.getAliases()) {
                if (getCommand.equals(aliases))
                    return command;
            }
        }
        return null;
    }


    private Component convertTrustLevelIdToComponent (int id) {
        return switch (id) {
            case 1 -> Component
                .text(CommandTrustLevels.TRUSTED.toString())
                .color(convertColorString(bot.config.colors.help.trusted));
            case 2 -> Component
                .text(CommandTrustLevels.ADMIN.toString())
                .color(convertColorString(bot.config.colors.help.admin));
            case 3 -> Component
                .text(CommandTrustLevels.OWNER.toString())
                .color(convertColorString(bot.config.colors.help.owner));
            default -> Component
                .text(CommandTrustLevels.PUBLIC.toString())
                .color(convertColorString(bot.config.colors.help.Public));
        };
    }

    public int getFluxerRoleTrustLevelAsInteger (List<Long> roles) {
        int trustLevel = 0;
        final var configRoles = bot.config.fluxer.roles;

        for (Long role : roles) {
            if (role.equals(configRoles.trusted))
                trustLevel = CommandTrustLevels.TRUSTED.level();
            if (role.equals(configRoles.admin))
                trustLevel = CommandTrustLevels.ADMIN.level();
            if (role.equals(configRoles.owner))
                trustLevel = CommandTrustLevels.OWNER.level();
        }

        return trustLevel;
    }

    private int getDiscordRoleTrustLevelAsInteger (List<Role> role) {
        int trustLevel = 0;
        final var configRoles = bot.config.discord.roles;

        for (Role roles : role) {
            final String roleName = roles.getName();
            if (roleName.equals(configRoles.trusted))
                trustLevel = CommandTrustLevels.TRUSTED.level();
            if (roleName.equals(configRoles.admin))
                trustLevel = CommandTrustLevels.ADMIN.level();
            if (roleName.equals(configRoles.owner))
                trustLevel = CommandTrustLevels.OWNER.level();
        }

        return trustLevel;
    }

    private CommandTrustLevels convertHashToTrustLevel (String[] args) {
        CommandTrustLevels trustLevel = CommandTrustLevels.PUBLIC;

        if (args[0].equals(bot.validation.trustedHash))
            trustLevel = CommandTrustLevels.TRUSTED;
        else if (args[0].equals(bot.validation.adminHash))
            trustLevel = CommandTrustLevels.ADMIN;
        else if (args[0].equals(bot.validation.ownerHash))
            trustLevel = CommandTrustLevels.OWNER;
        return trustLevel;
    }

    public Component execute (
        CommandSource source,
        String commandName,
        String[] args,
        SigningResult signingResult
    ) {
        Component commandOutput = null;
        try {
            CommandInfo command = getCommand(commandName.toLowerCase());

            if (command == null)
                throw new CommandError(Component.translatable(
                    "%s%s%s %s",
                    Component.translatable("command.unknown.command"),
                    Component.text("\n"),
                    Component
                        .text(commandName)
                        .color(NamedTextColor.GRAY),
                    Component.translatable("command.context.here")
                ));


            String[] arguments = args;

            final int cmdTrustLevel = command
                .getTrustLevel()
                .level();

            if (cmdTrustLevel != 0 && cmdTrustLevel < 4 && source.source() != CommandMessageSource.CONSOLE) {
                int userTrustLevel = 0;

                switch (source.source()) {
                    case CommandMessageSource.FLUXER -> userTrustLevel = getFluxerRoleTrustLevelAsInteger(source
                        .fluxerEvent()
                        .getMember()
                        .getRoles());
                    case CommandMessageSource.DISCORD -> {
                        if (source.discordEvent() instanceof MessageReceivedEvent event) {
                            userTrustLevel = getDiscordRoleTrustLevelAsInteger(event
                                .getMember()
                                .getRoles());
                        } else {
                            throw new CommandError(Component.text("this command can only be ran in the bots discord channels!"));
                        }

                    }
                    case CommandMessageSource.INGAME -> {
                        if (args.length == 0)
                            throw new CommandError(Component.text("Please provide a hash"));
                        else {
                            source.sender().trustLevel = convertHashToTrustLevel(args);

                            if (source.sender().trustLevel.level() > 0) {
                                userTrustLevel = source.sender().trustLevel.level();
                                final String joinedArguments = String
                                    .join(
                                        " ",
                                        args
                                    )
                                    .substring(16);
                                String[] splitArguments = joinedArguments.split(" ");
                                arguments = Arrays.copyOfRange(
                                    splitArguments,
                                    1,
                                    splitArguments.length
                                );
                            }
                        }
                    }
                }

                if (userTrustLevel < cmdTrustLevel) {
                    final Component playerTrustLevelComponent = convertTrustLevelIdToComponent(userTrustLevel);
                    final Component cmdTrustLevelComponent = convertTrustLevelIdToComponent(cmdTrustLevel);
                    throw new CommandError(Component.translatable(
                        "Your Trust Level (%s) does not meet the required Trust Level (%s) for the command: %s",
                        playerTrustLevelComponent,
                        cmdTrustLevelComponent,
                        Component.text(commandName)
                    ));
                }
            }

            CommandContext context = new CommandContext(
                bot,
                arguments,
                source
            );

            if (command.getPlayerChatOnly() == true && source.chatType() != ChatType.PLAYER)
                return null;

            if (source.source() != CommandMessageSource.CONSOLE && command
                .getTrustLevel()
                .level() == 4)
                throw new CommandError(Component.text("This command can only be ran via console!"));

            commandOutput = command.execute(context);

            if (source
                .source()
                .equals(CommandMessageSource.INGAME))
                source.sender().trustLevel = CommandTrustLevels.PUBLIC;
        } catch (CommandError error) {
            source.sendError(
                bot,
                error.message()
            );
        } catch (Exception error) {
            source.sendError(
                bot,
                Component.translatable("command.failed")
            );

            LOGGER.error(
                "{}",
                CommandManagerModule.class,
                error
            );
        }

        return commandOutput;
    }

    public Component executeString (
        CommandSource source,
        String command,
        SigningResult signingResult
    ) {
        String[] splitArguments = command.split(" ");
        String commandName = splitArguments[0];
        final String[] args = Arrays.copyOfRange(
            splitArguments,
            1,
            splitArguments.length
        );

        return this.execute(
            source,
            commandName,
            args,
            signingResult
        );
    }
}
