package land.chipmunk.parker2991.nitoribot.nightofnights.modules;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.chatattestation.ChatAttestation;
import land.chipmunk.parker2991.nitoribot.nightofnights.chatattestation.enums.SigningStatus;
import land.chipmunk.parker2991.nitoribot.nightofnights.chatattestation.util.SigningResult;
import land.chipmunk.parker2991.nitoribot.nightofnights.chatparsers.kaboom.ChipmunkModChatParser;
import land.chipmunk.parker2991.nitoribot.nightofnights.chatparsers.kaboom.KaboomChatParser;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ChatTranslationsData;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ChatType;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ParseChatData;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.PlayerMessageData;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;
import land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundDisguisedChatPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundPlayerChatPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundChatCommandPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundChatPacket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;

public final class ChatModule implements Listener {
    private final List<ParseChatData> chatParsers = new ArrayList<>();
    private static final Logger LOGGER = LoggerFactory.getLogger(ChatModule.class);
    private final NitoriBot bot;

    public ChatModule (NitoriBot bot) {
        this.bot = bot;

        chatParsers.add(new KaboomChatParser(bot));
        chatParsers.add(new ChipmunkModChatParser(bot));

        bot.listenerManager.addListener(this);
    }

    private Component getChatTypeWithCA (
        ChatType chatType,
        SigningResult signingResult
    ) {
        String chatTypeAsString = null;
        if (chatType.equals(ChatType.PLAYER))
            chatTypeAsString = "P";
        else if (chatType.equals(ChatType.DISGUISED))
            chatTypeAsString = "D";
        else if (chatType.equals(ChatType.SYSTEM))
            chatTypeAsString = "S";

        Component component = null;
        switch (signingResult.status()) {
            case SigningStatus.INVALID_SIGNATURE -> component = Component
                .text(chatTypeAsString)
                .color(NamedTextColor.RED);
            case SigningStatus.NO_PAYLOAD -> component = Component
                .text(chatTypeAsString)
                .color(NamedTextColor.RED);
            case SigningStatus.NO_SUCH_KEY -> component = Component
                .text(chatTypeAsString)
                .color(NamedTextColor.RED);
            case SigningStatus.NEEDS_SIGNATURE -> component = Component
                .text(chatTypeAsString)
                .color(NamedTextColor.RED);
            case SigningStatus.REUSED_SIGNATURE -> component = Component
                .text(chatTypeAsString)
                .color(NamedTextColor.LIGHT_PURPLE);
            case SigningStatus.VALID_UNVERIFIED -> component = Component
                .text(chatTypeAsString)
                .color(NamedTextColor.YELLOW);
            case SigningStatus.VERIFIED -> component = Component
                .text(chatTypeAsString)
                .color(NamedTextColor.GREEN);
        }

        return component;
    }

    public List<ParseChatData> chatParsers () {
        return Collections.unmodifiableList(chatParsers);
    }

    @Override
    public void packetReceived (Packet packet) {
        switch (packet) {
            case ClientboundSystemChatPacket p -> systemChat(p);
            case ClientboundPlayerChatPacket p -> playerChat(p);
            case ClientboundDisguisedChatPacket p -> disguisedChat(p);
            default -> {
            }
        }
    }

    public String parseChatTypes (int chatType) {
        List<String> translations = new ArrayList<>();

        for (ChatTranslationsData translation : bot.registry.chatTypes) {
            translations.add(translation.chat.translation_key);
        }

        return translations.get(chatType);
    }

    public void systemChat (ClientboundSystemChatPacket packet) {
        final Component message = packet.getContent();

        if (message instanceof final TranslatableComponent translatableComponent) {
            final String key = translatableComponent.key();

            if (key.equals("advMode.setCommand.success") || key.equals("multiplayer.message_not_delivered") || key.equals("advMode.notAllowed"))
                return;
        }

        final SigningResult signingResult = parseMessage(
            ChatType.SYSTEM,
            message,
            null
        );

        for (Listener listener : bot.listenerManager.listeners()) {
            listener.systemChatReceived(message);

            if (signingResult != null) {
                listener.chatMessageReceived(
                    Component
                        .translatable(
                            "[%s]",
                            getChatTypeWithCA(
                                ChatType.SYSTEM,
                                signingResult
                            )
                        )
                        .color(NamedTextColor.GRAY),
                    message
                );
            } else {
                listener.chatMessageReceived(
                    Component
                        .translatable(
                            "[%s]",
                            Component.text("S")
                        )
                        .color(NamedTextColor.GRAY),
                    message
                );
            }
        }
    }

    public void disguisedChat (ClientboundDisguisedChatPacket packet) {
        Component getMessage = packet.getMessage();
        Component targetUsername = packet.getName();

        Component message;

        final String parseChatTypes = parseChatTypes(packet
            .getChatType()
            .id());

        if (packet
            .getChatType()
            .id() == 4) {
            message = getMessage;
        } else {
            message = Component.translatable(
                parseChatTypes,
                targetUsername,
                getMessage
            );
        }


        SigningResult signingResult = parseMessage(
            ChatType.DISGUISED,
            message,
            new PlayerMessageData(
                bot.players.getPlayerByUsername(ComponentUtil.componentToString(packet.getName())),
                packet.getMessage(),
                ChatType.DISGUISED,
                packet.getName()
            )
        );

        for (Listener listener : bot.listenerManager.listeners()) {
            if (signingResult != null) {
                listener.chatMessageReceived(
                    Component
                        .translatable(
                            "[%s]",
                            getChatTypeWithCA(
                                ChatType.DISGUISED,
                                signingResult
                            )
                        )
                        .color(NamedTextColor.GRAY),
                    message
                );
            } else {
                listener.chatMessageReceived(
                    Component
                        .translatable(
                            "[%s]",
                            Component.text("D")
                        )
                        .color(NamedTextColor.GRAY),
                    message
                );
            }
        }
    }

    public void playerChat (
        ClientboundPlayerChatPacket packet
    ) {
        final Component unsignedContent = packet.getUnsignedContent();
        final Component content = Component.text(packet.getContent());

        SigningResult signingResult = parseMessage(
            ChatType.PLAYER,
            unsignedContent,
            new PlayerMessageData(
                bot.players.getPlayerUUID(packet.getSender()),
                content,
                ChatType.PLAYER,
                Objects.requireNonNull(bot.players.getPlayerUUID(packet.getSender())).displayName
            )
        );

        for (Listener listener : bot.listenerManager.listeners()) {

            if (signingResult != null) {
                listener.chatMessageReceived(
                    Component.translatable(
                        "[%s]",
                        getChatTypeWithCA(
                            ChatType.PLAYER,
                            signingResult
                        )
                    ),
                    unsignedContent
                );
            } else {
                listener.chatMessageReceived(
                    Component
                        .translatable(
                            "[%s]",
                            Component.text("P")
                        )
                        .color(NamedTextColor.GRAY),
                    unsignedContent
                );
            }
        }
    }

    public SigningResult parseMessage (
        ChatType chatType,
        Component message,
        PlayerMessageData data
    ) {
        SigningResult result = null;
        try {
            PlayerMessageData parsed = null;
            for (ParseChatData parser : chatParsers) {
                parsed = parser.parse(
                    chatType,
                    message
                );
                if (parsed != null)
                    break;
            }

            if (parsed == null)
                return null;

            result = ChatAttestation.getSigningStatus(
                ComponentUtil.componentToString(parsed.contents()),
                parsed.sender().uuid,
                parsed.sender().profile.getName()
            );

            for (Listener listener : bot.listenerManager.listeners()) {
                if (parsed.chatType() == ChatType.DISGUISED) {
                    final PlayerMessageData playerMessageData = new PlayerMessageData(
                        parsed.sender(),
                        parsed.contents(),
                        ChatType.DISGUISED,
                        data.senderName()
                    );
                    listener.parsedMessage(
                        playerMessageData,
                        result
                    );
                } else
                    listener.parsedMessage(
                        parsed,
                        result
                    );
            }

        } catch (Exception e) {
            LOGGER.error(
                "{}",
                e.getClass(),
                e
            );
        }

        return result;
    }

    public void message (String message) {
        bot.session.send(new ServerboundChatPacket(
            message,
            Instant
                .now()
                .toEpochMilli(),
            0,
            null,
            0,
            new BitSet(),
            0
        ));
    }

    public void command (String command) {
        bot.session.send(new ServerboundChatCommandPacket(command));
    }

    public void send (String message) {
        if (message.startsWith("/"))
            bot.chat.command(message.substring(1));

        else
            bot.chat.message(message);
    }

    public void tellraw (
        String selector,
        Component message
    ) {
        if (bot.options.useMiniMessage) {
            final String minimessage = MiniMessage
                .miniMessage()
                .serialize(message);
            bot.core.run("bcmm " + minimessage);
        } else {
            bot.core.run(String.format(
                "%s %s %s",
                "minecraft:tellraw",
                selector,
                GsonComponentSerializer
                    .gson()
                    .serialize(message)
                    .trim()
            ));
        }
    }
}