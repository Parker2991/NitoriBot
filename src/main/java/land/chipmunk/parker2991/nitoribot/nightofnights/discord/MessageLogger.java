package land.chipmunk.parker2991.nitoribot.nightofnights.discord;

import land.chipmunk.parker2991.nitoribot.nightofnights.Main;
import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public final class MessageLogger extends ListenerAdapter {
    private final JDA client;

    @Override
    public void onMessageReceived (MessageReceivedEvent event) {
        if (event
            .getAuthor()
            .getId()
            .equals(client
                .getSelfUser()
                .getId()))
            return;

        for (NitoriBot bot : Main.Bots) {
            if (event
                .getChannel()
                .getId()
                .equals(bot.options.discordChannelId)) {
                for (Listener listener : bot.listenerManager.listeners()) {
                    listener.discordMessageReceived(event);
                }
            }
        }
    }

    public MessageLogger (JDA client) {
        this.client = client;
    }
}