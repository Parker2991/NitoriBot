package land.chipmunk.parker2991.nitoribot.nightofnights.modules;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;
import land.chipmunk.parker2991.nitoribot.nightofnights.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public final class LoggingModule implements Listener {
    private final NitoriBot bot;

    public LoggingModule (NitoriBot bot) {
        this.bot = bot;

        bot.listenerManager.addListener(this);
    }

    @Override
    public void chatMessageReceived (
        Component chatType,
        Component component
    ) {
        final Component message = Component
            .empty()
            .append(chatType)
            .appendSpace()
            .append(component);
        handleMessages(message);
    }

    public void handleMessages (Component _message) {
        Component host = Component
            .text(String.format(
                "[%s:%s] ",
                bot.options.host,
                bot.options.port
            ))
            .color(NamedTextColor.BLUE);
        Component component = Component
            .empty()
            .append(host)
            .append(_message);
        String message = ComponentUtil.componentToAnsi(component);

        bot.logger.log(message);
        //LOGGER.info(message);
    }
}