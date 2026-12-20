package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileStoreUtil_areOnSameFileStore_1_STest {

    @Test
    public void testAreOnSameFileStore() throws IOException {
        // ----- positive case: two existing temporary files should be on the same file store -----
        File tmpFile1 = File.createTempFile("fstest1", ".log");
        File tmpFile2 = File.createTempFile("fstest2", ".log");
        // ensure they are deleted after the JVM exits
        tmpFile1.deleteOnExit();
        tmpFile2.deleteOnExit();

        try {
            boolean sameStore = FileStoreUtil.areOnSameFileStore(tmpFile1, tmpFile2);
            assertTrue("Two temporary files created in the same directory must be on the same file store", sameStore);
        } catch (RolloverFailure rf) {
            fail("Unexpected RolloverFailure for existing files: " + rf.getMessage());
        }

        // ----- negative case: one of the files does not exist, should raise IllegalArgumentException -----
        File nonExistent = new File(tmpFile1.getParentFile(),
                "nonexistent-" + System.nanoTime() + ".log");
        assertFalse("The file should not exist before the test", nonExistent.exists());

        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> FileStoreUtil.areOnSameFileStore(tmpFile1, nonExistent));

        // optionally verify the message contains something useful
        assertNotNull("Exception message should not be null", thrown.getMessage());
    }
}
