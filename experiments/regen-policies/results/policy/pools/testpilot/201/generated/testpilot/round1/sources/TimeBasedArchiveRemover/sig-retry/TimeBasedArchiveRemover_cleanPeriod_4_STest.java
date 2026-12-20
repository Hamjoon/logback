package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_cleanPeriod_4_STest {

    @Test
    public void testCleanPeriod() throws IOException {
        // ----- 1. Set up a temporary directory with two log files (different days) -----
        Path tempDir = Files.createTempDirectory("tbar-test-");
        try {
            // Define a simple date formatter that matches the pattern used below
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC);

            // Create a file for 2023-01-01
            String day1 = fmt.format(Instant.parse("2023-01-01T12:00:00Z"));
            Path fileDay1 = tempDir.resolve("log-" + day1 + ".log");
            Files.createFile(fileDay1);
            // Write a few bytes so the file has a size (required for totalSizeCap logic)
            Files.write(fileDay1, "old log".getBytes());

            // Create a file for 2023-01-02 (the "current" period we will keep)
            String day2 = fmt.format(Instant.parse("2023-01-02T12:00:00Z"));
            Path fileDay2 = tempDir.resolve("log-" + day2 + ".log");
            Files.createFile(fileDay2);
            Files.write(fileDay2, "new log".getBytes());

            // ----- 2. Configure the TimeBasedArchiveRemover -----
            // Build the file‑name pattern that the remover will use
            String pattern = tempDir.resolve("log-%d{yyyy-MM-dd}.log").toString();
            FileNamePattern fileNamePattern = new FileNamePattern(pattern, null);
            // RollingCalendar can be constructed with the pattern; the second argument may be null
            RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern, null);

            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
            remover.setContext(new ContextBase());

            // Keep only the most recent 1 period (i.e., only the file for 2023‑01‑02)
            remover.setMaxHistory(1);

            // Set a generous totalSizeCap so size‑based deletion does not interfere
            remover.setTotalSizeCap(new FileSize("10MB").getSize());

            // Do not clean on start – we will invoke cleanPeriod explicitly
            // (the default behaviour is not to clean on start, so no extra call is needed)

            // ----- 3. Invoke cleanPeriod for the period 2023‑01‑02 -----
            Instant instantToClean = Instant.parse("2023-01-02T00:00:00Z");
            remover.cleanPeriod(instantToClean.toEpochMilli());

            // ----- 4. Verify the expected outcome -----
            // The older file (2023‑01‑01) should have been deleted
            assertFalse("File from the previous period should be removed", Files.exists(fileDay1));

            // The file for the current period should still exist
            assertTrue("File from the current period should be kept", Files.exists(fileDay2));
        } finally {
            // ----- 5. Clean up the temporary directory -----
            // Walk the tree and delete everything (ignore failures – test is finished)
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        }
    }
}
