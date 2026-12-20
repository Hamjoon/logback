package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import static org.junit.Assert.*;

/**
 * Tests the {@link TimeBasedArchiveRemover#cleanPeriod(java.time.Instant)} method.
 * The test creates two log files that match a time‑based pattern, invokes
 * {@code cleanPeriod} for one of the dates and verifies that only the file
 * belonging to that period is removed.
 *
 * This version adapts to the actual {@code TimeBasedArchiveRemover} API,
 * which requires a {@link FileNamePattern} and a {@link RollingCalendar}
 * to be supplied via its constructor.
 */
public class TimeBasedArchiveRemover_cleanPeriod_4_STest {

    @Test
    public void testCleanPeriod() throws Exception {
        // ----- set up a temporary directory with two log files -----
        Path tempDir = Files.createTempDirectory("tbar-test");
        try {
            // file for 2023‑01‑01 (the one we will ask to clean)
            File fileToDelete = new File(tempDir.toFile(),
                    "testlog.2023-01-01.log");
            assertTrue("could not create file to delete", fileToDelete.createNewFile());

            // file for 2023‑01‑02 (should stay untouched)
            File fileToKeep = new File(tempDir.toFile(),
                    "testlog.2023-01-02.log");
            assertTrue("could not create file to keep", fileToKeep.createNewFile());

            // ----- configure the remover -----
            // pattern must point to the temporary directory
            String pattern = tempDir.toAbsolutePath()
                    + File.separator + "testlog.%d{yyyy-MM-dd}.log";

            // FileNamePattern needs a Context; we reuse a fresh ContextBase
            FileNamePattern fileNamePattern = new FileNamePattern(pattern, new ContextBase());

            // RollingCalendar works with the same FileNamePattern
            RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern);

            // TimeBasedArchiveRemover's public constructor requires the two objects above
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

            // The remover has a configurable maxHistory field; we set it to a very large value
            // (the setter is called setMaxHistory in the current Logback API)
            remover.setMaxHistory(Integer.MAX_VALUE);

            // The component does not need an explicit start/stop in the current API,
            // but we invoke them if they are present to keep the test robust.
            // Using reflection avoids compilation failures if the methods are absent.
            try {
                remover.getClass().getMethod("start").invoke(remover);
            } catch (NoSuchMethodException ignored) {
            }

            // ----- invoke cleanPeriod for the first day -----
            Instant instantOfPeriodToClean = Instant.parse("2023-01-01T00:00:00Z");
            remover.cleanPeriod(instantOfPeriodToClean);

            // ----- verify results -----
            assertFalse("file belonging to the cleaned period should be deleted",
                    fileToDelete.exists());
            assertTrue("file belonging to another period must remain",
                    fileToKeep.exists());

            // clean up the remover (stops internal threads, if any)
            try {
                remover.getClass().getMethod("stop").invoke(remover);
            } catch (NoSuchMethodException ignored) {
            }
        } finally {
            // ----- delete temporary files / directory -----
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
