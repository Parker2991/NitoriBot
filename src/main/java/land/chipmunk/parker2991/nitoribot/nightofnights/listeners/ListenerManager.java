package land.chipmunk.parker2991.nitoribot.nightofnights.listeners;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ListenerManager {
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();

    public void addListener (Listener listener) {
        listeners.add(listener);
    }

    public void removeListener (Listener listener) {
        listeners.remove(listener);
    }

    public void clearListener () {
        listeners.clear();
    }

    public List<Listener> listeners () {
        return Collections.unmodifiableList(listeners);
    }
}