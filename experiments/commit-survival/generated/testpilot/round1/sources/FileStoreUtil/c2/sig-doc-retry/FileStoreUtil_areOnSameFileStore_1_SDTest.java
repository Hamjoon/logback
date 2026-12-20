package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileStoreUtil_areOnSameFileStore_1_SDTest {

    @Test
    public void testAreOnSameFileStore() throws IOException {
        // ----- happy path: two existing files on the same file store -----
        File fileA = File.createTempFile("logback-test-a", ".tmp");
        File fileB = File.createTempFile("logback-test-b", ".tmp");
        // Ensure they are removed after the JVM exits
        fileA.deleteOnExit();
        fileB.deleteOnExit();

        // The method should return true because both files are on the default (same) file store
        assertTrue("Two temporary files should be on the same file store",
                FileStoreUtil.areOnSameFileStore(fileA, fileB));

        // ----- error path: one of the files does not exist -----
        File missingFile = File.createTempFile("logback-test-missing", ".tmp");
        // Delete the file so it no longer exists
        assertTrue("Failed to delete temporary file used for negative test", missingFile.delete());
        assertFalse("File should be missing for the negative test", missingFile.exists());

        try {
            FileStoreUtil.areOnSameFileStore(fileA, missingFile);
            fail("Expected IllegalArgumentException when one of the files does not exist");
        } catch (IllegalArgumentException e) {
            // Expected exception – test passes
            assertNotNull("Exception should contain a message", e.getMessage());
        } catch (RolloverFailure e) {
            // In case the implementation throws RolloverFailure, also accept it
            assertNotNull("Exception should contain a cause", e.getCause());
        }
    }
}
