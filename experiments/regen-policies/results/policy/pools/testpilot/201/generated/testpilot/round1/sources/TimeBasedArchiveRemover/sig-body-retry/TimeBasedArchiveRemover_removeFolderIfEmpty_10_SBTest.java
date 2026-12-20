package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TimeZone;

import static org.junit.Assert.*;

/**
 * Tests for {@link TimeBasedArchiveRemover#removeFolderIfEmpty(java.io.File)}.
 */
public class TimeBasedArchiveRemover_removeFolderIfEmpty_10_SBTest {

    @Test
    public void testRemoveFolderIfEmpty() throws IOException {
        // Arrange: create a temporary root directory containing an empty sub‑directory
        // and a non‑empty sub‑directory.
        Path rootPath = Files.createTempDirectory("tbar_test_root");
        File root = rootPath.toFile();

        File emptyDir = new File(root, "empty");
        assertTrue("Failed to create empty directory", emptyDir.mkdir());

        File nonEmptyDir = new File(root, "nonEmpty");
        assertTrue("Failed to create non‑empty directory", nonEmptyDir.mkdir());

        File childFile = new File(nonEmptyDir, "a.txt");
        Files.write(childFile.toPath(), "sample".getBytes());

        // Build the required constructor arguments for TimeBasedArchiveRemover
        ContextBase context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("dummy", context);
        RollingCalendar rollingCalendar = new RollingCalendar(fileNamePattern, TimeZone.getDefault());

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);

        // Act 1: try to delete the empty directory.
        remover.removeFolderIfEmpty(emptyDir);

        // Assert 1: the empty directory should have been removed.
        assertFalse("Empty directory should be deleted", emptyDir.exists());

        // Act 2: try to delete the non‑empty directory.
        remover.removeFolderIfEmpty(nonEmptyDir);

        // Assert 2: the non‑empty directory and its content must still exist.
        assertTrue("Non‑empty directory must remain", nonEmptyDir.exists());
        assertTrue("File inside non‑empty directory must remain", childFile.exists());

        // Cleanup: delete everything we created.
        deleteRecursively(root);
    }

    /**
     * Recursively deletes a file or directory.
     */
    private static void deleteRecursively(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        f.delete();
    }
}
