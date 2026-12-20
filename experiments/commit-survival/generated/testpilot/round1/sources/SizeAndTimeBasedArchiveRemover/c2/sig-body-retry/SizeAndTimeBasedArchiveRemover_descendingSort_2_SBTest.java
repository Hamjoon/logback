package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.rolling.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.Arrays;
import java.util.Date;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link SizeAndTimeBasedArchiveRemover}.  The test uses a concrete subclass that
 * supplies a deterministic {@link FileNamePattern} so that the index extraction
 * logic can be exercised.
 */
public class SizeAndTimeBasedArchiveRemover_descendingSort_2_SBTest {

    /**
     * Concrete subclass exposing the protected {@code descendingSort} method and
     * providing the required constructor arguments.
     */
    private static class TestRemover extends SizeAndTimeBasedArchiveRemover {

        /** Constructor that supplies a dummy {@link FileNamePattern} and {@link RollingCalendar}. */
        TestRemover() {
            super(
                // pattern: <prefix>-<date>-<index>.log
                new FileNamePattern("myapp-%d{yyyyMMdd}-%i.log"),
                // a minimal RollingCalendar implementation – the actual calendar logic
                // is irrelevant for this test.
                new RollingCalendar() {
                    @Override
                    public Date getNextTriggeringDate(Date date) {
                        // simply return the next day; the exact value is not used.
                        return new Date(date.getTime() + 24L * 60L * 60L * 1000L);
                    }
                }
            );
        }

        /** Expose the protected method for the test. */
        void callDescendingSort(File[] files, Instant instant) {
            descendingSort(files, instant);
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
        // At this point the order is 1,3,5 (lexicographically). We'll sort later.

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
