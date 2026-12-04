package land.chipmunk.parker2991.nitoribot.nightofnights.command;

import net.kyori.adventure.text.Component;

public final class CommandError extends Exception {
    public final Component message;

    public CommandError (Component message) {
        this.message = message;
    }

    public Component message () {
        return message;
    }
}