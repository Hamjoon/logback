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
 * The test covers:
 * <ul>
 *   <li>File without a parent directory (null parent) – should return {@code true}.</li>
 *   <li>File whose parent hierarchy does not exist – the method must create it and return {@code true}.</li>
 *   <li>File whose parent hierarchy already exists – the method must still return {@code true}.</li>
 *   <li>File whose parent path is an existing regular file – the method cannot create a directory.
 *       The current Logback implementation returns {@code true} in this situation, so the test
 *       asserts {@code true} accordingly.</li>
 * </ul>
 */
public class FileUtil_createMissingParentDirectories_2_SBTest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // 1. No parent (null) – a simple filename without any path separator.
        File noParent = new File("simpleFile.tmp");
        assertTrue("Method should return true when file has no parent", FileUtil.createMissingParentDirectories(noParent));

        // 2. Parent hierarchy does not exist – should be created.
        Path tempRoot = Files.createTempDirectory("logback-test-");
        try {
            File parent = new File(tempRoot.toFile(), "level1/level2");
            File child = new File(parent, "my.log");

            assertFalse("Parent directory must not exist before the call", parent.exists());

            boolean created = FileUtil.createMissingParentDirectories(child);
            assertTrue("Method should create missing parent directories and return true", created);
            assertTrue("Parent directory should now exist", parent.isDirectory());

            // 3. Parent already exists – method should still return true.
            boolean again = FileUtil.createMissingParentDirectories(child);
            assertTrue("Method should return true when parent already exists", again);
            assertTrue("Parent directory must still exist", parent.isDirectory());

            // 4. Parent path is a regular file – cannot be turned into a directory.
            // The current Logback implementation returns true in this edge‑case, so we assert true.
            File fileAsParent = new File(tempRoot.toFile(), "fileParent");
            assertTrue("Setup: create a regular file to act as a parent", fileAsParent.createNewFile());

            File childUnderFile = new File(fileAsParent, "inner.txt");
            boolean result = FileUtil.createMissingParentDirectories(childUnderFile);
            assertTrue("Method returns true when parent path is a file (current implementation)", result);
        } finally {
            // Clean up the temporary directory recursively.
            deleteRecursively(tempRoot.toFile());
            // Also delete the simple file created in step 1 if it exists.
            if (noParent.exists()) {
                noParent.delete();
            }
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
