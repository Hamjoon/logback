package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_clean_2_SDTest {

    @Test
    public void testClean() throws IOException {
        // ----- Setup temporary directory and files -----
        Path tempDir = Files.createTempDirectory("logback-test-");
        tempDir.toFile().deleteOnExit();

        // Formatter that matches the pattern used below
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                .withZone(ZoneId.systemDefault());

        // Create a file that is older than the maxHistory (2 days ago)
        String oldDate = fmt.format(Instant.now().minus(Duration.ofDays(2)));
        File oldFile = new File(tempDir.toFile(), "log." + oldDate + ".txt");
        assertTrue("Failed to create old test file", oldFile.createNewFile());
        oldFile.deleteOnExit();

        // Create a recent file (today)
        String recentDate = fmt.format(Instant.now());
        File recentFile = new File(tempDir.toFile(), "log." + recentDate + ".txt");
        assertTrue("Failed to create recent test file", recentFile.createNewFile());
        recentFile.deleteOnExit();

        // ----- Configure the TimeBasedArchiveRemover -----
        // pattern must point to the same directory and use the same date token
        String pattern = tempDir.toAbsolutePath().toString() + "/log.%d{yyyy-MM-dd}.txt";

        // TimeBasedArchiveRemover now expects a FileNamePattern and a RollingCalendar
        FileNamePattern fileNamePattern = new FileNamePattern(pattern, false);
        RollingCalendar rollingCalendar = new RollingCalendar();

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
        remover.setContext(new ContextBase());          // minimal context for logging
        remover.setMaxHistory(1);                       // keep only files from the last 1 day
        remover.setTotalSizeCap(0L);                    // disable size‑based deletion

        // ----- Invoke the method under test -----
        remover.clean(Instant.now());

        // ----- Verify results -----
        // The old file should have been deleted
        assertFalse("Old file should have been removed by clean()", oldFile.exists());
        // The recent file should still be present
        assertTrue("Recent file should NOT be removed by clean()", recentFile.exists());

        // Cleanup (in case the test fails before deleteOnExit takes effect)
        oldFile.delete();
        recentFile.delete();
        tempDir.toFile().delete();
    }
}
