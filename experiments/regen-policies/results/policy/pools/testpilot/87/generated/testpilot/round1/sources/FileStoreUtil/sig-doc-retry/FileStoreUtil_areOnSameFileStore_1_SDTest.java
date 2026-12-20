package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileStoreUtil#areOnSameFileStore(File, File)}.
 *
 * The test covers:
 * <ul>
 *   <li>the happy‑path where both files exist and refer to the same file store (the same file)</li>
 *   <li>the error‑path where at least one of the files does not exist, which must result in an {@link IllegalArgumentException}</li>
 * </ul>
 */
public class FileStoreUtil_areOnSameFileStore_1_SDTest {

    @Test
    public void testAreOnSameFileStore() throws IOException {
        // -------------------------------------------------
        // 1. Same‑file case – should return true
        // -------------------------------------------------
        File tempFile = File.createTempFile("logback-test-", ".tmp");
        // make sure the file really exists on disk
        assertTrue("Temp file should exist", tempFile.exists());

        try {
            boolean sameStore = FileStoreUtil.areOnSameFileStore(tempFile, tempFile);
            assertTrue("Two references to the same existing file must be on the same file store", sameStore);
        } catch (RolloverFailure e) {
            fail("Unexpected RolloverFailure for existing files: " + e.getMessage());
        }

        // -------------------------------------------------
        // 2. Non‑existent file case – should throw IllegalArgumentException
        // -------------------------------------------------
        File nonExistent = new File(tempFile.getParentFile(),
                "nonexistent-" + System.nanoTime() + ".tmp");
        assertFalse("File must not exist before the test", nonExistent.exists());

        try {
            FileStoreUtil.areOnSameFileStore(tempFile, nonExistent);
            fail("Expected IllegalArgumentException when one of the files does not exist");
        } catch (IllegalArgumentException expected) {
            // Expected path – optionally verify the message contains the file name
            assertNotNull("Exception message should not be null", expected.getMessage());
            assertTrue("Exception message should mention the missing file",
                    expected.getMessage().contains(nonExistent.getName()));
        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }
    }
}
