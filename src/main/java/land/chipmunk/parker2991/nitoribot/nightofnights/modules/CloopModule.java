package land.chipmunk.parker2991.nitoribot.nightofnights.modules;

import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.CloopData;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class CloopModule {
    private final NitoriBot bot;

    public CloopModule (NitoriBot bot) {
        this.bot = bot;
    }

    private final List<Future<?>> executorList = new ArrayList<>();
    private final List<CloopData> list = new ArrayList<>();

    public void add (
        String command,
        long interval
    ) {
        Future<?> runnable = bot.scheduler.scheduleAtFixedRate(
            () -> bot.core.run(command),
            0,
            interval,
            TimeUnit.MILLISECONDS
        );
        executorList.add(runnable);

        list.add(new CloopData(
            command,
            interval
        ));
    }

    public void remove (int index) {
        if (list.get(index) != null) {
            executorList
                .get(index)
                .cancel(true);
            list.remove(index);
        }
    }

    public CloopData getCloop (int index) {
        if (index >= list.size() || index < 0)
            return null;

        return list.get(index);
    }

    public Collection<CloopData> list () {
        return Collections.unmodifiableCollection(list);
    }

    public void clear () {
        for (Future<?> cloop : executorList) {
            cloop.cancel(true);
        }

        list.clear();
    }
}
