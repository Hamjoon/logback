package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Instant;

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
        // -----------------------------------------------------------------
        // 1️⃣  Set‑up a temporary directory with a few files whose names encode
        //     dates in ascending order.
        // -----------------------------------------------------------------
        File tempDir = new File(System.getProperty("java.io.tmpdir"),
                "tbar_descendingSort_test_" + System.nanoTime());
        assertTrue("Failed to create temp directory", tempDir.mkdir());

        try {
            File fJan = new File(tempDir, "log-2023-01-01.log");
            File fFeb = new File(tempDir, "log-2023-02-01.log");
            File fMar = new File(tempDir, "log-2023-03-01.log");

            for (File f : new File[]{fJan, fFeb, fMar}) {
                assertTrue("Failed to create file " + f.getName(), f.createNewFile());
            }

            // -----------------------------------------------------------------
            // 2️⃣  Create the TimeBasedArchiveRemover instance. Its constructor
            //     requires a FileNamePattern and a RollingCalendar – both are
            //     irrelevant for the sorting logic, so we can safely mock them.
            // -----------------------------------------------------------------
            FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
            RollingCalendar mockCalendar = Mockito.mock(RollingCalendar.class);
            TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(mockPattern, mockCalendar);

            // -----------------------------------------------------------------
            // 3️⃣  Access the protected descendingSort method via reflection.
            // -----------------------------------------------------------------
            Method descendingSort = TimeBasedArchiveRemover.class
                    .getDeclaredMethod("descendingSort", File[].class, Instant.class);
            descendingSort.setAccessible(true);

            // -----------------------------------------------------------------
            // 4️⃣  Invoke the method with a randomly ordered array.
            // -----------------------------------------------------------------
            File[] files = new File[]{fFeb, fJan, fMar};
            descendingSort.invoke(remover, files, Instant.now());

            // -----------------------------------------------------------------
            // 5️⃣  Verify that the array is now sorted in descending lexical order.
            // -----------------------------------------------------------------
            assertEquals("log-2023-03-01.log", files[0].getName());
            assertEquals("log-2023-02-01.log", files[1].getName());
            assertEquals("log-2023-01-01.log", files[2].getName());

            // -----------------------------------------------------------------
            // 6️⃣  Verify stability when duplicate names are present.
            // -----------------------------------------------------------------
            File[] duplicateFiles = new File[]{fJan, fJan, fFeb};
            descendingSort.invoke(remover, duplicateFiles, Instant.now());

            // Expected order: Feb, Jan, Jan
            assertEquals("log-2023-02-01.log", duplicateFiles[0].getName());
            assertEquals("log-2023-01-01.log", duplicateFiles[1].getName());
            assertEquals("log-2023-01-01.log", duplicateFiles[2].getName());

        } finally {
            // -----------------------------------------------------------------
            // 7️⃣  Clean‑up: delete the temporary files and directory.
            // -----------------------------------------------------------------
            if (tempDir.exists()) {
                for (File child : tempDir.listFiles()) {
                    child.delete();
                }
                tempDir.delete();
            }
        }
    }
}
