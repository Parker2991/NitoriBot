package land.chipmunk.parker2991.nitoribot.nightofnights.selfcare.essentials;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;

public final class MuteSelfcare implements Listener {
    public boolean muted = false;
    private static final String MUTE_STRING = "You have been muted";
    private static final String UNMUTE_STRING = "You have been unmuted.";

    @Override
    public void packetReceived (Packet packet) {
        if (packet instanceof final ClientboundSystemChatPacket p) {
            Component content = p.getContent();
            if (content instanceof final TextComponent textComponent) {
                if (textComponent
                    .content()
                    .startsWith(MUTE_STRING) && textComponent
                    .color()
                    .equals(NamedTextColor.GOLD))
                    muted = true;

                else if (textComponent
                    .content()
                    .equals(UNMUTE_STRING) && textComponent
                    .color()
                    .equals(NamedTextColor.GOLD))
                    muted = false;
            }
        }
    }

    public MuteSelfcare (NitoriBot bot) {
        bot.listenerManager.addListener(this);
    }
}