package land.chipmunk.parker2991.nitoribot.nightofnights.console;

import land.chipmunk.parker2991.nitoribot.nightofnights.Main;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.zip.GZIPOutputStream;

public final class FileLogging {
    private static final Logger LOGGER = LoggerFactory.getLogger(FileLogging.class);
    public static final Path logFolderPath = Path.of(
        System.getProperty("user.dir"),
        "logs"
    );

    public static void compress () {
        final String date = LocalDate
            .now()
            .toString();
        Path newFilePath = Path.of(
            logFolderPath.toString(),
            date + ".log"
        );

        final Path path = Path.of(
            logFolderPath.toString(),
            "latest.log"
        );
        try {
            if (Main.devModeEnabled)
                LOGGER.debug("compressing log file");
            if (!Files.exists(newFilePath))
                Files.move(
                    path,
                    newFilePath
                );

            final byte[] buffer = new byte[1024];
            int counter = 1;
            String name = date + ".log.gz";
            Path newFileName = Path.of(
                logFolderPath.toString(),
                name
            );
            while (Files.exists(newFileName)) {
                name = String.format(
                    "%s-%s.log.gz",
                    date,
                    counter
                );
                newFileName = Path.of(
                    logFolderPath.toString(),
                    name
                );
                counter++;
            }

            GZIPOutputStream os = new GZIPOutputStream(new FileOutputStream(newFileName
                .toAbsolutePath()
                .toString()));

            FileInputStream in = new FileInputStream(newFilePath
                .toAbsolutePath()
                .toString());

            int totalSize;
            while ((totalSize = in.read(buffer)) > 0) {
                os.write(
                    buffer,
                    0,
                    totalSize
                );
            }

            in.close();
            os.finish();
            os.close();

            Files.delete(newFilePath);

        } catch (Exception e) {
            LOGGER.error(
                "{}",
                e.getClass(),
                e
            );
        }

        if (Main.devModeEnabled)
            LOGGER.debug("Finished compressing log");
    }

    public static void writeLog (String message) {
        final Path path = Path.of(logFolderPath + "/" + "latest.log");
        try {
            Files.writeString(
                path,
                message.replaceAll(
                    "\u001B\\[[;\\d]*m",
                    ""
                ) + "\n",
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            );
        } catch (Exception e) {
            LOGGER.error(
                "{}",
                e.getClass(),
                e
            );
        }
    }

    private void createLogFolder () {
        if (!Files.exists(logFolderPath)) {
            LOGGER.info("Log folder not found! creating it now");
            try {
                Files.createDirectory(logFolderPath);
            } catch (Exception e) {
                LOGGER.error(
                    "{}",
                    e.getClass(),
                    e
                );
            }
        }
    }

    public FileLogging () {
        createLogFolder();
    }
}
