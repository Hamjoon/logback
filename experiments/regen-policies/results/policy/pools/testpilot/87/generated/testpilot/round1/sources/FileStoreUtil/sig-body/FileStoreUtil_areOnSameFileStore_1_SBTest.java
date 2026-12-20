package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class FileStoreUtil_areOnSameFileStore_1_SBTest {

    @Test
    public void testAreOnSameFileStore() throws Exception {
        // Create two temporary files – they will reside on the same file store.
        File fileA = Files.createTempFile("fsutil-test-a", ".tmp").toFile();
        File fileB = Files.createTempFile("fsutil-test-b", ".tmp").toFile();

        // Ensure they are deleted after the test run.
        fileA.deleteOnExit();
        fileB.deleteOnExit();

        // Positive case: both files exist and should be on the same file store.
        boolean sameStore = FileStoreUtil.areOnSameFileStore(fileA, fileB);
        assertTrue("Existing files on the same volume must be reported as on the same file store", sameStore);

        // Negative case 1: first argument does not exist.
        File missingFile = new File(fileA.getParentFile(),
                "nonexistent-" + System.nanoTime() + ".tmp");
        try {
            FileStoreUtil.areOnSameFileStore(missingFile, fileB);
            fail("Expected IllegalArgumentException when the first file does not exist");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Negative case 2: second argument does not exist.
        try {
            FileStoreUtil.areOnSameFileStore(fileA, missingFile);
            fail("Expected IllegalArgumentException when the second file does not exist");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
