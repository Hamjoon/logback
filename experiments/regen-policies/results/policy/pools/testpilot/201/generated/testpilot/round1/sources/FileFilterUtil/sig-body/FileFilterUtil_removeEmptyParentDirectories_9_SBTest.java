package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileFilterUtil#removeEmptyParentDirectories(File, int)}.
 * The test creates a four‑level deep directory hierarchy, places a file in the deepest
 * directory, deletes the file and then invokes the utility method.  Because the
 * implementation limits recursion to three levels, only the three deepest directories
 * should be removed; the top‑most directory (and the temporary root) must remain.
 */
public class FileFilterUtil_removeEmptyParentDirectories_9_SBTest {

    @Test
    public void testRemoveEmptyParentDirectories() throws IOException {
        // ----- Setup temporary directory hierarchy -----
        Path root = Files.createTempDirectory("ffu_test_root");
        try {
            // root/level1/level2/level3/level4
            Path level1 = Files.createDirectory(root.resolve("level1"));
            Path level2 = Files.createDirectory(level1.resolve("level2"));
            Path level3 = Files.createDirectory(level2.resolve("level3"));
            Path level4 = Files.createDirectory(level3.resolve("level4"));

            // create a file inside the deepest directory
            Path file = Files.createFile(level4.resolve("test.txt"));
            File fileObj = file.toFile();

            // Delete the file so that its parent directories become empty
            assertTrue("File should be deleted", fileObj.delete());

            // ----- Exercise the method under test -----
            FileFilterUtil.removeEmptyParentDirectories(fileObj, 0);

            // ----- Verify: three deepest directories are removed -----
            assertThat("level4 should be deleted", Files.exists(level4), Matchers.is(false));
            assertThat("level3 should be deleted", Files.exists(level3), Matchers.is(false));
            assertThat("level2 should be deleted", Files.exists(level2), Matchers.is(false));

            // ----- Verify: level1 and root remain (recursion limit is 3) -----
            assertThat("level1 should still exist", Files.exists(level1), Matchers.is(true));
            assertThat("root should still exist", Files.exists(root), Matchers.is(true));
        } finally {
            // Cleanup the temporary root directory recursively
            deleteRecursively(root.toFile());
        }
    }

    // Helper to delete a directory tree (used for test cleanup)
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
