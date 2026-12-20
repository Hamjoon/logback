package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileUtil#createMissingParentDirectories(java.io.File)}.
 */
public class FileUtil_createMissingParentDirectories_2_SBTest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // ------------------------------------------------------------
        // 1) Normal case – parent directories do not exist and must be created.
        // ------------------------------------------------------------
        Path tempRoot = Files.createTempDirectory("FileUtilTest");
        File rootDir = tempRoot.toFile();

        // a nested file whose parent directories (a/b) are missing
        File nestedFile = new File(rootDir, "a/b/c.txt");
        assertNull("Parent should not exist before the call", nestedFile.getParentFile().getParentFile().listFiles());

        boolean created = FileUtil.createMissingParentDirectories(nestedFile);
        assertTrue("Method should return true when it creates missing parents", created);
        assertTrue("Parent directory should now exist", nestedFile.getParentFile().exists());
        assertTrue("Parent directory should be a directory", nestedFile.getParentFile().isDirectory());

        // ------------------------------------------------------------
        // 2) Edge case – file without a parent (no path separator).
        // ------------------------------------------------------------
        File noParentFile = new File("orphan.tmp"); // no directory component
        // Ensure the file does not actually exist on disk; we only care about the method's return value.
        if (noParentFile.exists()) {
            noParentFile.delete();
        }
        assertNull("File without a path should have null parent", noParentFile.getParentFile());

        boolean noParentResult = FileUtil.createMissingParentDirectories(noParentFile);
        assertTrue("Method should return true when parent is null (nothing to create)", noParentResult);

        // ------------------------------------------------------------
        // Cleanup temporary files/directories created for the test.
        // ------------------------------------------------------------
        deleteRecursively(rootDir);
        // The orphan.tmp file was never created, so no cleanup needed for it.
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
