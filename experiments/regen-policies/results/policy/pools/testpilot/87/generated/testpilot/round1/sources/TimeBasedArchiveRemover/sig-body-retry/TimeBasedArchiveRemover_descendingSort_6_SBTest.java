package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.time.Instant;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link TimeBasedArchiveRemover}. In the base class the implementation is a
 * no‑op, therefore the test verifies that the supplied array is left unchanged.
 */
public class TimeBasedArchiveRemover_descendingSort_6_SBTest {

    /**
     * Helper subclass that exposes the protected {@code descendingSort} method as
     * a public one so that it can be invoked from the test.
     *
     * The {@link TimeBasedArchiveRemover} constructor requires a {@link FileNamePattern}
     * and a {@link RollingCalendar}. For the purpose of this test those arguments
     * are not used, so we pass {@code null} values.
     */
    private static class TestRemover extends TimeBasedArchiveRemover {
        public TestRemover() {
            super(null, null); // arguments are irrelevant for the no‑op test
        }

        public void callDescendingSort(File[] files, Instant instant) {
            // invoke the protected method from the superclass
            super.descendingSort(files, instant);
        }
    }

    @Test
    public void testDescendingSort() throws IOException {
        // Create a temporary directory to hold the test files
        File tempDir = new File(System.getProperty("java.io.tmpdir"),
                "TimeBasedArchiveRemoverTest_" + System.nanoTime());
        assertTrue("Failed to create temp directory", tempDir.mkdir());

        // Create three files with distinct names (order deliberately shuffled)
        File fileC = new File(tempDir, "c.log");
        File fileA = new File(tempDir, "a.log");
        File fileB = new File(tempDir, "b.log");
        assertTrue(fileC.createNewFile());
        assertTrue(fileA.createNewFile());
        assertTrue(fileB.createNewFile());

        // Build the array in a non‑sorted order
        File[] original = new File[] { fileC, fileA, fileB };
        // Keep a copy for later comparison
        File[] expected = original.clone();

        // Invoke the method under test
        TestRemover remover = new TestRemover();
        remover.callDescendingSort(original, Instant.now());

        // Verify that the array has not been reordered (no‑op implementation)
        assertArrayEquals("The array should remain unchanged after descendingSort",
                expected, original);

        // Clean up temporary files
        assertTrue(fileC.delete());
        assertTrue(fileA.delete());
        assertTrue(fileB.delete());
        assertTrue(tempDir.delete());
    }
}
