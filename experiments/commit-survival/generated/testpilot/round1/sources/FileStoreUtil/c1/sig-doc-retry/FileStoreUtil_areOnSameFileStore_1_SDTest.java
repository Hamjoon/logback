package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileStoreUtil_areOnSameFileStore_1_SDTest {

    @Test
    public void testAreOnSameFileStore() throws IOException {
        // Create two temporary files that definitely exist on the same file store
        File file1 = File.createTempFile("logback-test1-", ".tmp");
        File file2 = File.createTempFile("logback-test2-", ".tmp");

        try {
            // Sanity check – both files must exist
            assertTrue("Temp file1 should exist", file1.exists());
            assertTrue("Temp file2 should exist", file2.exists());

            // The method should report that they are on the same file store
            boolean sameStore = FileStoreUtil.areOnSameFileStore(file1, file2);
            assertTrue("Two files in the same temporary directory must be on the same file store", sameStore);
        } catch (RolloverFailure e) {
            fail("Unexpected RolloverFailure for existing files: " + e.getMessage());
        }

        // Now verify that a missing file causes an IllegalArgumentException
        File missingFile = new File(file1.getParentFile(),
                "nonexistent-" + System.nanoTime() + ".tmp");
        assertFalse("The file must not exist before the test", missingFile.exists());

        try {
            FileStoreUtil.areOnSameFileStore(file1, missingFile);
            fail("Expected IllegalArgumentException when one of the files does not exist");
        } catch (IllegalArgumentException expected) {
            // Expected path – nothing to do
        } finally {
            // Clean up temporary files
            file1.delete();
            file2.delete();
        }
    }
}
