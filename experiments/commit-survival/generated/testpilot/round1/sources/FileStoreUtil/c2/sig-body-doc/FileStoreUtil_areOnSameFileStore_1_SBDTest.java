package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileStoreUtil_areOnSameFileStore_1_SBDTest {

    @Test
    public void testAreOnSameFileStore() throws IOException {
        // ----- Positive case: two existing temporary files should be on the same file store -----
        File tempFile1 = File.createTempFile("logback-test1-", ".tmp");
        File tempFile2 = File.createTempFile("logback-test2-", ".tmp");
        // Ensure they are deleted on JVM exit
        tempFile1.deleteOnExit();
        tempFile2.deleteOnExit();

        try {
            boolean sameStore = FileStoreUtil.areOnSameFileStore(tempFile1, tempFile2);
            assertTrue("Two temporary files on the same filesystem should be on the same file store", sameStore);
        } catch (RolloverFailure e) {
            fail("Unexpected RolloverFailure for existing temporary files: " + e.getMessage());
        }

        // ----- Negative case: one of the files does not exist -> IllegalArgumentException -----
        File nonExisting = new File(tempFile1.getParentFile(), "non‑existent‑file‑" + System.nanoTime());
        assertFalse("The file should not exist before the test", nonExisting.exists());

        try {
            FileStoreUtil.areOnSameFileStore(tempFile1, nonExisting);
            fail("Expected IllegalArgumentException when the second file does not exist");
        } catch (IllegalArgumentException expected) {
            // expected path
            assertTrue(expected.getMessage().contains("does not exist"));
        } catch (RolloverFailure e) {
            fail("Expected IllegalArgumentException, but got RolloverFailure: " + e.getMessage());
        }
    }
}
