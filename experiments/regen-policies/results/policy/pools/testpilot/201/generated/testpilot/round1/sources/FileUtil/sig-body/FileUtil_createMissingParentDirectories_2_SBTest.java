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
public class FileUtil_createMissingParentDirectories_2_SBTest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // 1. File with no parent (e.g., simple name). Should return true without touching the filesystem.
        File noParentFile = new File("simpleName.txt");
        assertTrue("Method should return true when file has no parent", FileUtil.createMissingParentDirectories(noParentFile));

        // 2. File whose parent directory does not exist yet.
        File tempRoot = Files.createTempDirectory("fileutil_test_root").toFile();
        try {
            File missingParentFile = new File(tempRoot, "a/b/c/d.txt");
            // parent "a/b/c" does not exist
            assertFalse("Parent should not exist before call", missingParentFile.getParentFile().exists());

            boolean created = FileUtil.createMissingParentDirectories(missingParentFile);
            assertTrue("Method should return true after creating missing parents", created);
            assertTrue("Parent directories should now exist", missingParentFile.getParentFile().exists());

            // 3. File whose parent directory already exists.
            File existingParentFile = new File(missingParentFile.getParentFile(), "e.txt");
            assertTrue("Parent already exists", existingParentFile.getParentFile().exists());
            assertTrue("Method should return true when parent already exists",
                    FileUtil.createMissingParentDirectories(existingParentFile));
        } finally {
            // Clean up the temporary directory recursively.
            deleteRecursively(tempRoot);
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
