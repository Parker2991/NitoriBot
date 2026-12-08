package land.chipmunk.parker2991.nitoribot.nightofnights.bridges.fluxer;

import fluxer4j.gateway.data.MessageGatewayData;
import fluxer4j.gateway.data.UserPartialResponse;
import land.chipmunk.parker2991.nitoribot.nightofnights.Main;
import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;

public class Messages {
    public static void listener (MessageGatewayData messageGatewayData) {
        for (NitoriBot eachBot : Main.Bots) {
            for (Listener listeners : eachBot.listenerManager.listeners()) {
                listeners.fluxerMessageReceived(messageGatewayData);
            }
        }
    }
}
