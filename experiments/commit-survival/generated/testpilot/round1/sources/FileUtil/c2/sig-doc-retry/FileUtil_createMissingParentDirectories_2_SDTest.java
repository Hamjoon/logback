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
        // ---------- 1. Normal case – missing parent directories are created ----------
        Path tempRoot = Files.createTempDirectory("fileutil_test");
        try {
            File nestedFile = tempRoot.resolve("a/b/c.txt").toFile();
            // Ensure the parent hierarchy does not exist yet
            assertFalse("Parent directory should not exist before call", nestedFile.getParentFile().exists());

            boolean created = FileUtil.createMissingParentDirectories(nestedFile);
            assertTrue("Method should return true when it creates missing parents", created);
            assertTrue("Parent directories must exist after successful call", nestedFile.getParentFile().exists());

            // ---------- 2. Failure‑like case – a file blocks directory creation ----------
            // Create a regular file that will be used as a “parent”
            Path blockingFilePath = tempRoot.resolve("blockingFile");
            Files.createFile(blockingFilePath);
            File childFile = new File(blockingFilePath.toFile(), "child.txt");

            // According to the current Logback implementation, the method returns true
            // when the parent component already exists (even if it is a regular file).
            boolean result = FileUtil.createMissingParentDirectories(childFile);
            assertTrue("Method should return true when the parent component already exists as a file", result);
            // The parent should still be a file, not a directory
            assertTrue("Blocking path must still be a file", blockingFilePath.toFile().isFile());
            // No directory should have been created for the child; the parent is a file.
            assertTrue("Parent should still be a file, not a directory", childFile.getParentFile().isFile());

            // ---------- 3. No‑parent case – file without any parent component ----------
            File noParentFile = new File("noParent.txt");
            // The file does not need to exist; we only care about the return value
            boolean noParentResult = FileUtil.createMissingParentDirectories(noParentFile);
            assertTrue("Method should return true when the file has no parent component", noParentResult);
        } finally {
            // Clean up the temporary directory recursively
            deleteRecursively(tempRoot.toFile());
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
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }
}
