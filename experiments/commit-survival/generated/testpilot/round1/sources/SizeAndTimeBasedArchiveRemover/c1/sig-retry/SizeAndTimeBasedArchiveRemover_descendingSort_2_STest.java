package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.time.Instant;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link SizeAndTimeBasedArchiveRemover}. The test creates three temporary files,
 * sets distinct {@code lastModified} timestamps, invokes the sort and verifies
 * that the resulting order is descending (newest first).
 */
public class SizeAndTimeBasedArchiveRemover_descendingSort_2_STest {

    /**
     * Helper subclass that exposes the protected {@code descendingSort} method
     * as a public method for testing purposes. The superclass constructor
     * requires a {@link FileNamePattern} and a {@link RollingCalendar}; for the
     * purpose of this test they are not used, so {@code null} values are passed.
     */
    private static class TestableRemover extends SizeAndTimeBasedArchiveRemover {
        TestableRemover() {
            super(null, null); // arguments are irrelevant for descendingSort
        }

        public void callDescendingSort(File[] files, Instant instant) {
            super.descendingSort(files, instant);
        }
    }

    @Test
    public void testDescendingSort() throws IOException {
        // Create three temporary files
        File f1 = File.createTempFile("logback-test-", ".log");
        File f2 = File.createTempFile("logback-test-", ".log");
        File f3 = File.createTempFile("logback-test-", ".log");

        // Ensure they are deleted on JVM exit (in case the test fails before cleanup)
        f1.deleteOnExit();
        f2.deleteOnExit();
        f3.deleteOnExit();

        // Assign distinct lastModified timestamps (in milliseconds)
        long now = System.currentTimeMillis();
        f1.setLastModified(now - 3000); // oldest
        f2.setLastModified(now - 2000);
        f3.setLastModified(now - 1000); // newest

        // Put them in an unsorted array
        File[] files = new File[] { f1, f3, f2 };

        // Invoke the method under test
        TestableRemover remover = new TestableRemover();
        remover.callDescendingSort(files, Instant.ofEpochMilli(now));

        // Verify that the array is now sorted with the newest file first
        assertSame("First element should be the newest file", f3, files[0]);
        assertSame("Second element should be the middle file", f2, files[1]);
        assertSame("Third element should be the oldest file", f1, files[2]);

        // Clean up the temporary files
        assertTrue("File should be deletable", f1.delete());
        assertTrue("File should be deletable", f2.delete());
        assertTrue("File should be deletable", f3.delete());
    }
}
