package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_clean_2_SDTest {

    @Test
    public void testClean() throws IOException {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory that will act as the archive folder
        Path tempDir = Files.createTempDirectory("logback-archive-test");
        try {
            // define a date formatter that matches the pattern we will use
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                    .withZone(ZoneId.of("UTC"));

            // create two files: one older than the maxHistory, one within it
            // pattern: log-%d{yyyy-MM-dd}.log
            String olderDate = fmt.format(Instant.parse("2023-01-01T00:00:00Z"));
            String recentDate = fmt.format(Instant.parse("2023-01-02T00:00:00Z"));
            Path olderFile = Files.createFile(tempDir.resolve("log-" + olderDate + ".log"));
            Path recentFile = Files.createFile(tempDir.resolve("log-" + recentDate + ".log"));

            // write something so the files are not empty (not required but realistic)
            Files.write(olderFile, "old".getBytes());
            Files.write(recentFile, "new".getBytes());

            // instantiate the remover with the required constructor arguments
            FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.log", null);
            RollingCalendar rollingCalendar = new RollingCalendar();
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

            // mock a Context – the remover only uses it for logging
            Context mockContext = Mockito.mock(Context.class);
            remover.setContext(mockContext);

            // keep only the last 1 day of archives
            remover.setMaxHistory(1);

            // we are not testing size‑based deletion, so leave the cap disabled
            remover.setTotalSizeCap(0L); // effectively disabled

            // tell the remover where to look for files
            remover.setParentFile(tempDir.toFile());

            // ----- act -----------------------------------------------------------
            // invoke clean with a reference instant of 2023‑01‑03T00:00:00Z
            Instant now = Instant.parse("2023-01-03T00:00:00Z");
            remover.clean(now);

            // ----- assert --------------------------------------------------------
            // the file from 2023‑01‑01 should have been removed
            assertFalse("Older file should be deleted", Files.exists(olderFile));

            // the file from 2023‑01‑02 should still be present
            assertTrue("Recent file should be kept", Files.exists(recentFile));
        } finally {
            // clean up the temporary directory recursively
            Files.walk(tempDir)
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        }
    }
}
