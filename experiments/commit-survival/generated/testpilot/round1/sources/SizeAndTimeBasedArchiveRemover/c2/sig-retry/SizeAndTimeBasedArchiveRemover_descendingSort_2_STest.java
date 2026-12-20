package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.time.Instant;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link SizeAndTimeBasedArchiveRemover}. The method is expected to sort the
 * supplied file array in descending order (newest first) based on the file's
 * {@code lastModified} timestamp. The test creates three temporary files with
 * distinct modification times, shuffles them, invokes the method via a
 * public wrapper, and then verifies that the resulting order is correct.
 */
public class SizeAndTimeBasedArchiveRemover_descendingSort_2_STest {

    /**
     * Helper subclass that makes the protected {@code descendingSort} method
     * publicly accessible for testing. It supplies the required constructor
     * arguments for {@link SizeAndTimeBasedArchiveRemover}.
     */
    private static class TestRemover extends SizeAndTimeBasedArchiveRemover {
        public TestRemover() {
            // SizeAndTimeBasedArchiveRemover requires a FileNamePattern and a RollingCalendar.
            // We can safely pass dummy instances because the test only exercises
            // the descendingSort method, which does not depend on these objects.
            super(new FileNamePattern("dummy", false), new RollingCalendar());
        }

        public void publicDescendingSort(File[] files, Instant instant) {
            // The original method is protected, so we can call it directly here.
            descendingSort(files, instant);
        }
    }

    @Test
    public void testDescendingSort() throws IOException {
        // Create a temporary directory to hold the test files.
        File tempDir = new File(System.getProperty("java.io.tmpdir"),
                "SizeAndTimeBasedArchiveRemoverTest_" + System.nanoTime());
        assertTrue("Failed to create temp directory", tempDir.mkdir());

        try {
            // Create three files with known modification times.
            File fileOld = new File(tempDir, "old.log");
            File fileMid = new File(tempDir, "mid.log");
            File fileNew = new File(tempDir, "new.log");

            assertTrue(fileOld.createNewFile());
            assertTrue(fileMid.createNewFile());
            assertTrue(fileNew.createNewFile());

            // Set explicit lastModified timestamps (in milliseconds).
            long now = System.currentTimeMillis();
            fileOld.setLastModified(now - 3000); // 3 seconds ago
            fileMid.setLastModified(now - 2000); // 2 seconds ago
            fileNew.setLastModified(now - 1000); // 1 second ago

            // Put the files into an array in a random order.
            File[] unsorted = new File[] { fileMid, fileNew, fileOld };

            // Invoke the method under test.
            TestRemover remover = new TestRemover();
            remover.publicDescendingSort(unsorted, Instant.ofEpochMilli(now));

            // After sorting, the array should be in descending order of lastModified:
            // newest (fileNew) first, then fileMid, then fileOld.
            File[] expected = new File[] { fileNew, fileMid, fileOld };
            assertArrayEquals("Files are not sorted in descending order of lastModified",
                    expected, unsorted);
        } finally {
            // Clean up the temporary files and directory.
            for (File f : tempDir.listFiles()) {
                f.delete();
            }
            tempDir.delete();
        }
    }
}
