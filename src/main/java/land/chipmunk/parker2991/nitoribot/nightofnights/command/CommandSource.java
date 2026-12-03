package land.chipmunk.parker2991.nitoribot.nightofnights.command;


import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ChatType;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ParsedChatType;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.PlayerProfileData;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil.componentToAnsi;

import land.chipmunk.parker2991.nitoribot.nightofnights.discord.SlashCommandEvent;
import net.dv8tion.jda.api.events.Event;
import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.List;

public record CommandSource(
    PlayerProfileData sender,
    GenericEvent discordEvent,
    CommandMessageSource source,
    ChatType chatType,
    ParsedChatType parsedChatType
) {
    public void sendFeedback (
        NitoriBot bot,
        Component component
    ) {
        switch (source) {
            case CommandMessageSource.INGAME -> {
                final String selector = String.format(
                    "@p[nbt={UUID:uuid(\"%s\")}]",
                    sender.uuid
                );

                if (parsedChatType() == ParsedChatType.COMMANDSPY)
                    bot.chat.tellraw(
                        selector,
                        component
                    );
                else
                    bot.chat.tellraw(
                        "@a",
                        component
                    );
            }
            case CommandMessageSource.DISCORD -> {
                if (discordEvent instanceof MessageReceivedEvent event) {
                    final String message = "```ansi\n" + componentToAnsi(component) + "\n```";
                    event
                        .getMessage()
                        .reply(message)
                        .queue();
                } else if (discordEvent instanceof SlashCommandInteractionEvent event) {
                    final String message = "```ansi\n" + componentToAnsi(component) + "\n```";
                    event.reply(message).queue();
                }
            }
            case CommandMessageSource.CONSOLE -> {
                Component host = Component
                    .text(String.format(
                        "[%s:%s] ",
                        bot.options.host,
                        bot.options.port
                    ))
                    .color(NamedTextColor.BLUE);
                Component format = Component
                    .empty()
                    .append(host)
                    .append(component);
                bot.logger.command(componentToAnsi(format));
            }
        }
    }

    public void sendError (
        NitoriBot bot,
        Component message
    ) {
        final Component component = Component
            .empty()
            .append(Component.space())
            .append(message)
            .color(NamedTextColor.RED);

        this.sendFeedback(
            bot,
            component
        );
    }
}