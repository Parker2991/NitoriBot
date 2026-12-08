package land.chipmunk.parker2991.nitoribot.nightofnights.modules;

import fluxer4j.Fluxer4JBot;
import fluxer4j.data.models.Channel;
import fluxer4j.data.models.Message;
import fluxer4j.gateway.data.MessageGatewayData;
import land.chipmunk.parker2991.nitoribot.nightofnights.Main;
import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandMessageSource;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandSource;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ChatType;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;
import land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.login.clientbound.ClientboundLoginFinishedPacket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil.componentToAnsi;

// totally not taken from the discord module :tm:
public class FluxerModule implements Listener {
    private final NitoriBot bot;
    private static final Logger LOGGER = LoggerFactory.getLogger(FluxerModule.class);
    private final List<String> fluxerQueue = new ArrayList<>();
    public Channel channel;
    public Fluxer4JBot client;

    private Component chatTypes (
        ChatType chatType,
        Component component
    ) {
        return switch (chatType) {
            case ChatType.PLAYER -> Component.translatable(
                "[P] %s",
                component
            );
            case ChatType.DISGUISED -> Component.translatable(
                "[D] %s",
                component
            );
            case ChatType.SYSTEM -> Component.translatable(
                "[S] %s",
                component
            );
        };
    }

    @Override
    public void chatMessageReceived (
        ChatType chatType,
        Component component
    ) {
        final Component message = chatTypes(
            chatType,
            component
        );

        sendComponent(message);
    }

    private void sendFluxerMessage (String message) {
        fluxerQueue.add(message);
    }

    @Override
    public void fluxerMessageReceived (MessageGatewayData event) {
        if (event.getChannelId() != (bot.options.fluxerChannelId))
            return;

        if (event
            .getAuthor()
            .isBot())
            return;

        if (event
            .getContent()
            .startsWith(String.valueOf(bot.config.fluxer.prefix))) {
            final String command = event
                .getContent()
                .substring(bot.config.fluxer.prefix.length());
            final CommandSource source = new CommandSource(
                null,
                null,
                event,
                CommandMessageSource.FLUXER,
                null,
                null
            );
            final Component output = bot.commandManager.executeString(
                source,
                command
            );


            if (output != null) source.sendFeedback(
                bot,
                output
            );
            return;
        }

        Component component = Component
            .translatable(
                "[%s] %s \u203a %s",
                Component.translatable(
                    "%s%s %s",
                    Component
                        .text("Nitori")
                        .color(NamedTextColor.BLUE),
                    Component
                        .text("Bot")
                        .color(NamedTextColor.GREEN),
                    Component
                        .text("Fluxer")
                        .color(NamedTextColor.DARK_BLUE)
                ),
                Component
                    .text(event
                        .getAuthor()
                        .getUsername())
                    .color(NamedTextColor.GRAY),
                Component
                    .text(event.getContent())
                    .color(NamedTextColor.GRAY)
            )
            .color(NamedTextColor.AQUA);

        bot.chat.tellraw(
            "@a",
            component
        );
    }

    @Override
    public void packetReceived (Packet packet) {
        if (packet instanceof ClientboundLoginFinishedPacket) {
            if (!bot.config.fluxer.enabled)
                return; //im a fucking idiot LOL basically i copied over the discord module
            bot.scheduler.scheduleAtFixedRate(
                () -> {
                    if (fluxerQueue.isEmpty())
                        return;
                    try {
                        final Message message = new Message();
                        message.setContent("```ansi\n" + String.join(
                            "\n",
                            fluxerQueue
                        ) + "\n```");
                        client
                            .getApi()
                            .sendMessage(
                                bot.options.fluxerChannelId,
                                message
                            )
                            .join();
                    } catch (Exception e) {
                        LOGGER.error(
                            "{}",
                            FluxerModule.class,
                            e
                        );
                    }
                    fluxerQueue.clear();
                },
                0,
                2000,
                TimeUnit.MILLISECONDS
            );
        }
    }

    private void sendComponent (
        Component component
    ) {
        final String message = componentToAnsi(component);

        try {
            sendFluxerMessage(message);
        } catch (Exception e) {
            LOGGER.error(
                "{}",
                FluxerModule.class,
                e
            );
        }
    }

    public FluxerModule (NitoriBot bot) {
        this.bot = bot;

        if (bot.config.fluxer.enabled) {
            client = Main.fluxerClient;
        }
        bot.listenerManager.addListener(this);
    }
}
