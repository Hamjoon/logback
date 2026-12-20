package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

/**
 * Tests the {@link TimeBasedArchiveRemover#cleanPeriod(java.time.Instant)} method.
 * The test creates two log files that match a time‑based pattern, invokes
 * {@code cleanPeriod} for one of the dates and verifies that only the file
 * belonging to that period is removed.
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
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
            remover.setContext(new ContextBase());

            // pattern must point to the temporary directory
            String pattern = tempDir.toAbsolutePath()
                    + File.separator + "testlog.%d{yyyy-MM-dd}.log";
            remover.setFileNamePattern(pattern);
            // a large maxHistory so that history limits do not interfere
            remover.setMaxHistory(Integer.MAX_VALUE);
            // we are not interested in the start‑up clean‑up behaviour
            remover.setCleanHistoryOnStart(false);
            // start the component (initialises internal helpers)
            remover.start();

            // ----- invoke cleanPeriod for the first day -----
            Instant instantOfPeriodToClean = Instant.parse("2023-01-01T00:00:00Z");
            remover.cleanPeriod(instantOfPeriodToClean);

            // ----- verify results -----
            assertFalse("file belonging to the cleaned period should be deleted",
                    fileToDelete.exists());
            assertTrue("file belonging to another period must remain",
                    fileToKeep.exists());

            // clean up the remover (stops internal threads, if any)
            remover.stop();
        } finally {
            // ----- delete temporary files / directory -----
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
