package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

/**
 * Tests for {@link FileUtil#createMissingParentDirectories(File)}.
 */
public class FileUtil_createMissingParentDirectories_2_SBDTest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // -----------------------------------------------------------------
        // 1) File without a parent (e.g. "orphan.txt") – method should return true
        //    and do nothing.
        // -----------------------------------------------------------------
        File noParentFile = new File("orphan.txt");
        assertNull("Parent should be null for a simple filename", noParentFile.getParentFile());

        boolean resultNoParent = FileUtil.createMissingParentDirectories(noParentFile);
        assertTrue("Method must return true when there is no parent directory", resultNoParent);

        // -----------------------------------------------------------------
        // 2) File whose parent directories do not exist – method should create them.
        // -----------------------------------------------------------------
        Path tempRoot = Files.createTempDirectory("fileutil_test");
        try {
            // Build a nested path that does not exist yet.
            File nestedFile = new File(tempRoot.toFile(), "level1/level2/level3/file.txt");
            File parentDir = nestedFile.getParentFile();

            // Pre‑condition: parent directory must not exist.
            assertFalse("Parent directory must not exist before the call", parentDir.exists());

            boolean result = FileUtil.createMissingParentDirectories(nestedFile);
            assertTrue("Method should return true after creating missing parents", result);

            // Post‑condition: parent directory now exists and is a directory.
            assertTrue("Parent directory should exist after the call", parentDir.exists());
            assertTrue("Parent should be a directory", parentDir.isDirectory());
        } finally {
            // Clean up the temporary directory tree.
            deleteRecursively(tempRoot);
        }
    }

    /**
     * Recursively deletes a directory tree.
     */
    private static void deleteRecursively(Path root) throws IOException {
        if (Files.notExists(root)) {
            return;
        }
        Files.walk(root)
                .sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(File::delete);
    }
}
