package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Tests for {@link FileFilterUtil#removeEmptyParentDirectories(File, int)}.
 * The test covers:
 * <ul>
 *   <li>Deletion of a chain of empty parent directories up to the recursion limit (3 levels).</li>
 *   <li>Stopping the deletion when a parent directory is not empty.</li>
 * </ul>
 */
public class FileFilterUtil_removeEmptyParentDirectories_9_SBTest {

    @Test
    public void testRemoveEmptyParentDirectories() throws IOException {
        // Create a temporary root directory for the whole test
        Path rootPath = Files.createTempDirectory("ffu_test_root");
        File root = rootPath.toFile();

        try {
            // ------------------------------------------------------------
            // Scenario 1: all parent directories are empty → they should be removed
            // ------------------------------------------------------------
            File dirA = new File(root, "dirA");
            File dirB = new File(dirA, "dirB");
            File dirC = new File(dirB, "dirC");
            assertTrue(dirC.mkdirs()); // creates dirA/dirB/dirC

            // create a temporary file inside dirC and then delete it so dirC becomes empty
            File tempFile = new File(dirC, "temp.txt");
            Files.write(tempFile.toPath(), "data".getBytes(), StandardOpenOption.CREATE);
            assertTrue(tempFile.delete());

            // invoke the method under test
            FileFilterUtil.removeEmptyParentDirectories(tempFile, 0);

            // dirC, dirB and dirA should have been removed, root must stay
            assertFalse("dirC should be deleted", dirC.exists());
            assertFalse("dirB should be deleted", dirB.exists());
            assertFalse("dirA should be deleted", dirA.exists());
            assertTrue("root must still exist (recursion limit)", root.exists());

            // ------------------------------------------------------------
            // Scenario 2: an intermediate parent is non‑empty → deletion stops there
            // ------------------------------------------------------------
            File dirX = new File(root, "dirX");
            File dirY = new File(dirX, "dirY");
            File dirZ = new File(dirY, "dirZ");
            assertTrue(dirZ.mkdirs()); // creates dirX/dirY/dirZ

            // file that will be removed, making dirZ empty
            File fileInZ = new File(dirZ, "toDelete.txt");
            Files.write(fileInZ.toPath(), "payload".getBytes(), StandardOpenOption.CREATE);
            assertTrue(fileInZ.delete());

            // keep dirY non‑empty by adding a sibling file
            File siblingInY = new File(dirY, "keepMe.txt");
            Files.write(siblingInY.toPath(), "keep".getBytes(), StandardOpenOption.CREATE);
            assertTrue(siblingInY.exists());

            // invoke the method again
            FileFilterUtil.removeEmptyParentDirectories(fileInZ, 0);

            // dirZ should be gone, but dirY (non‑empty) and dirX must stay
            assertFalse("dirZ should be deleted", dirZ.exists());
            assertTrue("dirY must stay because it is not empty", dirY.exists());
            assertTrue("dirX must stay because recursion stopped at dirY", dirX.exists());

        } finally {
            // Clean up the temporary root directory recursively
            deleteRecursively(root);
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
