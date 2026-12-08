package land.chipmunk.parker2991.nitoribot.nightofnights.chatparsers.kaboom;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.PlayerProfileData;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ChatType;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ParseChatData;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.PlayerMessageData;

import static land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil.componentToString;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.TranslationArgument;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.event.HoverEventSource;

import java.util.List;
import java.util.UUID;

public final class ChipmunkModChatParser implements ParseChatData {
    private final NitoriBot bot;

    public ChipmunkModChatParser (NitoriBot bot) {
        this.bot = bot;
    }

    @Override
    public PlayerMessageData parse (
        ChatType chatType,
        Component message
    ) {
        if (message instanceof TranslatableComponent) {
            return this.parse(
                chatType,
                (TranslatableComponent) message
            );
        }
        return null;
    }

    public PlayerMessageData parse (
        ChatType chatType,
        TranslatableComponent message
    ) {
        final List<TranslationArgument> children = message.arguments();
        if ((
            !message
                .key()
                .equals("[%s] %s › %s") && !message
                .key()
                .equals("%s %s › " + "%s")
        ))
            return null;

        Component senderComponent = children
            .get(1)
            .asComponent();
        Component contents = children
            .get(2)
            .asComponent();

        PlayerProfileData sender;

        final HoverEvent<?> hoverEvent = senderComponent.hoverEvent();

        if (hoverEvent != null && hoverEvent
            .action()
            .equals(HoverEvent.Action.SHOW_ENTITY)) {
            final HoverEvent.ShowEntity entityInfo = (HoverEvent.ShowEntity) hoverEvent.value();
            final UUID senderUUID = entityInfo.id();
            sender = this.bot.players.getPlayerUUID(senderUUID);
        } else {
            final String stringUsername = componentToString(senderComponent);
            sender = this.bot.players.getPlayerByUsername(stringUsername);//getEntry(stringUsername);
        }

        if (sender == null) {
            return null;
        }

        return new PlayerMessageData(
            sender,
            contents,
            chatType,
            contents
        );

    }
}