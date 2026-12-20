package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Tests for {@link FileUtil#createMissingParentDirectories(File)}.
 */
public class FileUtil_createMissingParentDirectories_2_STest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // Create a temporary root directory that will be cleaned up after the test.
        File tempRoot = Files.createTempDirectory("fileutil_test_root").toFile();
        tempRoot.deleteOnExit();

        // Build a nested file path whose parent directories do not exist yet.
        File nestedFile = new File(tempRoot, "level1/level2/level3/sample.log");

        // Pre‑condition: the parent directory hierarchy must be absent.
        assertFalse("Parent directories should not exist before the call",
                nestedFile.getParentFile().exists());

        // Invoke the method under test.
        boolean firstCallResult = FileUtil.createMissingParentDirectories(nestedFile);
        assertTrue("Method should return true when it creates missing directories", firstCallResult);
        assertTrue("Parent directories must exist after the call",
                nestedFile.getParentFile().exists());
        assertTrue("Parent must be a directory", nestedFile.getParentFile().isDirectory());

        // A second invocation should be a no‑op but still return true.
        boolean secondCallResult = FileUtil.createMissingParentDirectories(nestedFile);
        assertTrue("Method should return true when directories already exist", secondCallResult);

        // Edge case: a File with no parent (e.g., just a name) should also return true.
        File noParent = new File("orphan.txt");
        boolean noParentResult = FileUtil.createMissingParentDirectories(noParent);
        assertTrue("Method should return true for a file without a parent directory", noParentResult);

        // Clean up the temporary directory hierarchy.
        deleteRecursively(tempRoot);
    }

    /**
     * Recursively deletes a file or directory.
     *
     * @param file the file or directory to delete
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
