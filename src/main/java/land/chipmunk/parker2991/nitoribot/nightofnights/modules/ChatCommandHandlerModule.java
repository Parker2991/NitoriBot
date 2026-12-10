package land.chipmunk.parker2991.nitoribot.nightofnights.modules;

import land.chipmunk.parker2991.nitoribot.nightofnights.Config;
import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.chatattestation.util.SigningResult;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandMessageSource;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandSource;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.PlayerProfileData;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ChatType;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ParsedChatType;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.PlayerMessageData;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;
import land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public final class ChatCommandHandlerModule implements Listener {
    private @NotNull final NitoriBot bot;
    private @NotNull final Config config;

    public ChatCommandHandlerModule (NitoriBot bot) {
        this.bot = bot;
        this.config = bot.config;

        bot.listenerManager.addListener(this);
    }

    @Override
    public void parsedMessage (
        PlayerMessageData data,
        SigningResult signingResult
    ) {
        List<String> prefixes = config.prefixes;

        for (String prefix : prefixes) {
            String plainMessage = ComponentUtil.componentToString(data.contents());

            if (!plainMessage.startsWith(prefix))
                return;

            String command = plainMessage.substring(prefix.length());

            CommandSource source = new CommandSource(
                data.sender(),
                null,
                null,
                CommandMessageSource.INGAME,
                data.chatType(),
                ParsedChatType.NORMAL
            );

            final Component cmdOutput = bot.commandManager.executeString(
                source,
                command,
                signingResult
            );

            if (cmdOutput != null)
                source.sendFeedback(
                    bot,
                    cmdOutput
                );
        }
    }

    @Override
    public void commandSpyReceived (
        PlayerProfileData player,
        String message
    ) {
        List<String> prefixes = config.prefixes;

        for (String prefix : prefixes) {
            if (!message.startsWith(prefix))
                return;

            String command = message.substring(prefix.length());

            CommandSource source = new CommandSource(
                player,
                null,
                null,
                CommandMessageSource.INGAME,
                ChatType.SYSTEM,
                ParsedChatType.COMMANDSPY
            );


            final Component cmdOutput = bot.commandManager.executeString(
                source,
                command,
                null
            );


            if (cmdOutput != null)
                source.sendFeedback(
                    bot,
                    cmdOutput
                );
        }
    }
}