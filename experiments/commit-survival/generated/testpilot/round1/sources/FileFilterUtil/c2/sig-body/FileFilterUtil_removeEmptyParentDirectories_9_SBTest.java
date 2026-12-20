package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileFilterUtil_removeEmptyParentDirectories_9_SBTest {

    @Test
    public void testRemoveEmptyParentDirectories() throws IOException {
        // ---------- Scenario 1: recursion limit (3 levels) ----------
        // create a temporary root directory
        Path root = Files.createTempDirectory("ffu_test_root");
        try {
            // create four nested empty directories: a/b/c/d
            File dirA = new File(root.toFile(), "a");
            File dirB = new File(dirA, "b");
            File dirC = new File(dirB, "c");
            File dirD = new File(dirC, "d");
            assertTrue(dirA.mkdirs());
            assertTrue(dirB.mkdirs());
            assertTrue(dirC.mkdirs());
            assertTrue(dirD.mkdirs());

            // dummy file inside the deepest directory (does not need to exist)
            File dummyFile = new File(dirD, "dummy.txt");

            // invoke the method under test
            FileFilterUtil.removeEmptyParentDirectories(dummyFile, 0);

            // because of the 3‑level recursion limit, d, c and b must be deleted,
            // but a must remain.
            assertFalse("dirD should have been deleted", dirD.exists());
            assertFalse("dirC should have been deleted", dirC.exists());
            assertFalse("dirB should have been deleted", dirB.exists());
            assertTrue("dirA should still exist (recursion limit reached)", dirA.exists());

            // ---------- Scenario 2: stop when parent is not empty ----------
            // create a new hierarchy e/f and put a real file inside f
            File dirE = new File(root.toFile(), "e");
            File dirF = new File(dirE, "f");
            assertTrue(dirE.mkdirs());
            assertTrue(dirF.mkdirs());

            // create a real file inside dirF to make it non‑empty
            File realFile = new File(dirF, "keep.txt");
            assertTrue(realFile.createNewFile());

            // dummy file inside the same directory
            File dummyInF = new File(dirF, "dummy2.txt");

            // invoke the method again
            FileFilterUtil.removeEmptyParentDirectories(dummyInF, 0);

            // because dirF is not empty, nothing should be removed
            assertTrue("dirF should still exist (not empty)", dirF.exists());
            assertTrue("dirE should still exist (parent not removed)", dirE.exists());
            assertTrue("realFile should still exist", realFile.exists());

        } finally {
            // clean up the temporary root directory recursively
            deleteRecursively(root.toFile());
        }
    }

    // Helper to delete a directory tree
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
