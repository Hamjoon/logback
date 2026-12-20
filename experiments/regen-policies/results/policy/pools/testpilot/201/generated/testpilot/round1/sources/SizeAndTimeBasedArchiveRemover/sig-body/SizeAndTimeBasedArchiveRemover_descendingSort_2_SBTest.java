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

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link SizeAndTimeBasedArchiveRemover}. The test creates a concrete subclass that
 * overrides {@code createStemRegex} so that we can control the file‑name pattern
 * used for extracting the index. After invoking the method we verify that the
 * files are sorted in descending order of the extracted index.
 */
public class SizeAndTimeBasedArchiveRemover_descendingSort_2_SBTest {

    /**
     * Concrete subclass exposing the protected {@code descendingSort} method and
     * providing a deterministic regex for index extraction.
     */
    private static class TestRemover extends SizeAndTimeBasedArchiveRemover {
        /** expose the protected method for the test */
        void callDescendingSort(File[] files, Instant instant) {
            descendingSort(files, instant);
        }

        /** force a known regex: file names like {@code myfile-<index>.log} */
        @Override
        protected String createStemRegex(Instant instant) {
            // group 1 captures the numeric index
            return "myfile-(\\d+)\\.log";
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
        File f3 = new File(tempDir.toFile(), "myfile-3.log");
        File f2 = new File(tempDir.toFile(), "myfile-2.log");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // put them in an unsorted array
        File[] files = new File[] { f1, f3, f2 };

        TestRemover remover = new TestRemover();

        // ----- act -----------------------------------------------------------
        remover.callDescendingSort(files, Instant.now());

        // ----- assert --------------------------------------------------------
        // Expected order: 3, 2, 1 (descending by index)
        assertThat("files should be sorted descending by extracted index",
                new String[] { files[0].getName(), files[1].getName(), files[2].getName() },
                arrayContaining("myfile-3.log", "myfile-2.log", "myfile-1.log"));
    }
}
