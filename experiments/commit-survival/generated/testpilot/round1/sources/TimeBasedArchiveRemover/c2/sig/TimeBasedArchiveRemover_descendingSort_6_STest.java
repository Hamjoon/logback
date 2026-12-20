package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Arrays;

/**
 * Tests the protected {@code descendingSort(File[], Instant)} method of
 * {@link TimeBasedArchiveRemover}. The method is expected to sort the supplied
 * {@code File[]} array in descending order based on the lexical order of the
 * file names (which, for time‑based rolling policies, corresponds to a
 * descending chronological order).
 */
public class TimeBasedArchiveRemover_descendingSort_6_STest {

    @Test
    public void testDescendingSort() throws Exception {
        // Create a temporary directory to hold the test files
        File tempDir = new File(System.getProperty("java.io.tmpdir"),
                "tbar_descendingSort_test_" + System.nanoTime());
        assertTrue("Failed to create temp directory", tempDir.mkdir());

        try {
            // Create files with names that encode dates in ascending order
            File fJan = new File(tempDir, "log-2023-01-01.log");
            File fFeb = new File(tempDir, "log-2023-02-01.log");
            File fMar = new File(tempDir, "log-2023-03-01.log");

            // Touch the files so they actually exist on disk
            for (File f : new File[]{fJan, fFeb, fMar}) {
                assertTrue("Failed to create file " + f.getName(), f.createNewFile());
            }

            // Put them into an array in a random order
            File[] files = new File[]{fFeb, fJan, fMar};

            // Use reflection to access the protected method
            Method descendingSort = TimeBasedArchiveRemover.class
                    .getDeclaredMethod("descendingSort", File[].class, Instant.class);
            descendingSort.setAccessible(true);

            // Invoke the method – the array should be sorted in descending order
            descendingSort.invoke(new TimeBasedArchiveRemover(), files, Instant.now());

            // Verify the order: March, February, January
            assertEquals("log-2023-03-01.log", files[0].getName());
            assertEquals("log-2023-02-01.log", files[1].getName());
            assertEquals("log-2023-01-01.log", files[2].getName());

            // Additionally, ensure that the sorting is stable with equal names
            // (i.e., no unexpected reordering). Duplicate a file name and sort again.
            File[] duplicateFiles = new File[]{fJan, fJan, fFeb};
            descendingSort.invoke(new TimeBasedArchiveRemover(), duplicateFiles, Instant.now());
            // Expected order: Feb, Jan, Jan
            assertEquals("log-2023-02-01.log", duplicateFiles[0].getName());
            assertEquals("log-2023-01-01.log", duplicateFiles[1].getName());
            assertEquals("log-2023-01-01.log", duplicateFiles[2].getName());

        } finally {
            // Clean up: delete files and directory
            if (tempDir.exists()) {
                for (File child : tempDir.listFiles()) {
                    child.delete();
                }
                tempDir.delete();
            }
        }
    }
}
