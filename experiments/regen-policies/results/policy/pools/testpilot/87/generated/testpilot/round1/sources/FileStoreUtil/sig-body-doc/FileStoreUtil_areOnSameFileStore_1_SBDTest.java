package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileStoreUtil_areOnSameFileStore_1_SBDTest {

    @Test
    public void testAreOnSameFileStore() throws IOException, RolloverFailure {
        // ----- happy path: two existing files on the same file store -----
        File file1 = File.createTempFile("logback-test-", ".tmp");
        File file2 = File.createTempFile("logback-test-", ".tmp");
        // ensure they really exist
        assertTrue("temp file1 should exist", file1.exists());
        assertTrue("temp file2 should exist", file2.exists());

        // The two temporary files are created on the same default file system,
        // therefore the method must return true.
        boolean sameStore = FileStoreUtil.areOnSameFileStore(file1, file2);
        assertTrue("Two temporary files should be on the same file store", sameStore);

        // ----- error path: one of the files does not exist -----
        File nonExisting = new File(file1.getParentFile(), "non‑existent‑file.tmp");
        assertFalse("The file must not exist before the test", nonExisting.exists());

        try {
            FileStoreUtil.areOnSameFileStore(file1, nonExisting);
            fail("Expected IllegalArgumentException because the second file does not exist");
        } catch (IllegalArgumentException e) {
            // expected – verify the message contains the offending file name
            assertTrue(e.getMessage().contains(nonExisting.getName()));
        }

        // clean up
        assertTrue(file1.delete());
        assertTrue(file2.delete());
    }
}
