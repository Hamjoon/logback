package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.Arrays;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link SizeAndTimeBasedArchiveRemover}.  The test uses a concrete subclass that
 * overrides {@code createStemRegex(Instant)} to return a deterministic regular
 * expression so that the index extraction logic can be exercised.
 */
public class SizeAndTimeBasedArchiveRemover_descendingSort_2_SBTest {

    /**
     * Concrete subclass exposing the protected {@code descendingSort} method and
     * providing a predictable regex for index extraction.
     */
    private static class TestRemover extends SizeAndTimeBasedArchiveRemover {
        /** expose the protected method for the test */
        void callDescendingSort(File[] files, Instant instant) {
            descendingSort(files, instant);
        }

        /** return a regex that captures a trailing numeric index before ".log" */
        @Override
        protected String createStemRegex(Instant instant) {
            // Example file name: "myapp-20210101-3.log"
            // The regex captures the index (group 1) after the last dash.
            return ".*-(\\d+)\\.log";
        }
    }

    @Test
    public void testDescendingSort() throws IOException {
        // --------------------------------------------------------------------
        // 1. Set up a temporary directory with files whose names contain an index.
        // --------------------------------------------------------------------
        File tempDir = File.createTempFile("sizeAndTimeBasedTest", "");
        // delete the file and turn it into a directory
        assertTrue("Could not delete temp file", tempDir.delete());
        assertTrue("Could not create temp directory", tempDir.mkdir());

        // Files with indices 5, 1, 3 (unsorted order)
        File f5 = new File(tempDir, "myapp-20210101-5.log");
        File f1 = new File(tempDir, "myapp-20210101-1.log");
        File f3 = new File(tempDir, "myapp-20210101-3.log");
        // create the files on disk (required for getName() to work, but not for sorting)
        assertTrue(f5.createNewFile());
        assertTrue(f1.createNewFile());
        assertTrue(f3.createNewFile());

        File[] files = new File[] { f5, f1, f3 };
        // Shuffle to ensure the initial order is not already sorted
        Arrays.sort(files, (a, b) -> a.getName().compareTo(b.getName()));
        // At this point the order is 1,3,5 (lexicographically). We'll reverse it later.

        // --------------------------------------------------------------------
        // 2. Invoke the method under test.
        // --------------------------------------------------------------------
        TestRemover remover = new TestRemover();
        remover.callDescendingSort(files, Instant.now());

        // --------------------------------------------------------------------
        // 3. Verify that the array is now sorted in descending order of the index.
        // --------------------------------------------------------------------
        assertEquals("5.log should be first (largest index)", f5.getName(), files[0].getName());
        assertEquals("3.log should be second", f3.getName(), files[1].getName());
        assertEquals("1.log should be third (smallest index)", f1.getName(), files[2].getName());

        // --------------------------------------------------------------------
        // 4. Clean up temporary files.
        // --------------------------------------------------------------------
        assertTrue(f5.delete());
        assertTrue(f1.delete());
        assertTrue(f3.delete());
        assertTrue(tempDir.delete());
    }
}
