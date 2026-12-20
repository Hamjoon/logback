package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_clean_2_STest {

    /**
     * Verifies that {@link TimeBasedArchiveRemover#clean(java.time.Instant)} removes files
     * older than the configured {@code maxHistory} while keeping newer ones.
     */
    @Test
    public void testClean() throws IOException {
        // ----- arrange -------------------------------------------------------
        // temporary directory that will hold the fake log files
        Path tempDir = Files.createTempDirectory("logback-test-");
        try {
            // pattern: <tempDir>/test-<date>.log  (date format yyyy-MM-dd)
            String pattern = tempDir.resolve("test-%d{yyyy-MM-dd}.log").toString();

            // create two files: one 2 days old, one 1 day old (relative to the "now" instant)
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneOffset.UTC);
            Instant now = Instant.parse("2020-01-03T00:00:00Z"); // fixed "now"

            // file that should be deleted (2020-01-01)
            Path oldFile = tempDir.resolve("test-" + fmt.format(Instant.parse("2020-01-01T00:00:00Z")) + ".log");
            Files.createFile(oldFile);

            // file that should stay (2020-01-02)
            Path recentFile = tempDir.resolve("test-" + fmt.format(Instant.parse("2020-01-02T00:00:00Z")) + ".log");
            Files.createFile(recentFile);

            // ----- configure the remover ------------------------------------
            // FileNamePattern parses the pattern string
            FileNamePattern fileNamePattern = new FileNamePattern(pattern);
            // RollingCalendar is required by the remover's constructor
            RollingCalendar rollingCalendar = new RollingCalendar();
            rollingCalendar.setContext(new ContextBase());

            // construct the remover with the required arguments
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
            remover.setContext(new ContextBase());
            remover.setMaxHistory(1); // keep only the last 1 day
            // totalSizeCap expects a long (bytes); FileSize provides that via getSize()
            remover.setTotalSizeCap(FileSize.valueOf("10MB").getSize());

            // ----- act -------------------------------------------------------
            remover.clean(now);

            // ----- assert ----------------------------------------------------
            assertFalse("Old file should have been removed", Files.exists(oldFile));
            assertTrue("Recent file should remain", Files.exists(recentFile));
        } finally {
            // clean up the temporary directory (ignore failures – test outcome already decided)
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir)) {
                for (Path p : stream) {
                    Files.deleteIfExists(p);
                }
            }
            Files.deleteIfExists(tempDir);
        }
    }
}
