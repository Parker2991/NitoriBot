package land.chipmunk.parker2991.nitoribot.nightofnights.selfcare.essentials;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;
import land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;

public final class GodSelfcare implements Listener {
    private static final String GOD_MODE_ENABLED_MESSAGE = "God mode enabled.";
    private static final String GOD_MODE_DISABLED_MESSAGE = "God mode disabled.";
    public boolean enabled = false;

    @Override
    public void packetReceived (Packet packet) {
        if (packet instanceof final ClientboundSystemChatPacket p) {
            String content = ComponentUtil.componentToString(p.getContent());

            System.out.println(content.equals(GOD_MODE_ENABLED_MESSAGE));
            if (content.equals(GOD_MODE_DISABLED_MESSAGE))
                enabled = false;
            else if (content.equals(GOD_MODE_ENABLED_MESSAGE))
                enabled = true;
        }
    }

    public GodSelfcare (NitoriBot bot) {
        bot.listenerManager.addListener(this);
    }
}
