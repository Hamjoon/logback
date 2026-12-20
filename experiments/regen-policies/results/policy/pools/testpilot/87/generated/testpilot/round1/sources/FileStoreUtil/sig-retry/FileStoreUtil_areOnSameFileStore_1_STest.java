package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class FileStoreUtil_areOnSameFileStore_1_STest {

    @Test
    public void testAreOnSameFileStore() throws Exception {
        // ----- set‑up: create a temporary directory and two regular files inside it -----
        File tempDir = Files.createTempDirectory("fsutil_test_dir").toFile();
        tempDir.deleteOnExit();

        File fileA = new File(tempDir, "a.log");
        File fileB = new File(tempDir, "b.log");
        assertTrue("Failed to create test file A", fileA.createNewFile());
        assertTrue("Failed to create test file B", fileB.createNewFile());

        // ----- case 1: both files reside on the same file store -----
        boolean sameStore = FileStoreUtil.areOnSameFileStore(fileA, fileB);
        assertTrue("Files located on the same file store should return true", sameStore);

        // ----- case 2: one of the files does not exist → expect IllegalArgumentException -----
        File nonExistent = new File(tempDir, "does_not_exist.log");
        try {
            FileStoreUtil.areOnSameFileStore(fileA, nonExistent);
            fail("Expected IllegalArgumentException when one of the files does not exist");
        } catch (IllegalArgumentException expected) {
            // expected path – nothing to do
        }

        // ----- clean‑up -----
        fileA.delete();
        fileB.delete();
        tempDir.delete();
    }
}
