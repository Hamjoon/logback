package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class FileFilterUtil_removeEmptyParentDirectories_9_STest {

    @Test
    public void testRemoveEmptyParentDirectories() throws IOException {
        // Create a temporary root directory for the whole test
        Path tempRootPath = Files.createTempDirectory("FileFilterUtilTestRoot");
        File tempRoot = tempRootPath.toFile();

        try {
            // -----------------------------------------------------------------
            // Scenario 1: recursivityCount = 1 (only the immediate empty parent is removed)
            // -----------------------------------------------------------------
            File firstA = new File(tempRoot, "first");
            File firstB = new File(firstA, "b");
            File firstC = new File(firstB, "c");
            assertTrue(firstC.mkdirs());

            File firstFile = new File(firstC, "file.txt");
            assertTrue(firstFile.createNewFile());

            // Delete the file so that the directory chain becomes empty
            assertTrue(firstFile.delete());

            // Apply the utility with a recursivity count of 1
            FileFilterUtil.removeEmptyParentDirectories(firstFile, 1);

            // The deepest directory (c) should be removed, and because its removal
            // makes b empty, b is also removed. The top‑most directory (a) stays.
            assertFalse("Directory c should have been removed", firstC.exists());
            assertFalse("Directory b should have been removed as it became empty", firstB.exists());
            assertTrue("Directory a should still exist", firstA.exists());

            // -----------------------------------------------------------------
            // Scenario 2: recursivityCount = 3 (all empty parents up to the root are removed)
            // -----------------------------------------------------------------
            File secondA = new File(tempRoot, "second");
            File secondB = new File(secondA, "b");
            File secondC = new File(secondB, "c");
            assertTrue(secondC.mkdirs());

            File secondFile = new File(secondC, "file.txt");
            assertTrue(secondFile.createNewFile());

            // Delete the file so that the whole chain becomes empty
            assertTrue(secondFile.delete());

            // Apply the utility with a recursivity count large enough to delete all three levels
            FileFilterUtil.removeEmptyParentDirectories(secondFile, 3);

            // All three directories should have been removed
            assertFalse("Directory c should have been removed", secondC.exists());
            assertFalse("Directory b should have been removed", secondB.exists());
            assertFalse("Directory a should have been removed", secondA.exists());

        } finally {
            // Clean up the temporary root directory recursively
            deleteRecursively(tempRoot);
        }
    }

    /**
     * Helper that deletes a file or directory recursively.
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
