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
public class FileUtil_createMissingParentDirectories_2_SBTest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // -------------------------------------------------
        // 1) File with no parent (e.g. just a simple name)
        // -------------------------------------------------
        File noParent = new File("orphanFile.txt");
        assertNull("Parent should be null for a simple name", noParent.getParentFile());
        // The method should simply return true and not throw
        assertTrue("Method must return true when parent is null", FileUtil.createMissingParentDirectories(noParent));

        // -------------------------------------------------
        // 2) File whose parent directory does not exist yet
        // -------------------------------------------------
        // Create a temporary base directory that will be automatically cleaned up
        Path tempBase = Files.createTempDirectory("fileutil-test-");
        try {
            // Build a nested, non‑existent directory structure under the temp base
            File missingParentFile = tempBase.resolve("a/b/c/missing.txt").toFile();

            // Ensure the parent really does not exist before the call
            File parentDir = missingParentFile.getParentFile();
            assertFalse("Parent directory must not exist before the test", parentDir.exists());

            // Invoke the method under test
            boolean created = FileUtil.createMissingParentDirectories(missingParentFile);
            assertTrue("Method should report success when it creates missing parents", created);

            // Verify that the whole directory chain now exists and is a directory
            assertTrue("Parent directory should now exist", parentDir.exists());
            assertTrue("Parent directory should be a directory", parentDir.isDirectory());

            // Clean up the file we created (if any) – the directories will be removed later
            missingParentFile.createNewFile();
            assertTrue("Test file should have been created", missingParentFile.isFile());
        } finally {
            // Recursively delete the temporary directory tree
            deleteRecursively(tempBase.toFile());
        }
    }

    /**
     * Helper that deletes a file or directory tree.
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
