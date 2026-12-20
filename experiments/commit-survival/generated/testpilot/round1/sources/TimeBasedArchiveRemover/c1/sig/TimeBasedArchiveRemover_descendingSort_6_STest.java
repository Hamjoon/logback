package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_descendingSort_6_STest {

    /**
     * A thin wrapper that makes the protected {@code descendingSort} method
     * publicly accessible for the test.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {
        public void sort(File[] files, Instant instant) {
            descendingSort(files, instant);
        }
    }

    @Test
    public void testDescendingSort() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary directory and three files whose names contain
        //    dates that can be parsed by the pattern "log-%d{yyyy-MM-dd}.log".
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("tbar-test-");
        try {
            // Files with dates 2023‑01‑01, 2023‑01‑03, 2023‑01‑02
            File f1 = Files.createFile(tempDir.resolve("log-2023-01-01.log")).toFile();
            File f2 = Files.createFile(tempDir.resolve("log-2023-01-03.log")).toFile();
            File f3 = Files.createFile(tempDir.resolve("log-2023-01-02.log")).toFile();

            File[] files = new File[] { f1, f2, f3 };

            // -----------------------------------------------------------------
            // 2. Prepare the remover with a matching file‑name pattern.
            // -----------------------------------------------------------------
            TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover();
            // The context is not used by descendingSort, but the base class
            // expects a non‑null context; we provide a simple mock.
            remover.setContext(Mockito.mock(Context.class));
            remover.setFileNamePattern("log-%d{yyyy-MM-dd}.log");

            // -----------------------------------------------------------------
            // 3. Invoke the method under test.
            // -----------------------------------------------------------------
            remover.sort(files, Instant.now());

            // -----------------------------------------------------------------
            // 4. Verify that the array is now sorted in *descending* order
            //    (newest date first).
            // -----------------------------------------------------------------
            assertEquals("log-2023-01-03.log", files[0].getName());
            assertEquals("log-2023-01-02.log", files[1].getName());
            assertEquals("log-2023-01-01.log", files[2].getName());
        } finally {
            // Clean up the temporary directory and its contents.
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
