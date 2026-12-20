package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileUtil#createMissingParentDirectories(File)}.
 */
public class FileUtil_createMissingParentDirectories_2_STest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // Create a temporary base directory that will be automatically cleaned up at the end of the test.
        Path baseDir = Files.createTempDirectory("fileutil-test-");
        try {
            // Build a file path whose parent directories do not exist yet.
            File targetFile = baseDir.resolve("level1/level2/target.txt").toFile();

            // Pre‑condition: the parent directory must not exist.
            assertFalse("Parent directory should not exist before the call",
                    targetFile.getParentFile().exists());

            // Invoke the method under test.
            boolean firstResult = FileUtil.createMissingParentDirectories(targetFile);

            // The method should have created the missing directories and returned true.
            assertTrue("Method should return true when it creates missing directories", firstResult);
            assertTrue("Parent directory must exist after the call",
                    targetFile.getParentFile().exists());
            assertTrue("Parent must be a directory",
                    targetFile.getParentFile().isDirectory());

            // A second invocation should succeed as well (directories already exist).
            boolean secondResult = FileUtil.createMissingParentDirectories(targetFile);
            assertTrue("Method should return true when directories already exist", secondResult);
        } finally {
            // Clean up the temporary directory recursively.
            deleteRecursively(baseDir.toFile());
        }
    }

    /**
     * Recursively deletes a file or directory.
     */
    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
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
