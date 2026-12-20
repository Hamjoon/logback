package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link SizeAndTimeBasedArchiveRemover}. The method is expected to sort the
 * supplied file array in *descending* order of the files' last‑modified timestamps
 * (most recent first). The test creates three temporary files with distinct
 * modification times, shuffles them, invokes the method via a public wrapper,
 * and then verifies the resulting order.
 */
public class SizeAndTimeBasedArchiveRemover_descendingSort_2_STest {

    /**
     * Helper subclass that exposes the protected {@code descendingSort} method
     * as a public method for testing. The superclass constructor requires a
     * {@link FileNamePattern} and a {@link RollingCalendar}; they are not used
     * by {@code descendingSort}, so we pass {@code null} values.
     */
    private static class TestableSizeAndTimeBasedArchiveRemover extends SizeAndTimeBasedArchiveRemover {
        TestableSizeAndTimeBasedArchiveRemover() {
            // The real implementation expects non‑null arguments, but for the
            // purpose of this unit test (which only exercises descendingSort)
            // passing null is safe.
            super(null, null);
        }

        public void callDescendingSort(File[] files, Instant instant) {
            // The method we are testing is protected, so we can invoke it directly.
            descendingSort(files, instant);
        }
    }

    @Test
    public void testDescendingSort() throws IOException {
        // ----- arrange ---------------------------------------------------------
        // Create a temporary directory to hold the test files.
        Path tempDir = Files.createTempDirectory("satr-descending-sort-test");
        tempDir.toFile().deleteOnExit();

        // Create three files with known last‑modified timestamps.
        File fileOld = Files.createFile(tempDir.resolve("old.log")).toFile();
        File fileMid = Files.createFile(tempDir.resolve("mid.log")).toFile();
        File fileNew = Files.createFile(tempDir.resolve("new.log")).toFile();

        // Set explicit last‑modified times: old < mid < new
        long now = System.currentTimeMillis();
        fileOld.setLastModified(now - 2000); // 2 seconds ago
        fileMid.setLastModified(now - 1000); // 1 second ago
        fileNew.setLastModified(now);       // now

        // Ensure the timestamps were applied.
        assertTrue(fileOld.lastModified() < fileMid.lastModified());
        assertTrue(fileMid.lastModified() < fileNew.lastModified());

        // Build an unsorted array (intentionally out of order).
        File[] unsorted = new File[] { fileMid, fileOld, fileNew };

        // ----- act -------------------------------------------------------------
        TestableSizeAndTimeBasedArchiveRemover remover = new TestableSizeAndTimeBasedArchiveRemover();
        remover.callDescendingSort(unsorted, Instant.now());

        // ----- assert ----------------------------------------------------------
        // After sorting, the array should be in descending order of last‑modified time:
        // newest (fileNew) first, then mid, then old.
        assertEquals("First element should be the newest file", fileNew, unsorted[0]);
        assertEquals("Second element should be the middle file", fileMid, unsorted[1]);
        assertEquals("Third element should be the oldest file", fileOld, unsorted[2]);

        // Clean up temporary files (best‑effort; JUnit will delete the temp directory on exit).
        fileOld.delete();
        fileMid.delete();
        fileNew.delete();
        tempDir.toFile().delete();
    }
}
