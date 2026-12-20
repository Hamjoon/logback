package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileStoreUtil_areOnSameFileStore_1_STest {

    @Test
    public void testAreOnSameFileStore() throws IOException {
        // two references to the same physical file – must be on the same file store
        File fileA = File.createTempFile("storeTestA", ".log");
        fileA.deleteOnExit();
        File fileAClone = new File(fileA.getAbsolutePath());

        assertTrue("Same file should be on the same file store",
                FileStoreUtil.areOnSameFileStore(fileA, fileAClone));

        // two distinct files in the same directory – normally on the same file store
        File fileB = File.createTempFile("storeTestB", ".log", fileA.getParentFile());
        fileB.deleteOnExit();

        assertTrue("Different files in the same directory should be on the same file store",
                FileStoreUtil.areOnSameFileStore(fileA, fileB));

        // a non‑existent file should cause an IllegalArgumentException (as per current implementation)
        File nonExistent = new File(fileA.getParentFile(),
                "nonexistent_" + System.nanoTime() + ".log");
        try {
            FileStoreUtil.areOnSameFileStore(fileA, nonExistent);
            fail("Expected IllegalArgumentException when one of the files does not exist");
        } catch (IllegalArgumentException expected) {
            // expected path – test passes
        }
    }
}
