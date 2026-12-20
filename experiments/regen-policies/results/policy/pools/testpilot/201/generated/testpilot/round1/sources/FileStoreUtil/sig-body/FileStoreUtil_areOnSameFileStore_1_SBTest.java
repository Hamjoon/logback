package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileStoreUtil;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileStoreUtil#areOnSameFileStore(File, File)}.
 */
public class FileStoreUtil_areOnSameFileStore_1_SBTest {

    @Test
    public void testAreOnSameFileStore() throws IOException, RolloverFailure {
        // Create a temporary directory to hold the test files.
        Path tempDir = Files.createTempDirectory("filestoretest");
        try {
            // Create two temporary files inside the same directory (hence same file store).
            File file1 = Files.createTempFile(tempDir, "a", ".tmp").toFile();
            File file2 = Files.createTempFile(tempDir, "b", ".tmp").toFile();

            // Verify that the method reports they are on the same file store.
            assertTrue("Files should be on the same file store", FileStoreUtil.areOnSameFileStore(file1, file2));

            // Verify that a missing file triggers IllegalArgumentException.
            File nonExisting = new File(tempDir.toFile(), "does-not-exist.tmp");
            try {
                FileStoreUtil.areOnSameFileStore(file1, nonExisting);
                fail("Expected IllegalArgumentException for non‑existent file");
            } catch (IllegalArgumentException expected) {
                // Expected path – nothing to do.
            }

            // Clean up the temporary files.
            assertTrue(file1.delete());
            assertTrue(file2.delete());
        } finally {
            // Remove the temporary directory.
            Files.deleteIfExists(tempDir);
        }
    }
}
