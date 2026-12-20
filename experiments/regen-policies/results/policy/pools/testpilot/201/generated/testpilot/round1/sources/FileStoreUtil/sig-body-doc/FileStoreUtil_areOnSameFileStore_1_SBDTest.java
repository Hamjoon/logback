package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileStoreUtil#areOnSameFileStore(File, File)}.
 */
public class FileStoreUtil_areOnSameFileStore_1_SBDTest {

    @Test
    public void testAreOnSameFileStore() throws IOException, RolloverFailure {
        // Create two temporary files in the default temporary‑directory.
        Path pathA = Files.createTempFile("fstestA", ".tmp");
        Path pathB = Files.createTempFile("fstestB", ".tmp");

        File fileA = pathA.toFile();
        File fileB = pathB.toFile();

        try {
            // Both files exist and are on the same file store → should return true.
            assertTrue("Files should be on the same file store", FileStoreUtil.areOnSameFileStore(fileA, fileB));

            // Delete one file to provoke an IllegalArgumentException.
            assertTrue("Deletion of temporary file should succeed", fileB.delete());

            // The method is expected to throw IllegalArgumentException because fileB no longer exists.
            try {
                FileStoreUtil.areOnSameFileStore(fileA, fileB);
                fail("Expected IllegalArgumentException when one of the files does not exist");
            } catch (IllegalArgumentException e) {
                // Expected path – verify the message contains the missing file name.
                assertThat(e.getMessage(), org.hamcrest.Matchers.containsString(fileB.getAbsolutePath()));
            }
        } finally {
            // Clean up the remaining temporary file.
            if (fileA.exists()) {
                fileA.delete();
            }
        }
    }
}
