package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileFilterUtil#removeEmptyParentDirectories(File, int)}.
 * The test covers:
 * <ul>
 *   <li>Deletion of a chain of empty parent directories up to the recursion limit (3).</li>
 *   <li>Stopping the recursion when a parent directory is not empty.</li>
 * </ul>
 */
public class FileFilterUtil_removeEmptyParentDirectories_9_SBTest {

    @Test
    public void testRemoveEmptyParentDirectories() throws IOException {
        // ---------- Scenario 1: full chain of empty directories ----------
        Path root = Files.createTempDirectory("ffu_test_root1");
        try {
            Path a = Files.createDirectory(root.resolve("a"));
            Path b = Files.createDirectory(a.resolve("b"));
            Path c = Files.createDirectory(b.resolve("c"));
            Path file = Files.createFile(c.resolve("test.txt"));
            // make sure the file exists
            assertTrue(Files.isRegularFile(file));

            // delete the file so that c becomes empty
            Files.delete(file);
            assertFalse(Files.exists(file));

            // invoke the method under test
            FileFilterUtil.removeEmptyParentDirectories(file.toFile(), 0);

            // c, b and a should have been removed (3 levels)
            assertFalse("c should be deleted", Files.exists(c));
            assertFalse("b should be deleted", Files.exists(b));
            assertFalse("a should be deleted", Files.exists(a));
            // root must still exist (recursion limit reached)
            assertTrue("root must still exist", Files.exists(root));
        } finally {
            // clean up any leftover files/directories
            deleteRecursively(root);
        }

        // ---------- Scenario 2: stop when a parent is non‑empty ----------
        Path root2 = Files.createTempDirectory("ffu_test_root2");
        try {
            Path a2 = Files.createDirectory(root2.resolve("a2"));
            Path b2 = Files.createDirectory(a2.resolve("b2"));
            Path c2 = Files.createDirectory(b2.resolve("c2"));
            Path file2 = Files.createFile(c2.resolve("test2.txt"));
            // create an extra file inside b2 to make it non‑empty
            Path extra = Files.createFile(b2.resolve("keep.txt"));
            assertTrue(Files.isRegularFile(extra));

            // delete the only file inside c2
            Files.delete(file2);
            assertFalse(Files.exists(file2));

            // invoke the method under test
            FileFilterUtil.removeEmptyParentDirectories(file2.toFile(), 0);

            // c2 should be removed, but b2 (non‑empty) and a2 should stay
            assertFalse("c2 should be deleted", Files.exists(c2));
            assertTrue("b2 should remain because it is not empty", Files.exists(b2));
            assertTrue("a2 should remain", Files.exists(a2));
        } finally {
            deleteRecursively(root2);
        }
    }

    /**
     * Recursively deletes a directory tree. Used for test cleanup.
     */
    private static void deleteRecursively(Path path) {
        if (path == null || !Files.exists(path)) {
            return;
        }
        try {
            Files.walk(path)
                 .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parents
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        } catch (IOException ignored) {
        }
    }
}
