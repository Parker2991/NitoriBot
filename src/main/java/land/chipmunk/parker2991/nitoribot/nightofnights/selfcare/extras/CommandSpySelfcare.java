package land.chipmunk.parker2991.nitoribot.nightofnights.selfcare.extras;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;
import land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;

public final class CommandSpySelfcare implements Listener {
    public boolean enabled = false;
    private static final String COMMAND_SPY_ENABLED = "Successfully enabled CommandSpy";
    private static final String COMMAND_SPY_DISABLED = "Successfully disabled CommandSpy";

    @Override
    public void packetReceived (Packet packet) {
        if (packet instanceof final ClientboundSystemChatPacket p) {
            String content = ComponentUtil.componentToString(p.getContent());
            if (content.equals(COMMAND_SPY_ENABLED))
                enabled = true;
            else if (content.equals(COMMAND_SPY_DISABLED))
                enabled = false;
        }
    }

    public CommandSpySelfcare (NitoriBot bot) {
        bot.listenerManager.addListener(this);
    }
}