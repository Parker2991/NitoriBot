package land.chipmunk.parker2991.nitoribot.nightofnights.bridges.discord;

import land.chipmunk.parker2991.nitoribot.nightofnights.Main;
import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandMessageSource;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandSource;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.kyori.adventure.text.Component;

public final class MessageLogger extends ListenerAdapter {
    private final JDA client;

    private Guild getServer (String id) {
        for (Guild servers : client.getGuilds()) {
            if (servers
                .getId()
                .equals(id))
                return servers;
        }

        return null;
    }

    @Override
    public void onMessageReceived (MessageReceivedEvent event) {
        if (event
            .getAuthor()
            .getId()
            .equals(client
                .getSelfUser()
                .getId()))
            return;

        final MessageChannelUnion channel = event.getChannel();

        final NitoriBot bot = Main.Bots.getFirst();

        final String message = event
            .getMessage()
            .getContentRaw();

        if (message.startsWith(Main.config.prefixes.getFirst())) {
            final String args = message.substring(Main.config.prefixes
                .getFirst()
                .length());
            final CommandSource source = new CommandSource(
                null,
                event,
                null,
                CommandMessageSource.DISCORD,
                null,
                null
            );

            final Component output = bot.commandManager.executeString(
                source,
                args,
                null
            );

            if (output != null)
                source.sendFeedback(
                    bot,
                    output
                );

            return;
        }

        for (NitoriBot eachBot : Main.Bots) {
            if (channel
                .getId()
                .equals(eachBot.options.discordChannelId)) {
                for (Listener listener : eachBot.listenerManager.listeners()) {
                    listener.discordMessageReceived(event);
                }
            }
        }
    }

    public MessageLogger (JDA client) {
        this.client = client;
    }
}