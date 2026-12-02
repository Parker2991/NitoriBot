package land.chipmunk.parker2991.nitoribot.nightofnights.console;

import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import land.chipmunk.parker2991.nitoribot.nightofnights.Main;
import org.jline.reader.LineReader;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import static land.chipmunk.parker2991.nitoribot.nightofnights.console.FileLogging.writeLog;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class JlineAppender extends AppenderBase<ILoggingEvent> {
    private static final Logger LOGGER = LoggerFactory.getLogger(JlineAppender.class);
    private static LineReader reader;
    private PatternLayoutEncoder encoder;

    public static void setLineReader (@Nullable LineReader lineReader) {
        reader = lineReader;
    }

    @Override
    public void start () {
        super.start();
        encoder.start();
    }

    @Override
    public void stop () {
        encoder.stop();
        super.stop();
    }


    public void setEncoder (PatternLayoutEncoder encoder) {
        this.encoder = encoder;
    }

    @Override
    public void append (ILoggingEvent event) {
        PatternLayoutEncoder enc = encoder;
        String message = new String(
            enc.encode(event),
            StandardCharsets.UTF_8
        ).stripTrailing();

        writeLog(message);
        if (reader != null) {
            reader.printAbove(message);
        } else {
            System.out.println(message);
        }
    }
}