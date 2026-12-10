package land.chipmunk.parker2991.nitoribot.nightofnights.console;

import land.chipmunk.parker2991.nitoribot.nightofnights.Main;
import land.chipmunk.parker2991.nitoribot.nightofnights.NitoriBot;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandMessageSource;
import land.chipmunk.parker2991.nitoribot.nightofnights.command.CommandSource;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ChatType;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.chat.ParsedChatType;
import net.kyori.adventure.text.Component;
import org.jline.reader.*;

import java.util.List;

public final class CreateConsole implements Completer {
    public LineReader reader;
    public String server = "all";

    @Override
    public void complete (
        LineReader reader,
        ParsedLine line,
        List<Candidate> candidates
    ) {
    }

    private void handleLine (
        NitoriBot bot,
        String line
    ) {
        if (!bot.options.serverName.equals(this.server) && !this.server.equals("all"))
            return;
        if (line.startsWith(Main.config.console.prefix)) {

            final CommandSource source = new CommandSource(
                null,
                null,
                null,
                CommandMessageSource.CONSOLE,
                ChatType.PLAYER,
                ParsedChatType.NORMAL
            );

            Component output = bot.commandManager.executeString(
                source,
                line.substring(bot.config.console.prefix.length()),
                null
            );

            source.sendFeedback(
                bot,
                output
            );
        } else {
            bot.chat.send(line);
        }
    }

    public CreateConsole () {
        this.reader = LineReaderBuilder
            .builder()
            .completer(this)
            .build();

        JlineAppender.setLineReader(reader);

        Main.executorService.submit(
            () -> {
                while (true) {
                    try {
                        String line;

                        line = reader.readLine(String.format(
                            "[%s] > ",
                            this.server
                        ));

                        for (final NitoriBot bot : Main.Bots) {
                            handleLine(
                                bot,
                                line
                            );
                        }
                    } catch (Exception _) {
                    }
                }
            },
            "Console Thread"
        );

    }
}