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
public class FileUtil_createMissingParentDirectories_2_SDTest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // ------------------------------------------------------------
        // 1. Normal case – parent directories are missing and can be created
        // ------------------------------------------------------------
        Path tempRoot = Files.createTempDirectory("logback-test-");
        File nestedFile = tempRoot.resolve("a/b/c.txt").toFile();

        // sanity check: parents do not exist yet
        assertFalse("Parent directory should not exist before the call",
                nestedFile.getParentFile().exists());

        boolean created = FileUtil.createMissingParentDirectories(nestedFile);
        assertTrue("Method should return true when it successfully creates parents", created);
        assertTrue("Parent directories must exist after the call",
                nestedFile.getParentFile().exists());

        // ------------------------------------------------------------
        // 2. Failure case – a component of the parent path is a regular file
        // ------------------------------------------------------------
        File blockingFile = Files.createTempFile("logback-blocking", ".tmp").toFile();
        // Attempt to create a file under the regular file (which is impossible)
        File impossibleFile = new File(blockingFile, "sub/file.txt");

        boolean failed = FileUtil.createMissingParentDirectories(impossibleFile);
        assertFalse("Method should return false when a parent cannot be created", failed);
        // No directory named "sub" should have been created under the blocking file
        assertFalse("No directory should be created under a regular file parent",
                new File(blockingFile, "sub").exists());

        // ------------------------------------------------------------
        // 3. Edge case – the file has no parent component (e.g., just a name)
        // ------------------------------------------------------------
        File noParent = new File("justAFile.txt");
        // Ensure the file does not already exist to keep the test deterministic
        if (noParent.exists()) {
            noParent.delete();
        }

        boolean noParentResult = FileUtil.createMissingParentDirectories(noParent);
        assertTrue("Method should return true when the file has no parent component", noParentResult);

        // ------------------------------------------------------------
        // Cleanup
        // ------------------------------------------------------------
        deleteRecursively(tempRoot.toFile());
        blockingFile.delete();
        noParent.delete(); // safe even if it does not exist
    }

    /**
     * Recursively deletes a file or directory tree.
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
