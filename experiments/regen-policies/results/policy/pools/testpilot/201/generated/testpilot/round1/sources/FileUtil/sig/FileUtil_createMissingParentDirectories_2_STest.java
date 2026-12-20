package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileUtil#createMissingParentDirectories(File)}.
 */
public class FileUtil_createMissingParentDirectories_2_STest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // 1. Create a temporary base directory that will be automatically cleaned up by the OS.
        File baseTempDir = File.createTempFile("logback-test-", "");
        // The temp file is a regular file; delete it so we can use its path as a directory.
        assertTrue("Unable to delete temporary file", baseTempDir.delete());
        // Ensure the base directory now exists.
        assertTrue("Base temporary directory could not be created", baseTempDir.mkdir());

        // 2. Build a file whose parent directories do not exist yet.
        File deepFile = new File(baseTempDir,
                "level1/level2/level3/target.log");

        // At this point none of the parent directories exist.
        assertFalse("Parent directory should not exist before the call",
                deepFile.getParentFile().exists());

        // 3. Invoke the method under test.
        boolean created = FileUtil.createMissingParentDirectories(deepFile);

        // 4. Verify that the method reports success.
        assertTrue("Method should return true when directories are created", created);

        // 5. Verify that the full parent hierarchy now exists.
        assertTrue("All parent directories should have been created",
                deepFile.getParentFile().exists());
        assertTrue("First level directory should exist",
                new File(baseTempDir, "level1").exists());
        assertTrue("Second level directory should exist",
                new File(baseTempDir, "level1/level2").exists());
        assertTrue("Third level directory should exist",
                new File(baseTempDir, "level1/level2/level3").exists());

        // 6. Clean up the temporary structure.
        // Delete the deepest directory first, then walk up.
        deleteRecursively(baseTempDir);
    }

    /**
     * Recursively deletes a file or directory.
     */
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
