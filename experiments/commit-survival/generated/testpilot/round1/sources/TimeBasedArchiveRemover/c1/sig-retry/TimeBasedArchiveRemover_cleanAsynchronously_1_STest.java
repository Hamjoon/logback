package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_cleanAsynchronously_1_STest {

    @Test
    public void testCleanAsynchronously() throws Exception {
        // ----- 1. Prepare a temporary directory with two log files -----
        Path tempDir = Files.createTempDirectory("logback-test-");
        try {
            // File names follow the pattern log-YYYY-MM-dd.txt
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                    .withZone(ZoneId.of("UTC"));
            // older file: 2023-01-01
            Path olderFile = tempDir.resolve("log-" + fmt.format(Instant.parse("2023-01-01T00:00:00Z")) + ".txt");
            Files.createFile(olderFile);
            // recent file: 2023-01-02
            Path recentFile = tempDir.resolve("log-" + fmt.format(Instant.parse("2023-01-02T00:00:00Z")) + ".txt");
            Files.createFile(recentFile);

            // ----- 2. Configure the TimeBasedArchiveRemover -----
            // pattern must contain the absolute directory so the remover can locate the files
            String pattern = tempDir.toAbsolutePath().toString() + "/log-%d{yyyy-MM-dd}.txt";

            // The real TimeBasedArchiveRemover expects a FileNamePattern and a RollingCalendar
            FileNamePattern fileNamePattern = new FileNamePattern(pattern, new ContextBase());
            RollingCalendar rollingCalendar = new RollingCalendar();

            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
            remover.setContext(new ContextBase());          // required for internal logging
            remover.setMaxHistory(1);                        // keep only the most recent day
            // No explicit cleanHistoryOnStart or start() call is needed for the current API

            // ----- 3. Invoke the asynchronous clean method -----
            Instant now = Instant.parse("2023-01-03T00:00:00Z");
            Future<?> future = remover.cleanAsynchronously(now);
            // wait for the background task to finish (timeout to avoid hanging tests)
            future.get(5, TimeUnit.SECONDS);

            // ----- 4. Verify that only the file older than maxHistory is removed -----
            assertFalse("Older file should have been deleted", Files.exists(olderFile));
            assertTrue("Recent file should remain", Files.exists(recentFile));
        } finally {
            // ----- 5. Clean up the temporary directory -----
            deleteRecursively(tempDir);
        }
    }

    // Helper to delete a directory tree recursively
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path)
                .sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
    }
}
