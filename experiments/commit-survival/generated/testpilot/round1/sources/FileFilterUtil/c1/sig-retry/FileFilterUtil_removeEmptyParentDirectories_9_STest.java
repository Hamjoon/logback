package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;

public class FileFilterUtil_removeEmptyParentDirectories_9_STest {

    @Test
    public void testRemoveEmptyParentDirectories() throws IOException {
        // ----- Setup a temporary directory hierarchy -----
        Path root = Files.createTempDirectory("ffu_test_root");
        try {
            // root/dirA/dirB/dirC
            Path dirA = root.resolve("dirA");
            Path dirB = dirA.resolve("dirB");
            Path dirC = dirB.resolve("dirC");
            Files.createDirectories(dirC);

            // create a file inside dirC
            Path testFile = dirC.resolve("sample.txt");
            Files.createFile(testFile);

            // ----- Scenario 1: full recursion (remove all empty parents) -----
            // Delete the file so that all directories become empty
            Files.deleteIfExists(testFile);
            // invoke with a high recursivity count – note that we pass the *empty directory* (dirC)
            FileFilterUtil.removeEmptyParentDirectories(dirC.toFile(), 10);

            // All three directories should have been removed, root must stay
            assertFalse("dirC should be removed", Files.exists(dirC));
            assertFalse("dirB should be removed", Files.exists(dirB));
            assertFalse("dirA should be removed", Files.exists(dirA));
            assertTrue("root must still exist", Files.exists(root));

            // ----- Re‑create hierarchy for limited recursion test -----
            Files.createDirectories(dirC);
            Files.createFile(testFile);

            // Delete the file again, making the hierarchy empty
            Files.deleteIfExists(testFile);
            // invoke with recursivityCount = 2 (should only delete dirC and dirB)
            FileFilterUtil.removeEmptyParentDirectories(dirC.toFile(), 2);

            // dirC and dirB must be gone, dirA must stay
            assertFalse("dirC should be removed (limited recursion)", Files.exists(dirC));
            assertFalse("dirB should be removed (limited recursion)", Files.exists(dirB));
            assertTrue("dirA must remain (recursion limit reached)", Files.exists(dirA));
            assertTrue("root must still exist", Files.exists(root));

            // ----- Scenario 2: parent not empty should be preserved -----
            // Create a second file directly under dirA to keep it non‑empty
            Path keepFile = dirA.resolve("keep.txt");
            Files.createFile(keepFile);

            // Create a new empty leaf directory under dirA
            Path leaf = dirA.resolve("leaf");
            Files.createDirectories(leaf);
            // Call with a large recursion count; leaf should be removed, dirA must stay because it contains keepFile
            FileFilterUtil.removeEmptyParentDirectories(leaf.toFile(), 5);

            assertFalse("leaf should be removed", Files.exists(leaf));
            assertTrue("dirA must stay because it is not empty", Files.exists(dirA));
            assertTrue("keepFile must still exist", Files.exists(keepFile));

        } finally {
            // ----- Cleanup the temporary hierarchy -----
            if (Files.exists(root)) {
                Files.walk(root)
                     .sorted(Comparator.reverseOrder())
                     .map(Path::toFile)
                     .forEach(File::delete);
            }
        }
    }
}
