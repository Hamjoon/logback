package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Test that {@link TimeBasedArchiveRemover#removeFolderIfEmpty(File)} correctly
 * removes an empty directory and leaves a non‑empty one untouched.
 */
public class TimeBasedArchiveRemover_removeFolderIfEmpty_10_SBTest {

    @Test
    public void testRemoveFolderIfEmpty() throws IOException {
        // -----------------------------------------------------------------
        // 1. Set up a temporary root directory for the test
        // -----------------------------------------------------------------
        Path root = Files.createTempDirectory("tbar_test_root");
        root.toFile().deleteOnExit();

        // -----------------------------------------------------------------
        // 2. Create an empty directory – it should be removed
        // -----------------------------------------------------------------
        Path emptyDir = Files.createDirectory(root.resolve("empty"));
        emptyDir.toFile().deleteOnExit(); // safety net

        // -----------------------------------------------------------------
        // 3. Create a non‑empty directory – it should stay
        // -----------------------------------------------------------------
        Path nonEmptyDir = Files.createDirectory(root.resolve("nonEmpty"));
        Files.createFile(nonEmptyDir.resolve("file.txt"));
        nonEmptyDir.toFile().deleteOnExit(); // safety net

        // -----------------------------------------------------------------
        // 4. Build a TimeBasedArchiveRemover instance.
        //    The constructor requires a FileNamePattern and a RollingCalendar.
        // -----------------------------------------------------------------
        FileNamePattern fileNamePattern = new FileNamePattern("test-%d{yyyy-MM-dd}.log", null);
        RollingCalendar rollingCalendar = new RollingCalendar();
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // -----------------------------------------------------------------
        // 5. Invoke the method on the empty directory and verify removal
        // -----------------------------------------------------------------
        remover.removeFolderIfEmpty(emptyDir.toFile());
        assertThat("Empty directory should be removed", emptyDir.toFile().exists(), Matchers.is(false));

        // -----------------------------------------------------------------
        // 6. Invoke the method on the non‑empty directory and verify it stays
        // -----------------------------------------------------------------
        remover.removeFolderIfEmpty(nonEmptyDir.toFile());
        assertThat("Non‑empty directory should remain", nonEmptyDir.toFile().exists(), Matchers.is(true));

        // -----------------------------------------------------------------
        // 7. Clean up the temporary root directory recursively
        // -----------------------------------------------------------------
        deleteRecursively(root.toFile());
    }

    // -----------------------------------------------------------------
    // Helper to delete a directory tree
    // -----------------------------------------------------------------
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }
}
