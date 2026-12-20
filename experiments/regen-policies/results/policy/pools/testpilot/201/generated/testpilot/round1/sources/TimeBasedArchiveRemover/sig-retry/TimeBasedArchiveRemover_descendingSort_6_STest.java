package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link TimeBasedArchiveRemover}. The method is expected to sort the supplied
 * file array in *descending* order of the files' last‑modified timestamps
 * (newest file first). The test creates three temporary files with known
 * modification times, shuffles them, invokes the method via a public wrapper,
 * and then verifies the resulting order.
 */
public class TimeBasedArchiveRemover_descendingSort_6_STest {

    /**
     * A thin subclass that exposes the protected {@code descendingSort} method
     * as a public one so that it can be invoked from the test.
     *
     * The {@link TimeBasedArchiveRemover} constructor requires a {@link FileNamePattern}
     * and a {@link RollingCalendar}. For the purpose of this test those arguments
     * are not used, so we pass {@code null} values. This is safe because the
     * {@code descendingSort} implementation does not touch the fields initialized
     * by the constructor.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {
        TestableTimeBasedArchiveRemover() {
            super(null, null);
        }

        public void publicDescendingSort(File[] files, Instant now) {
            super.descendingSort(files, now);
        }
    }

    @Test
    public void testDescendingSort() throws IOException {
        // ----- arrange -------------------------------------------------------
        // Create a temporary directory to hold the test files
        Path tempDir = Files.createTempDirectory("tbar_descendingSort_test");
        try {
            // Create three files with distinct last‑modified timestamps
            File fileOld = Files.createFile(tempDir.resolve("old.log")).toFile();
            File fileMid = Files.createFile(tempDir.resolve("mid.log")).toFile();
            File fileNew = Files.createFile(tempDir.resolve("new.log")).toFile();

            long now = System.currentTimeMillis();
            // old: now - 3000 ms, mid: now - 2000 ms, new: now - 1000 ms
            fileOld.setLastModified(now - 3000);
            fileMid.setLastModified(now - 2000);
            fileNew.setLastModified(now - 1000);

            // Put them in a non‑sorted order
            File[] unsorted = new File[] { fileOld, fileNew, fileMid };

            // ----- act -----------------------------------------------------------
            TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover();
            remover.publicDescendingSort(unsorted, Instant.ofEpochMilli(now));

            // ----- assert --------------------------------------------------------
            // Expected order: newest first → new, mid, old
            assertEquals("new.log should be first (newest)", fileNew, unsorted[0]);
            assertEquals("mid.log should be second", fileMid, unsorted[1]);
            assertEquals("old.log should be third (oldest)", fileOld, unsorted[2]);

            // Additionally verify that the timestamps are indeed descending
            assertTrue("First file must be newer than second",
                    unsorted[0].lastModified() > unsorted[1].lastModified());
            assertTrue("Second file must be newer than third",
                    unsorted[1].lastModified() > unsorted[2].lastModified());

        } finally {
            // Clean up the temporary files and directory
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
