package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.time.Instant;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link TimeBasedArchiveRemover}. In the base implementation the method is a
 * no‑op, therefore the order of the supplied array must remain unchanged.
 */
public class TimeBasedArchiveRemover_descendingSort_6_SBTest {

    /**
     * Helper subclass that makes the protected {@code descendingSort} method
     * accessible for testing. The superclass constructor requires a
     * {@link FileNamePattern} and a {@link RollingCalendar}; for the purpose of
     * this test we can safely pass {@code null} because the {@code descendingSort}
     * implementation does not use them.
     */
    private static class TestRemover extends TimeBasedArchiveRemover {
        TestRemover() {
            // The base class constructor expects a FileNamePattern and a RollingCalendar.
            // Passing null is acceptable for the no‑op implementation we are testing.
            super(null, null);
        }

        void invokeDescendingSort(File[] files, Instant instant) {
            // call the protected method defined in the super‑class
            super.descendingSort(files, instant);
        }
    }

    @Test
    public void testDescendingSort() throws Exception {
        // --------------------------------------------------------------------
        // 1. Set up a temporary directory with a few files in a known order.
        // --------------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("tbar-test-");
        tempDir.toFile().deleteOnExit();

        File f1 = Files.createFile(tempDir.resolve("alpha.log")).toFile();
        File f2 = Files.createFile(tempDir.resolve("beta.log")).toFile();
        File f3 = Files.createFile(tempDir.resolve("gamma.log")).toFile();

        // Ensure deterministic order: we deliberately arrange the array.
        File[] originalOrder = new File[] { f1, f2, f3 };
        // Keep a copy for later comparison.
        File[] expectedOrder = originalOrder.clone();

        // --------------------------------------------------------------------
        // 2. Invoke the method under test.
        // --------------------------------------------------------------------
        TestRemover remover = new TestRemover();
        remover.invokeDescendingSort(originalOrder, Instant.now());

        // --------------------------------------------------------------------
        // 3. Verify that the array order has not been altered.
        // --------------------------------------------------------------------
        assertArrayEquals(
                "descendingSort should leave the array unchanged in the base class",
                expectedOrder,
                originalOrder);
    }
}
