package land.chipmunk.parker2991.nitoribot.nightofnights.selfcare.extras;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.listeners.Listener;

public final class UsernameSelfcare implements Listener {
    private final NitoriBot bot;
    public boolean usernameChanged = false;

    @Override
    public void botUsernameUpdated (String username) {
        usernameChanged = !username.equals(bot.profile.getName());
    }

    public UsernameSelfcare (NitoriBot bot) {
        this.bot = bot;

        bot.listenerManager.addListener(this);
    }
}