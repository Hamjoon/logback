package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.nio.file.Files;
import java.nio.file.Path;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link SizeAndTimeBasedArchiveRemover}. The test creates a concrete subclass that
 * simply exposes the protected method. The {@link FileNamePattern} supplied to the
 * remover matches the file‑name pattern used in the test, so the default
 * {@code createStemRegex} implementation can extract the index correctly.
 */
public class SizeAndTimeBasedArchiveRemover_descendingSort_2_SBTest {

    /**
     * Concrete subclass exposing the protected {@code descendingSort} method.
     * No need to override {@code createStemRegex}; the supplied {@link FileNamePattern}
     * already yields the required regex (e.g. {@code myfile-(\d+).log}).
     */
    private static class TestRemover extends SizeAndTimeBasedArchiveRemover {

        /** expose the protected method for the test */
        void callDescendingSort(File[] files, Instant instant) {
            descendingSort(files, instant);
        }

        /** constructor matching the superclass requirements */
        TestRemover(FileNamePattern fileNamePattern) {
            // The second argument (RollingCalendar) is not used by descendingSort,
            // so we can safely pass {@code null}.
            super(fileNamePattern, null);
        }
    }

    @Test
    public void testDescendingSort() throws IOException {
        // ----- arrange -------------------------------------------------------
        // temporary directory to hold the test files
        Path tempDir = Files.createTempDirectory("size-time-archive-test");
        tempDir.toFile().deleteOnExit();

        // create files with indices 1, 3, 2 (intentionally out of order)
        File f1 = new File(tempDir.toFile(), "myfile-1.log");
        File f2 = new File(tempDir.toFile(), "myfile-2.log");
        File f3 = new File(tempDir.toFile(), "myfile-3.log");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // put them in an unsorted array
        File[] files = new File[] { f1, f3, f2 };

        // FileNamePattern that matches the test file names (myfile-%i.log)
        ContextBase context = new ContextBase();
        FileNamePattern pattern = new FileNamePattern("myfile-%i.log", context);

        TestRemover remover = new TestRemover(pattern);

        // ----- act -----------------------------------------------------------
        remover.callDescendingSort(files, Instant.now());

        // ----- assert --------------------------------------------------------
        // Expected order: 3, 2, 1 (descending by index)
        assertThat(
                "files should be sorted descending by extracted index",
                new String[] { files[0].getName(), files[1].getName(), files[2].getName() },
                arrayContaining("myfile-3.log", "myfile-2.log", "myfile-1.log")
        );
    }
}
