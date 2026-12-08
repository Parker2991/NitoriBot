package land.chipmunk.parker2991.nitoribot.nightofnights.modules;

import fluxer4j.gateway.data.MessageGatewayData;
import land.chipmunk.parker2991.nitoribot.nightofnights.Main;
import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.*;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.Public.*;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.admin.NetcmdCommand;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.console.ConsoleCommand;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.owner.KillCommand;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.owner.ServerEvalCommand;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.trusted.CloopCommand;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.trusted.ReconnectCommand;
import land.chipmunk.parker2991.nitoribot.nightofnights.commands.trusted.ValidateCommand;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil.convertColorString;

import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ChatType;
import land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.*;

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

    public Component execute (
        CommandSource source,
        String commandName,
        String[] args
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

            CommandContext context = new CommandContext(
                bot,
                args,
                source
            );

            if (Main.devModeEnabled) {
                String user = null;

                if (source
                    .source()
                    .equals(CommandMessageSource.CONSOLE))
                    user = "CONSOLE";

                else if (source.discordEvent() != null) {
                    final GenericEvent discordEvent = source.discordEvent();
                    if (discordEvent instanceof MessageReceivedEvent event) {
                        user = event
                            .getMember()
                            .getUser()
                            .getAsTag();
                    } else if (discordEvent instanceof SlashCommandInteractionEvent event) {
                        user = event
                            .getUser()
                            .getAsTag();
                    }
                } else if (source
                    .source()
                    .equals(CommandMessageSource.FLUXER)) {
                    user = source
                        .fluxerEvent()
                        .getAuthor()
                        .getUsername();
                } else {
                    user = source.sender().profile.getName();
                }

                final Component component = Component
                    .empty()

                    .append(Component.translatable(
                        "Username: %s | Server %s | Source: %s | Command: %s | Arguments: %s",
                        Component.text(user),
                        Component.text(bot.options.host + ":" + bot.options.port),
                        Component.text(source
                            .source()
                            .toString()),
                        Component.text(commandName),
                        Component.text(String.join(
                            " ",
                            args
                        ))
                    ));
                String message = ComponentUtil.componentToAnsi(component);

                LOGGER.info(message);
            }

            final int cmdTrustLevel = command
                .getTrustLevel()
                .level();

            if (cmdTrustLevel != 0 && cmdTrustLevel < 4 && source.source() != CommandMessageSource.CONSOLE) {
                if (source
                    .source()
                    .equals(CommandMessageSource.FLUXER)) {
                    final MessageGatewayData event = source.fluxerEvent();
                    final int userTrustLevel = getFluxerRoleTrustLevelAsInteger(event.getMember().getRoles());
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

                } else if (source
                    .source()
                    .equals(CommandMessageSource.DISCORD)) {
                    final GenericEvent discordEvent = source.discordEvent();
                    if (discordEvent instanceof MessageReceivedEvent event) {
                        final int userTrustLevel = getDiscordRoleTrustLevelAsInteger(event
                            .getMember()
                            .getRoles());

                        if (userTrustLevel < cmdTrustLevel) {
                            final Component playerTrustLevelComponent = convertTrustLevelIdToComponent(userTrustLevel);
                            final Component cmdTrustLevelComponent = convertTrustLevelIdToComponent(cmdTrustLevel);
                            //System.out.println(cmdTrustLevel);
                            throw new CommandError(Component.translatable(
                                "Your Trust Level (%s) does not meet the required Trust Level (%s) for the command: %s",
                                playerTrustLevelComponent,
                                cmdTrustLevelComponent,
                                Component.text(commandName)
                            ));
                        } else
                            throw new CommandError(Component.text("this command can only be ran in the bots discord channels!"));
                    }
                } else {
                    final int playerTrustLevel = source.sender().trustLevel.level();
                    if (!source.sender().alreadyValidated) {
                        if (args.length == 0)
                            throw new CommandError(Component.text("Please provide a hash"));
                        else {
                            if (args[0].equals(bot.validation.trustedHash))
                                source.sender().trustLevel = CommandTrustLevels.TRUSTED;
                            else if (args[0].equals(bot.validation.adminHash))
                                source.sender().trustLevel = CommandTrustLevels.ADMIN;
                            else if (args[0].equals(bot.validation.ownerHash))
                                source.sender().trustLevel = CommandTrustLevels.OWNER;
                        }

                        if (playerTrustLevel < cmdTrustLevel)
                            throw new CommandError(Component.text("Invalid Hash"));
                    }
                }
            }

            if (command.getPlayerChatOnly() == true && source.chatType() != ChatType.PLAYER)
                return null;

            if (source.source() != CommandMessageSource.CONSOLE && command
                .getTrustLevel()
                .level() == 4)
                throw new CommandError(Component.text("This command can only be ran via console!"));

            commandOutput = command.execute(context);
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
        String command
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
            args
        );
    }
}
