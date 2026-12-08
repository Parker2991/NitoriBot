package land.chipmunk.parker2991.nitoribot.nightofnights.listeners;

import fluxer4j.gateway.data.MessageGatewayData;
import fluxer4j.gateway.data.UserPartialResponse;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ChatType;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.PlayerProfileData;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.PlayerMessageData;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundTagQueryPacket;

import java.util.UUID;

public interface Listener {
    default void packetSent () {
    }

    default void extrasMessagingReceived (
        String channel,
        UUID uuid,
        String message
    ) {
    }

    default void packetReceived (Packet packet) {
    }

    default void chatMessageReceived (
        ChatType chatType,
        Component message
    ) {
    }

    default void botUsernameUpdated (String username) {
    }

    default void botDisplayUpdated (Component displayName) {
    }

    default void parsedMessage (PlayerMessageData data) {
    }

    default void fluxerMessageReceived (MessageGatewayData event) {
    }

    default void botMoved () {
    }

    default void commandSpyReceived (
        PlayerProfileData player,
        String command
    ) {
    }

    default void discordMessageReceived (
        MessageReceivedEvent event
    ) {
    }

    default void systemChatReceived (Component message) {
    }

    default void tabCompleteReceived (ClientboundTagQueryPacket packet) {
    }
}