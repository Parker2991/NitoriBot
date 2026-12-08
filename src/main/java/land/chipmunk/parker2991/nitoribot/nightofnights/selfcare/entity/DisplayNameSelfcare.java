package land.chipmunk.parker2991.nitoribot.nightofnights.selfcare.entity;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class DisplayNameSelfcare implements Listener {
    private final NitoriBot bot;
    private static final String DEFAULT_OP_PREFIX = "§4§l[§c§lOP§4§l]";
    private static final String DEFAULT_DEOP_PREFIX = "§8§l[§7§lDeOP§8§l]";
    public boolean displayNameChanged = false;
    public boolean rankChanged = false;

    @Override
    public void botDisplayUpdated (Component displayName) {
        String prefix = LegacyComponentSerializer
            .legacySection()
            .serialize(displayName
                .children()
                .getFirst())
            .trim();
        String nickName = LegacyComponentSerializer
            .legacySection()
            .serialize(displayName
                .children()
                .getLast())
            .trim();
        if (prefix.equals(DEFAULT_DEOP_PREFIX) || nickName.equals(bot.profile.getName()))
            return;
        rankChanged = !prefix.equals(DEFAULT_OP_PREFIX);

        displayNameChanged = !nickName.equals("§c" + bot.profile.getName());
    }

    public DisplayNameSelfcare (NitoriBot bot) {
        this.bot = bot;
        bot.listenerManager.addListener(this);
    }
}