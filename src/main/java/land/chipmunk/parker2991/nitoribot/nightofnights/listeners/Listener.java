package land.chipmunk.parker2991.nitoribot.nightofnights.listeners;

import fluxer4j.gateway.data.MessageGatewayData;
import land.chipmunk.parker2991.nitoribot.nightofnights.chatattestation.util.SigningResult;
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
        Component chatType,
        Component message
    ) {
    }

    default void botUsernameUpdated (String username) {
    }

    default void botDisplayUpdated (Component displayName) {
    }

    default void parsedMessage (
        PlayerMessageData data,
        SigningResult signingResult
    ) {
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