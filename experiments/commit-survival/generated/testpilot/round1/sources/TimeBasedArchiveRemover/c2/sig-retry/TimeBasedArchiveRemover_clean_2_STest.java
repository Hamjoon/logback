package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_clean_2_STest {

    @Test
    public void testClean() throws IOException {
        // ----- arrange -------------------------------------------------------
        // temporary directory that will hold the fake log files
        Path tempDir = Files.createTempDirectory("logback-archive-test");
        try {
            // pattern used by the remover – must contain the %d{...} placeholder
            String pattern = tempDir.resolve("test-%d{yyyy-MM-dd}.log").toString();

            // create two files: one older than maxHistory, one recent
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            ZoneId zone = ZoneId.systemDefault();

            // "old" file – 2 days before the reference instant
            String oldDate = fmt.format(ZonedDateTime.now(zone).minusDays(2));
            Path oldFile = tempDir.resolve("test-" + oldDate + ".log");
            Files.createFile(oldFile);

            // "recent" file – same day as the reference instant
            String recentDate = fmt.format(ZonedDateTime.now(zone));
            Path recentFile = tempDir.resolve("test-" + recentDate + ".log");
            Files.createFile(recentFile);

            // configure the remover
            FileNamePattern fileNamePattern = new FileNamePattern(pattern, false);
            RollingCalendar rollingCalendar = new RollingCalendar();
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
            Context mockContext = Mockito.mock(Context.class);
            remover.setContext(mockContext);
            remover.setMaxHistory(1);                 // keep only the last day
            remover.setTotalSizeCap(FileSize.valueOf("10MB").getSize()); // irrelevant for this test

            // ----- act -----------------------------------------------------------
            Instant now = Instant.now();
            remover.clean(now);

            // ----- assert --------------------------------------------------------
            assertFalse("Old file should have been removed", Files.exists(oldFile));
            assertTrue("Recent file should still exist", Files.exists(recentFile));
        } finally {
            // clean up the temporary directory recursively
            deleteRecursively(tempDir);
        }
    }

    // Helper to delete a directory tree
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
