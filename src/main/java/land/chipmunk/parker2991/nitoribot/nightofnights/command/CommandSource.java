package land.chipmunk.parker2991.nitoribot.nightofnights.command;


import fluxer4j.data.models.Embed;
import fluxer4j.data.models.Message;
import fluxer4j.data.models.MessageRef;
import fluxer4j.gateway.data.MessageGatewayData;
import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.PlayerProfileData;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ChatType;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ParsedChatType;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.awt.*;
import java.util.List;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil.componentToAnsi;

public record CommandSource(
    PlayerProfileData sender,
    GenericEvent discordEvent,
    MessageGatewayData fluxerEvent,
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
                final String message = "```ansi\n" + componentToAnsi(component) + "\n```";
                final MessageEmbed embed = new EmbedBuilder()
                    .setColor(Color.BLUE)
                    .addField(
                        "Output",
                        message,
                        false
                    )
                    .build();

                if (discordEvent instanceof MessageReceivedEvent event) {
                    event
                        .getMessage()
                        .replyEmbeds(embed)
                        .queue();
                } else if (discordEvent instanceof SlashCommandInteractionEvent event) {
                    event
                        .replyEmbeds(embed)
                        .queue();
                }
            }
            case CommandMessageSource.FLUXER -> {
                final String ansiMessage = "```ansi\n" + componentToAnsi(component) + "\n```";
                final Message message = new Message();
                final Embed embed = new fluxer4j.embed.EmbedBuilder()
                    .addField(
                        "Output",
                        ansiMessage,
                        true
                    )
                    .withColor(0x0000ff)
                    .build();
                final MessageRef messageRef = new MessageRef();
                messageRef.setChannelId(fluxerEvent.getChannelId());
                messageRef.setMessageId(fluxerEvent.getId());

                message.setEmbeds(List.of(embed));
                message.setReference(messageRef);

                bot.fluxer.client
                    .getApi()
                    .sendMessage(
                        fluxerEvent.getChannelId(),
                        message
                    )
                    .join();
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