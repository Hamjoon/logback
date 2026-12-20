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
 *
 * The test creates a temporary directory hierarchy that does not exist,
 * invokes the method and verifies that the missing parent directories are
 * created and that the method returns {@code true}. It then calls the method
 * a second time on the same file to ensure that it returns {@code true}
 * without altering the already‑existing directories.
 */
public class FileUtil_createMissingParentDirectories_2_STest {

    @Test
    public void testCreateMissingParentDirectories() throws IOException {
        // 1️⃣ Create a temporary base directory that will be automatically cleaned up.
        Path baseTempDir = Files.createTempDirectory("fileutil-test-");
        try {
            // 2️⃣ Build a nested path: base/subA/subB/file.txt (parents do not exist yet).
            Path nestedFile = baseTempDir.resolve("subA").resolve("subB").resolve("file.txt");
            File file = nestedFile.toFile();

            // Ensure the parent directories are indeed missing before the call.
            assertFalse("Parent directory should not exist before the call", file.getParentFile().exists());

            // 3️⃣ First invocation – should create the missing parents and return true.
            boolean firstResult = FileUtil.createMissingParentDirectories(file);
            assertTrue("Method should return true when it creates missing directories", firstResult);
            assertTrue("Parent directory should exist after the call", file.getParentFile().exists());
            assertTrue("Parent directory should be a directory", file.getParentFile().isDirectory());

            // 4️⃣ Second invocation – parents already exist, method should still return true.
            boolean secondResult = FileUtil.createMissingParentDirectories(file);
            assertTrue("Method should return true when parent directories already exist", secondResult);
            assertTrue("Parent directory must still exist", file.getParentFile().exists());

            // 5️⃣ Edge case: passing null should safely return false (implementation‑defined).
            // This assertion is defensive; if the implementation changes, the test will fail,
            // signalling that the contract has been altered.
            assertFalse("Passing null should return false", FileUtil.createMissingParentDirectories(null));
        } finally {
            // 6️⃣ Clean up the temporary directory recursively.
            deleteRecursively(baseTempDir.toFile());
        }
    }

    // Helper to delete a directory tree (used in the finally block).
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
